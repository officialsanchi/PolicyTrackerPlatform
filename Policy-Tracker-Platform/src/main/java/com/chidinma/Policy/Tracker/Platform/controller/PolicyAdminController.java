package com.chidinma.Policy.Tracker.Platform.controller;

import com.chidinma.Policy.Tracker.Platform.dto.CreatePolicyRequest;
import com.chidinma.Policy.Tracker.Platform.dto.PolicyResponse;
import com.chidinma.Policy.Tracker.Platform.service.PolicyService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'LEGISLATIVE_CLERK', 'LEGISLATOR')")
public class PolicyAdminController {
    private final PolicyService policyService;

    public PolicyAdminController(PolicyService policyService) {
        this.policyService = policyService;
    }

    @PostMapping("/policies")
    public ResponseEntity<PolicyResponse> createPolicy(
            @Valid @RequestBody CreatePolicyRequest request,
            @AuthenticationPrincipal String userId) {
        return ResponseEntity.ok(policyService.createPolicy(request, userId));
    }

    @PostMapping("/policies/{id}/advance")
    public ResponseEntity<PolicyResponse> advancePolicy(
            @PathVariable Long id,
            @RequestParam String event,
            @RequestParam String reason,
            @AuthenticationPrincipal String userId) {
        return ResponseEntity.ok(policyService.advancePolicy(
                id,
                com.policy.tracker.workflow.PolicyEvent.valueOf(event),
                reason,
                userId
        ));
    }

    @PostMapping("/policies/{id}/committee")
    public ResponseEntity<PolicyResponse> assignCommittee(
            @PathVariable Long id,
            @RequestParam Long committeeId) {
        return ResponseEntity.ok(policyService.assignToCommittee(id, committeeId));
    }
}
