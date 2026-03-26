package com.chidinma.Public.Budget.Transparency.Platform.service;

import com.chidinma.Public.Budget.Transparency.Platform.dto.BudgetSummaryResponse;
import com.chidinma.Public.Budget.Transparency.Platform.dto.LineItemDetail;
import com.chidinma.Public.Budget.Transparency.Platform.dto.MinistryBudgetDetail;
import com.chidinma.Public.Budget.Transparency.Platform.dto.VarianceAnalysis;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.opencsv.CSVWriter;
import jakarta.persistence.Table;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportService {

    private final BudgetService budgetService;
    private final ProjectService projectService;
    private final AnalyticsService analyticsService;

    public ReportService(BudgetService budgetService,
                         ProjectService projectService,
                         AnalyticsService analyticsService) {
        this.budgetService = budgetService;
        this.projectService = projectService;
        this.analyticsService = analyticsService;
    }

    public byte[] generateBudgetReportPDF(Long fiscalYearId) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            // Title
            document.add(new Paragraph("PUBLIC BUDGET REPORT").setBold().setFontSize(20));
            document.add(new Paragraph("Fiscal Year: " + fiscalYearId).setFontSize(12));
            document.add(new Paragraph("Generated: " +
                    java.time.LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME)));
            document.add(new Paragraph("\n"));

            // Summary
           BudgetSummaryResponse summary = budgetService.getBudgetSummary(fiscalYearId);
            document.add(new Paragraph("EXECUTIVE SUMMARY").setBold());
            document.add(new Paragraph(String.format("Total Budget: %s", summary.getTotalBudget())));
            document.add(new Paragraph(String.format("Total Spent: %s", summary.getTotalSpent())));
            document.add(new Paragraph(String.format("Utilization Rate: %s%%", summary.getUtilizationRate())));
            document.add(new Paragraph("\n"));

            // Ministry Breakdown
            document.add(new Paragraph("MINISTRY BREAKDOWN").setBold());
            Table table = new Table(4);
            table.addHeaderCell("Ministry");
            table.addHeaderCell("Allocated");
            table.addHeaderCell("Spent");
            table.addHeaderCell("Utilization %");

            List<MinistryBudgetDetail> ministries = budgetService.getMinistryBreakdown(fiscalYearId);
            for (MinistryBudgetDetail m : ministries) {
                table.addCell(m.getMinistryName());
                table.addCell(m.getAllocatedAmount().toString());
                table.addCell(m.getActualSpending().toString());
                table.addCell(m.getUtilizationRate().toString());
            }
            document.add(table);

            // Variance Analysis
            document.add(new Paragraph("\nVARIANCE ANALYSIS").setBold());
            List<VarianceAnalysis> variances = budgetService.getVarianceAnalysis(fiscalYearId);
            for (VarianceAnalysis v : variances) {
                if ("HIGH".equals(v.getRiskLevel())) {
                    document.add(new Paragraph(String.format("⚠ HIGH RISK: %s - %s variance of %s",
                            v.getCategory(), v.getVarianceDirection(), v.getVariance())));
                }
            }

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF", e);
        }
    }

    public String generateBudgetCSV(Long fiscalYearId) {
        StringWriter sw = new StringWriter();
        try (CSVWriter writer = new CSVWriter(sw)) {

            // Header
            String[] header = {"Ministry Code", "Ministry Name", "Item Code", "Item Name",
                    "Economic Category", "Allocated", "Spent", "Utilization %"};
            writer.writeNext(header);

            // Data
            List<MinistryBudgetDetail> ministries = budgetService.getMinistryBreakdown(fiscalYearId);
            for (MinistryBudgetDetail m : ministries) {
                for (LineItemDetail item : m.getTopExpenditures()) {
                    String[] row = {
                            m.getMinistryCode(),
                            m.getMinistryName(),
                            item.getItemCode(),
                            item.getItemName(),
                            item.getEconomicCategory(),
                            item.getAllocated().toString(),
                            item.getSpent().toString(),
                            item.getUtilizationRate().toString()
                    };
                    writer.writeNext(row);
                }
            }

            return sw.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate CSV", e);
        }
    }
}
