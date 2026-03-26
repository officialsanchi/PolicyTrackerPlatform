package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
@Data
public class CreateProjectRequest {
    private Long ministryId;
    private String projectCode;
    private String projectName;
    private String description;
    private String location;
    private String contractorName;
    private LocalDate startDate;
    private LocalDate expectedCompletionDate;
    private BigDecimal budgetAllocation;
    private String procurementMethod;
}
