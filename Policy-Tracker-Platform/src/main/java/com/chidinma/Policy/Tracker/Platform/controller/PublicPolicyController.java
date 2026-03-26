package com.chidinma.Policy.Tracker.Platform.controller;

import com.chidinma.Policy.Tracker.Platform.dto.*;
import com.chidinma.Policy.Tracker.Platform.service.NotificationService;
import com.chidinma.Policy.Tracker.Platform.service.PolicyService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
@CrossOrigin(origins = "*")
public class PublicPolicyController {

    private final PolicyService policyService;
    private final NotificationService notificationService;

    public PublicPolicyController(PolicyService policyService,
                                  NotificationService notificationService) {
        this.policyService = policyService;
        this.notificationService = notificationService;
    }

    @GetMapping("/policies")
    public ResponseEntity<PagePolicySummary>> listPolicies(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            Pageable pageable) {

        com.policy.tracker.enums.PolicyCategory cat = category != null ?
                com.policy.tracker.enums.PolicyCategory.valueOf(category) : null;
        com.policy.tracker.enums.PolicyStatus stat = status != null ?
                com.policy.tracker.enums.PolicyStatus.valueOf(status) : null;

        return ResponseEntity.ok(policyService.searchPolicies(search, cat, stat, pageable));
    }

    @GetMapping("/policies/{id}")
    public ResponseEntity<PolicyResponse> getPolicy(@PathVariable Long id) {
        return ResponseEntity.ok(policyService.getPolicy(id));
    }

    @GetMapping("/policies/{id}/analytics")
    public ResponseEntity<PolicyAnalytics> getAnalytics(@PathVariable Long id) {
        return ResponseEntity.ok(policyService.getPolicyAnalytics(id));
    }

    @PostMapping("/policies/{id}/comments")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long id,
            @RequestBody CreateCommentRequest request,
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(policyService.addComment(id, userId, request));
    }

    @PostMapping("/policies/{id}/votes")
    public ResponseEntity<VoteResponse> castVote(
            @PathVariable Long id,
            @RequestBody CastVoteRequest request,
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(policyService.castVote(id, userId, request));
    }

    @GetMapping("/policies/{id}/votes/tally")
    public ResponseEntity<VoteTally> getVoteTally(@PathVariable Long id) {
        return ResponseEntity.ok(policyService.getVoteTally(id));
    }

    @PostMapping("/policies/{id}/subscribe")
    public ResponseEntity<Void> subscribe(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId) {
        policyService.subscribeToPolicy(id, userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/notifications")
    public ResponseEntity<?> getNotifications(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(notificationService.getUnreadNotifications(userId));
    }
}
