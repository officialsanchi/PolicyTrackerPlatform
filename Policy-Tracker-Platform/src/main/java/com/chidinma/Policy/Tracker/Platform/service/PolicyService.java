package com.chidinma.Policy.Tracker.Platform.service;

import com.chidinma.Policy.Tracker.Platform.entity.*;
import com.chidinma.Policy.Tracker.Platform.enums.PolicyCategory;
import com.chidinma.Policy.Tracker.Platform.enums.PolicyEvent;
import com.chidinma.Policy.Tracker.Platform.enums.PolicyStatus;
import com.chidinma.Policy.Tracker.Platform.enums.VoteType;
import io.jsonwebtoken.security.Message;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PolicyService {

    private final PolicyRepository policyRepository;
    private final LegislatorRepository legislatorRepository;
    private final CommitteeRepository committeeRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final SentimentAnalysisService sentimentService;
    private final StateMachineFactory<PolicyStatus, PolicyEvent> stateMachineFactory;
    private final DocumentProcessingService documentService;

    public PolicyService(PolicyRepository policyRepository,
                         LegislatorRepository legislatorRepository,
                         CommitteeRepository committeeRepository,
                         UserRepository userRepository,
                         NotificationService notificationService,
                         SentimentAnalysisService sentimentService,
                         StateMachineFactory<PolicyStatus, PolicyEvent> stateMachineFactory,
                         DocumentProcessingService documentService) {
        this.policyRepository = policyRepository;
        this.legislatorRepository = legislatorRepository;
        this.committeeRepository = committeeRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.sentimentService = sentimentService;
        this.stateMachineFactory = stateMachineFactory;
        this.documentService = documentService;
    }

    // ==================== POLICY CRUD ====================

    @Transactional
    public PolicyResponse createPolicy(CreatePolicyRequest request, String createdBy) {
        // Generate bill number
        String billNumber = generateBillNumber(request.getLegislativeBodyId());

        Policy policy = Policy.builder()
                .billNumber(billNumber)
                .title(request.getTitle())
                .shortSummary(request.getShortSummary())
                .fullText(request.getFullText())
                .category(request.getCategory())
                .status(PolicyStatus.DRAFT)
                .introducedDate(LocalDate.now())
                .lastActionDate(LocalDate.now())
                .daysInCurrentStage(0)
                .supportVotes(0)
                .opposeVotes(0)
                .totalComments(0)
                .publicSentimentScore(0.0)
                .createdBy(createdBy)
                .build();

        if (request.getSponsorId() != null) {
            Legislator sponsor = legislatorRepository.findById(request.getSponsorId()).orElse(null);
            policy.setSponsor(sponsor);
        }

        // Add initial status history
        policy.addStatusHistory(null, PolicyStatus.DRAFT, "Policy created", createdBy);

        Policy saved = policyRepository.save(policy);

        // Add tags
        if (request.getTags() != null) {
            for (String tag : request.getTags()) {
                PolicyTag policyTag = PolicyTag.builder()
                        .policy(saved)
                        .tagName(tag)
                        .build();
                saved.getTags().add(policyTag);
            }
        }

        return mapToResponse(saved);
    }

    private String generateBillNumber(Long legislativeBodyId) {
        LegislativeBody body = legislatorRepository.findLegislativeBodyById(legislativeBodyId);
        String prefix = body.getName().contains("Senate") ? "SB" : "HB";
        int year = LocalDate.now().getYear();
        Long count = policyRepository.countByYear(year) + 1;
        return String.format("%s-%d-%03d", prefix, year, count);
    }

    // ==================== WORKFLOW MANAGEMENT ====================

    @Transactional
    public PolicyResponse advancePolicy(Long policyId, PolicyEvent event,
                                                   String reason, String actorId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found"));

        PolicyStatus oldStatus = policy.getStatus();

        // Create and start state machine
        StateMachine<PolicyStatus, PolicyEvent> sm = stateMachineFactory.getStateMachine();
        sm.startReactively().subscribe();

        // Set current state
        sm.getExtendedState().getVariables().put("hasValidSponsor", policy.getSponsor() != null);

        // Send event
        Mono<Message<PolicyEvent>> message = Mono.just(MessageBuilder.withPayload(event)
                .setHeader("policy", policy)
                .setHeader("reason", reason)
                .setHeader("actor", actorId)
                .build());

        sm.sendEvent(message).subscribe();

        PolicyStatus newStatus = sm.getState().getId();

        if (newStatus != oldStatus) {
            policy.addStatusHistory(oldStatus, newStatus, reason, actorId);

            // Update days calculation
            if (policy.getStatusHistory().size() > 1) {
                StatusHistory previous = policy.getStatusHistory().get(1);
                int days = (int) ChronoUnit.DAYS.between(
                        previous.getChangedAt().toLocalDate(),
                        LocalDate.now());
                previous.setDaysInPreviousStage(days);
            }

            Policy saved = policyRepository.save(policy);

            // Notify subscribers
            notificationService.notifyStatusChange(saved, oldStatus, newStatus);

            return mapToResponse(saved);
        }

        return mapToResponse(policy);
    }

    @Transactional
    public PolicyResponse assignToCommittee(Long policyId, Long committeeId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found"));

        Committee committee = committeeRepository.findById(committeeId)
                .orElseThrow(() -> new RuntimeException("Committee not found"));

        policy.setAssignedCommittee(committee);

        // Advance to committee review
        return advancePolicy(policyId, PolicyEvent.REFER_TO_COMMITTEE,
                "Referred to " + committee.getCommitteeName(), "SYSTEM");
    }

    // ==================== CITIZEN ENGAGEMENT ====================

    @Transactional
    public CommentResponse addComment(Long policyId, Long userId,
                                                  CommentDTOs.CreateCommentRequest request) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Analyze sentiment
        SentimentAnalysisService.SentimentResult sentiment =
                sentimentService.analyzeSentiment(request.getContent());

        CitizenComment comment = CitizenComment.builder()
                .policy(policy)
                .user(user)
                .commentType(request.getCommentType())
                .content(request.getContent())
                .sentimentScore(sentiment.getScore())
                .sentimentLabel(sentiment.getLabel())
                .helpfulCount(0)
                .isPublic(true)
                .isHighlighted(false)
                .build();

        if (request.getParentCommentId() != null) {
            CitizenComment parent = new CitizenComment();
            parent.setId(request.getParentCommentId());
            comment.setParentComment(parent);
        }

        CitizenComment saved = commentRepository.save(comment);

        // Update policy comment count
        policy.setTotalComments(policy.getTotalComments() + 1);
        policyRepository.save(policy);

        // Recalculate overall sentiment
        recalculatePolicySentiment(policy);

        // Notify policy sponsor
        if (policy.getSponsor() != null) {
            notificationService.notifyNewComment(policy, saved);
        }

        return mapToCommentResponse(saved);
    }

    @Transactional
    public VoteDTOs.VoteResponse castVote(Long policyId, Long userId, VoteDTOs.CastVoteRequest request) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check for existing vote
        Optional<CitizenVote> existing = voteRepository.findByPolicyIdAndUserId(policyId, userId);

        CitizenVote vote;
        if (existing.isPresent()) {
            vote = existing.get();
            // Update counts
            if (vote.getVoteType() == VoteType.SUPPORT) {
                policy.setSupportVotes(policy.getSupportVotes() - 1);
            } else if (vote.getVoteType() == VoteType.OPPOSE) {
                policy.setOpposeVotes(policy.getOpposeVotes() - 1);
            }

            vote.setVoteType(request.getVoteType());
            vote.setReasoning(request.getReasoning());
        } else {
            vote = CitizenVote.builder()
                    .policy(policy)
                    .user(user)
                    .voteType(request.getVoteType())
                    .reasoning(request.getReasoning())
                    .constituency(user.getConstituency())
                    .isVerifiedResident(user.getIsVerified())
                    .build();
        }

        // Update counts
        if (request.getVoteType() == VoteType.SUPPORT) {
            policy.setSupportVotes(policy.getSupportVotes() + 1);
        } else if (request.getVoteType() == VoteType.OPPOSE) {
            policy.setOpposeVotes(policy.getOpposeVotes() + 1);
        }

        CitizenVote saved = voteRepository.save(vote);
        policyRepository.save(policy);

        // Check for vote milestones
        checkVoteMilestones(policy);

        return mapToVoteResponse(saved);
    }

    private void checkVoteMilestones(Policy policy) {
        int total = policy.getSupportVotes() + policy.getOpposeVotes();

        // Milestone: 100 votes
        if (total == 100) {
            notificationService.notifyVoteMilestone(policy, 100);
        }
        // Milestone: 1000 votes
        else if (total == 1000) {
            notificationService.notifyVoteMilestone(policy, 1000);
        }
    }

    private void recalculatePolicySentiment(Policy policy) {
        List<CitizenComment> comments = commentRepository.findByPolicyId(policy.getId());

        if (comments.isEmpty()) return;

        double avgSentiment = comments.stream()
                .mapToDouble(CitizenComment::getSentimentScore)
                .average()
                .orElse(0.0);

        policy.setPublicSentimentScore(avgSentiment);
        policyRepository.save(policy);
    }

    // ==================== ANALYTICS ====================

    public PolicyAnalytics getPolicyAnalytics(Long policyId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found"));

        List<CitizenComment> comments = commentRepository.findByPolicyId(policyId);

        // Sentiment breakdown
        Map<String, Long> sentimentBreakdown = comments.stream()
                .collect(Collectors.groupingBy(
                        CitizenComment::getSentimentLabel,
                        Collectors.counting()
                ));

        // Geographic distribution of votes
        Map<String, VoteDistribution> geoDistribution = voteRepository.findByPolicyId(policyId).stream()
                .filter(v -> v.getConstituency() != null)
                .collect(Collectors.groupingBy(
                        CitizenVote::getConstituency,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                votes -> {
                                    long support = votes.stream().filter(v -> v.getVoteType() == VoteType.SUPPORT).count();
                                    long oppose = votes.stream().filter(v -> v.getVoteType() == VoteType.OPPOSE).count();
                                    return new VoteDistribution(support, oppose, votes.size());
                                }
                        )
                ));

        // Timeline of engagement
        List<EngagementPoint> timeline = new ArrayList<>();
        for (StatusHistory history : policy.getStatusHistory()) {
            timeline.add(EngagementPoint.builder()
                    .date(history.getChangedAt())
                    .event("Status changed to " + history.getToStatus().getDisplayName())
                    .engagementScore(calculateEngagementAtDate(policy, history.getChangedAt()))
                    .build());
        }

        return PolicyAnalytics.builder()
                .totalComments(comments.size())
                .totalVotes(policy.getSupportVotes() + policy.getOpposeVotes())
                .supportPercentage(calculateSupportPercentage(policy))
                .sentimentBreakdown(sentimentBreakdown)
                .geographicDistribution(geoDistribution)
                .engagementTimeline(timeline)
                .averageTimeInStage(calculateAverageTimeInStages(policy))
                .build();
    }

    private double calculateEngagementAtDate(Policy policy, LocalDateTime date) {
        // Calculate comment and vote velocity around that date
        return 0.0; // Simplified
    }

    private double calculateSupportPercentage(Policy policy) {
        int total = policy.getSupportVotes() + policy.getOpposeVotes();
        return total > 0 ? (policy.getSupportVotes() * 100.0) / total : 0;
    }

    private Map<PolicyStatus, Double> calculateAverageTimeInStages(Policy policy) {
        Map<PolicyStatus, Double> averages = new HashMap<>();

        // Group history by status and calculate average duration
        Map<PolicyStatus, List<Integer>> durations = new HashMap<>();

        for (StatusHistory history : policy.getStatusHistory()) {
            if (history.getDaysInPreviousStage() != null) {
                durations.computeIfAbsent(history.getFromStatus(), k -> new ArrayList<>())
                        .add(history.getDaysInPreviousStage());
            }
        }

        durations.forEach((status, daysList) -> {
            double avg = daysList.stream().mapToInt(Integer::intValue).average().orElse(0);
            averages.put(status, avg);
        });

        return averages;
    }

    // ==================== SEARCH & FILTER ====================

    public Page<PolicySummary> searchPolicies(String query, PolicyCategory category,
                                              PolicyStatus status, Pageable pageable) {
        // Use Elasticsearch for full-text search
        // Fallback to JPA if needed
        return policyRepository.searchByText(query, pageable)
                .map(this::mapToSummary);
    }

    // ==================== MAPPERS ====================

    private PolicyResponse mapToResponse(Policy policy) {
        return PolicyResponse.builder()
                .id(policy.getId())
                .billNumber(policy.getBillNumber())
                .title(policy.getTitle())
                .shortSummary(policy.getShortSummary())
                .category(policy.getCategory())
                .categoryDescription(policy.getCategory().getDescription())
                .status(policy.getStatus())
                .statusDescription(policy.getStatus().getDescription())
                .sponsor(policy.getSponsor() != null ? policy.getSponsor().getFullName() : "Unknown")
                .sponsorParty(policy.getSponsor() != null ? policy.getSponsor().getPartyAffiliation() : null)
                .committee(policy.getAssignedCommittee() != null ? policy.getAssignedCommittee().getCommitteeName() : null)
                .introducedDate(policy.getIntroducedDate())
                .lastActionDate(policy.getLastActionDate())
                .expectedVoteDate(policy.getExpectedVoteDate())
                .daysInCurrentStage(policy.getDaysInCurrentStage())
                .supportVotes(policy.getSupportVotes())
                .opposeVotes(policy.getOpposeVotes())
                .publicSentimentScore(policy.getPublicSentimentScore())
                .totalComments(policy.getTotalComments())
                .tags(policy.getTags().stream().map(PolicyTag::getTagName).collect(Collectors.toList()))
                .statusHistory(policy.getStatusHistory().stream()
                        .map(h -> StatusHistoryDTO.builder()
                                .fromStatus(h.getFromStatus())
                                .toStatus(h.getToStatus())
                                .reason(h.getChangeReason())
                                .date(h.getChangedAt())
                                .daysInStage(h.getDaysInPreviousStage())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }

    private PolicySummary mapToSummary(Policy policy) {
        return PolicySummary.builder()
                .id(policy.getId())
                .billNumber(policy.getBillNumber())
                .title(policy.getTitle())
                .category(policy.getCategory())
                .status(policy.getStatus())
                .sponsor(policy.getSponsor() != null ? policy.getSponsor().getFullName() : "Unknown")
                .lastActionDate(policy.getLastActionDate())
                .supportVotes(policy.getSupportVotes())
                .opposeVotes(policy.getOpposeVotes())
                .publicSentiment(policy.getPublicSentimentScore())
                .build();
    }

    private CommentResponse mapToCommentResponse(CitizenComment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .authorName(comment.getUser().getFullName())
                .authorRole(comment.getUser().getRole().name())
                .content(comment.getContent())
                .sentiment(comment.getSentimentLabel())
                .sentimentScore(comment.getSentimentScore())
                .commentType(comment.getCommentType())
                .helpfulCount(comment.getHelpfulCount())
                .isExpertVerified(comment.getIsExpertVerified())
                .createdAt(comment.getCreatedAt())
                .replies(comment.getReplies().size())
                .build();
    }

    private VoteResponse mapToVoteResponse(CitizenVote vote) {
        return VoteResponse.builder()
                .id(vote.getId())
                .voteType(vote.getVoteType())
                .reasoning(vote.getReasoning())
                .constituency(vote.getConstituency())
                .isVerifiedResident(vote.getIsVerifiedResident())
                .votedAt(vote.getVotedAt())
                .build();
    }
}
