package com.chidinma.Policy.Tracker.Platform.service;

import com.chidinma.Policy.Tracker.Platform.entity.*;
import com.chidinma.Policy.Tracker.Platform.enums.NotificationType;
import com.chidinma.Policy.Tracker.Platform.enums.PolicyStatus;
import jakarta.transaction.Transactional;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final EmailService emailService;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository,
                               SimpMessagingTemplate messagingTemplate,
                               EmailService emailService) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
        this.emailService = emailService;
    }

    @Transactional
    public void notifyStatusChange(Policy policy, PolicyStatus oldStatus, PolicyStatus newStatus) {
        String title = String.format("Bill %s Advanced", policy.getBillNumber());
        String message = String.format("'%s' moved from %s to %s",
                policy.getTitle(), oldStatus.getDisplayName(), newStatus.getDisplayName());

        // Notify subscribers
        List<User> subscribers = userRepository.findBySubscribedPoliciesContaining(policy);

        for (User user : subscribers) {
            createNotification(user, policy, NotificationType.STATUS_CHANGE, title, message);
        }

        // Notify sponsor
        if (policy.getSponsor() != null) {
            // Find user account for legislator
            userRepository.findByEmail(policy.getSponsor().getContactEmail())
                    .ifPresent(user -> createNotification(user, policy, NotificationType.STATUS_CHANGE, title, message));
        }

        // WebSocket broadcast
        messagingTemplate.convertAndSend("/topic/policy/" + policy.getId() + "/status",
                new StatusChangeEvent(policy.getId(), oldStatus, newStatus, message));
    }

    @Transactional
    public void notifyNewComment(Policy policy, CitizenComment comment) {
        String title = "New Comment on Bill You're Following";
        String message = String.format("%s commented on '%s'",
                comment.getUser().getFullName(), policy.getTitle());

        // Notify sponsor
        if (policy.getSponsor() != null) {
            userRepository.findByEmail(policy.getSponsor().getContactEmail())
                    .ifPresent(user -> createNotification(user, policy, NotificationType.NEW_COMMENT, title, message));
        }

        // Notify thread participants (if reply)
        if (comment.getParentComment() != null) {
            User parentAuthor = comment.getParentComment().getUser();
            if (!parentAuthor.getId().equals(comment.getUser().getId())) {
                createNotification(parentAuthor, policy, NotificationType.NEW_COMMENT,
                        "Someone replied to your comment", message);
            }
        }
    }

    @Transactional
    public void notifyVoteMilestone(Policy policy, int milestone) {
        String title = String.format("Vote Milestone Reached: %d votes!", milestone);
        String message = String.format("Bill '%s' has received %d citizen votes. Keep engaging!",
                policy.getTitle(), milestone);

        // Notify all subscribers
        List<User> subscribers = userRepository.findBySubscribedPoliciesContaining(policy);
        for (User user : subscribers) {
            createNotification(user, policy, NotificationType.VOTE_MILESTONE, title, message);
        }
    }

    @Transactional
    public void notifyPublicHearing(Policy policy, String hearingDetails) {
        String title = "Public Hearing Scheduled";
        String message = String.format("Public hearing for '%s': %s",
                policy.getTitle(), hearingDetails);

        List<User> subscribers = userRepository.findBySubscribedPoliciesContaining(policy);
        for (User user : subscribers) {
            if (user.getEmailNotifications()) {
                createNotification(user, policy, NotificationType.PUBLIC_HEARING, title, message);
            }
        }
    }

    private void createNotification(User user, Policy policy, NotificationType type,
                                    String title, String message) {
        Notification notification = Notification.builder()
                .user(user)
                .policy(policy)
                .type(type)
                .title(title)
                .message(message)
                .actionUrl("/policies/" + policy.getId())
                .isRead(false)
                .build();

        Notification saved = notificationRepository.save(notification);

        // Real-time WebSocket
        messagingTemplate.convertAndSend("/topic/user/" + user.getId() + "/notifications", saved);

        // Email if enabled
        if (user.getEmailNotifications() && shouldEmail(type)) {
            emailService.sendNotificationEmail(user.getEmail(), title, message);
            saved.setIsEmailSent(true);
            notificationRepository.save(saved);
        }
    }

    private boolean shouldEmail(NotificationType type) {
        return type == NotificationType.STATUS_CHANGE ||
                type == NotificationType.PUBLIC_HEARING ||
                type == NotificationType.VOTING_REMINDER;
    }

    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }


}
