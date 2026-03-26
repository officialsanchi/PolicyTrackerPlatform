package com.chidinma.Public.Budget.Transparency.Platform.controller;

import com.chidinma.Public.Budget.Transparency.Platform.dto.BudgetSummaryResponse;
import com.chidinma.Public.Budget.Transparency.Platform.dto.CreateProjectRequest;
import com.chidinma.Public.Budget.Transparency.Platform.dto.ProjectDetailResponse;
import com.chidinma.Public.Budget.Transparency.Platform.dto.UploadBudgetRequest;
import com.chidinma.Public.Budget.Transparency.Platform.service.BudgetService;
import com.chidinma.Public.Budget.Transparency.Platform.service.ProjectService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'TREASURY_OFFICER')")
public class AdminController {
    private final BudgetService budgetService;
    private final ProjectService projectService;

    public AdminController(BudgetService budgetService, ProjectService projectService) {
        this.budgetService = budgetService;
        this.projectService = projectService;
    }

    @PostMapping(value = "/budgets/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BudgetSummaryResponse> uploadBudget(
            @RequestPart("data") UploadBudgetRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return ResponseEntity.ok(budgetService.uploadBudget(request, file));
    }

    @PostMapping("/projects")
    public ResponseEntity<ProjectDetailResponse> createProject(
            @RequestBody CreateProjectRequest request) {
        return ResponseEntity.ok(projectService.createProject(request));
    }

    @PostMapping("/projects/{id}/status")
    public ResponseEntity<Void> updateProjectStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) java.math.BigDecimal amount) {
        projectService.updateProjectStatus(id,
                com.budget.transparency.enums.ProjectStatus.valueOf(status), amount);
        return ResponseEntity.ok().build();
    }
}
