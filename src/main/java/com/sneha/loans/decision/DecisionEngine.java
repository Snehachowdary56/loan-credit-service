package com.sneha.loans.decision;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Transparent, rules-based credit-decisioning engine.
 *
 * <p>Pure logic with no framework or database dependencies, so it is fully unit
 * testable. Given an applicant's profile it returns an APPROVE / REFER / DECLINE
 * outcome together with the reasons, the assigned APR and the estimated monthly
 * payment.</p>
 */
@Component
public class DecisionEngine {

    public enum Outcome { APPROVE, REFER, DECLINE }

    public record Result(Outcome outcome, double apr, BigDecimal estimatedMonthlyPayment,
                         double debtToIncomeRatio, List<String> reasons) {
    }

    // Policy thresholds
    static final int MIN_CREDIT_SCORE = 600;
    static final int REFER_CREDIT_SCORE = 660;
    static final double MAX_DTI = 0.43;
    static final double REFER_DTI = 0.36;
    static final int MIN_EMPLOYMENT_YEARS = 1;
    static final double MAX_LOAN_TO_INCOME = 5.0;

    public Result decide(int creditScore, BigDecimal annualIncome, BigDecimal amount,
                         int termMonths, BigDecimal existingMonthlyDebt, int employmentYears) {

        double apr = aprForScore(creditScore);
        BigDecimal monthlyPayment = estimateMonthlyPayment(amount, apr, termMonths);
        BigDecimal monthlyIncome = annualIncome.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);

        double dti = monthlyIncome.signum() == 0 ? Double.MAX_VALUE
                : existingMonthlyDebt.add(monthlyPayment)
                    .divide(monthlyIncome, 4, RoundingMode.HALF_UP).doubleValue();

        double loanToIncome = annualIncome.signum() == 0 ? Double.MAX_VALUE
                : amount.divide(annualIncome, 4, RoundingMode.HALF_UP).doubleValue();

        List<String> reasons = new ArrayList<>();
        Outcome outcome = Outcome.APPROVE;

        // Hard declines
        if (creditScore < MIN_CREDIT_SCORE) {
            outcome = Outcome.DECLINE;
            reasons.add("Credit score " + creditScore + " is below the minimum of " + MIN_CREDIT_SCORE);
        }
        if (dti > MAX_DTI) {
            outcome = Outcome.DECLINE;
            reasons.add(String.format("Debt-to-income ratio %.2f exceeds the maximum of %.2f", dti, MAX_DTI));
        }
        if (loanToIncome > MAX_LOAN_TO_INCOME) {
            outcome = Outcome.DECLINE;
            reasons.add(String.format("Requested amount is %.1fx annual income (max %.1fx)",
                    loanToIncome, MAX_LOAN_TO_INCOME));
        }

        // Refer for manual review (only if not already declined)
        if (outcome != Outcome.DECLINE) {
            if (creditScore < REFER_CREDIT_SCORE) {
                outcome = Outcome.REFER;
                reasons.add("Credit score " + creditScore + " is in the manual-review band");
            }
            if (dti > REFER_DTI) {
                outcome = Outcome.REFER;
                reasons.add(String.format("Debt-to-income ratio %.2f is in the manual-review band", dti));
            }
            if (employmentYears < MIN_EMPLOYMENT_YEARS) {
                outcome = Outcome.REFER;
                reasons.add("Employment history under " + MIN_EMPLOYMENT_YEARS + " year");
            }
        }

        if (outcome == Outcome.APPROVE) {
            reasons.add("Meets all automated approval criteria");
        }

        return new Result(outcome, apr, monthlyPayment, round4(dti), reasons);
    }

    /** Risk-based pricing: better scores get a lower APR. */
    static double aprForScore(int creditScore) {
        if (creditScore >= 760) return 0.0599;
        if (creditScore >= 700) return 0.0899;
        if (creditScore >= 660) return 0.1299;
        if (creditScore >= 600) return 0.1799;
        return 0.2399;
    }

    /** Standard amortized monthly payment. */
    public static BigDecimal estimateMonthlyPayment(BigDecimal principal, double apr, int termMonths) {
        if (termMonths <= 0) {
            return BigDecimal.ZERO;
        }
        double p = principal.doubleValue();
        double r = apr / 12.0;
        double payment;
        if (r == 0.0) {
            payment = p / termMonths;
        } else {
            payment = p * r / (1 - Math.pow(1 + r, -termMonths));
        }
        return BigDecimal.valueOf(payment).setScale(2, RoundingMode.HALF_UP);
    }

    private static double round4(double v) {
        if (v == Double.MAX_VALUE) return v;
        return Math.round(v * 10000.0) / 10000.0;
    }
}
