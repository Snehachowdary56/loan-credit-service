package com.sneha.loans.loan;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class LoanDtos {

    private LoanDtos() {
    }

    public record LoanApplicationRequest(
            @NotBlank String applicantName,
            @NotNull @DecimalMin(value = "500.00", message = "minimum loan amount is 500") BigDecimal amount,
            @Min(6) @Max(120) int termMonths,
            @NotNull @DecimalMin(value = "0.00") BigDecimal annualIncome,
            @Min(300) @Max(900) int creditScore,
            @NotNull @DecimalMin(value = "0.00") BigDecimal existingMonthlyDebt,
            @Min(0) @Max(60) int employmentYears) {
    }

    public record LoanDecisionResponse(
            Long id,
            String applicantName,
            BigDecimal amount,
            int termMonths,
            String decision,
            double apr,
            BigDecimal estimatedMonthlyPayment,
            double debtToIncomeRatio,
            List<String> reasons,
            Instant createdAt) {

        public static LoanDecisionResponse from(LoanApplication a, List<String> reasons) {
            return new LoanDecisionResponse(
                    a.getId(), a.getApplicantName(), a.getAmount(), a.getTermMonths(),
                    a.getDecision(), a.getApr(), a.getEstimatedMonthlyPayment(),
                    a.getDebtToIncomeRatio(), reasons, a.getCreatedAt());
        }
    }
}
