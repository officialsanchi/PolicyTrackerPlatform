package com.chidinma.Public.Budget.Transparency.Platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class UploadBudgetRequest {
    @NotNull
    private Long governmentTierId;

    @NotBlank
    private String fiscalYear;

    private LocalDate startDate;
    private LocalDate endDate;

    @NotNull
    private BigDecimal totalBudgetAmount;

    private List<BudgetItemUpload> lineItems;
}
