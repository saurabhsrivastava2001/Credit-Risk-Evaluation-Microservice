package com.credit.risk.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialMetricsRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Monthly income is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Monthly income must be greater than 0")
    private BigDecimal monthlyIncome;

    @NotNull(message = "Total debt is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Total debt must be non-negative")
    private BigDecimal totalDebt;

    @Min(value = 0, message = "Payment history score must be at least 0")
    @Max(value = 100, message = "Payment history score must be at most 100")
    private Integer paymentHistoryScore;

    @Min(value = 300, message = "Credit score must be at least 300")
    @Max(value = 850, message = "Credit score must be at most 850")
    private Integer creditScore;
}
