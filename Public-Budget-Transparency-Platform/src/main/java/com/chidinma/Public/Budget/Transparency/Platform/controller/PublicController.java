package com.chidinma.Public.Budget.Transparency.Platform.controller;

import com.chidinma.Public.Budget.Transparency.Platform.dto.*;
import com.chidinma.Public.Budget.Transparency.Platform.service.AnalyticsService;
import com.chidinma.Public.Budget.Transparency.Platform.service.BudgetService;
import com.chidinma.Public.Budget.Transparency.Platform.service.ProjectService;
import com.chidinma.Public.Budget.Transparency.Platform.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
@CrossOrigin(origins = "*")
public class PublicController {
    private final BudgetService budgetService;
    private final ProjectService projectService;
    private final AnalyticsService analyticsService;
    private final ReportService reportService;

    public PublicController(BudgetService budgetService,
                            ProjectService projectService,
                            AnalyticsService analyticsService,
                            ReportService reportService) {
        this.budgetService = budgetService;
        this.projectService = projectService;
        this.analyticsService = analyticsService;
        this.reportService = reportService;
    }

    @GetMapping("/budgets/{fiscalYearId}/summary")
    public ResponseEntity<BudgetSummaryResponse> getBudgetSummary(
            @PathVariable Long fiscalYearId) {
        return ResponseEntity.ok(budgetService.getBudgetSummary(fiscalYearId));
    }

    @GetMapping("/budgets/{fiscalYearId}/ministries")
    public ResponseEntity<List<MinistryBudgetDetail>> getMinistryBreakdown(
            @PathVariable Long fiscalYearId) {
        return ResponseEntity.ok(budgetService.getMinistryBreakdown(fiscalYearId));
    }

    @GetMapping("/projects/dashboard")
    public ResponseEntity<ProjectTrackingDashboard> getProjectDashboard(
            @RequestParam(required = false) Long ministryId) {
        return ResponseEntity.ok(projectService.getProjectDashboard(ministryId));
    }

    @GetMapping("/analytics/dashboard/{fiscalYearId}")
    public ResponseEntity<DashboardAnalytics> getDashboardAnalytics(
            @PathVariable Long fiscalYearId) {
        return ResponseEntity.ok(analyticsService.getDashboardAnalytics(fiscalYearId));
    }

    @GetMapping("/visualizations/{fiscalYearId}")
    public ResponseEntity<VisualizationData> getVisualizationData(
            @PathVariable Long fiscalYearId) {
        return ResponseEntity.ok(analyticsService.getVisualizationData(fiscalYearId));
    }

    @GetMapping("/reports/{fiscalYearId}/pdf")
    public ResponseEntity<org.springframework.core.io.Resource> downloadPDF(
            @PathVariable Long fiscalYearId) {
        byte[] pdf = reportService.generateBudgetReportPDF(fiscalYearId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=budget-report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(new org.springframework.core.io.ByteArrayResource(pdf));
    }

    @GetMapping("/reports/{fiscalYearId}/csv")
    public ResponseEntity<String> downloadCSV(@PathVariable Long fiscalYearId) {
        String csv = reportService.generateBudgetCSV(fiscalYearId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=budget-data.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(csv);
    }
}
