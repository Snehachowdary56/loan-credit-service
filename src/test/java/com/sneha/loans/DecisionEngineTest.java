package com.sneha.loans;

import com.sneha.loans.decision.DecisionEngine;
import com.sneha.loans.decision.DecisionEngine.Outcome;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the rules-based credit-decisioning engine (pure logic, no Spring).
 */
class DecisionEngineTest {

    private final DecisionEngine engine = new DecisionEngine();

    private static BigDecimal money(String v) {
        return new BigDecimal(v);
    }

    @Test
    void strongApplicant_isApproved() {
        DecisionEngine.Result r = engine.decide(
                780, money("90000"), money("20000"), 60, money("300"), 5);

        assertThat(r.outcome()).isEqualTo(Outcome.APPROVE);
        assertThat(r.apr()).isEqualTo(0.0599);
        assertThat(r.estimatedMonthlyPayment()).isGreaterThan(BigDecimal.ZERO);
        assertThat(r.debtToIncomeRatio()).isLessThan(0.36);
    }

    @Test
    void lowCreditScore_isDeclined() {
        DecisionEngine.Result r = engine.decide(
                550, money("90000"), money("20000"), 60, money("300"), 5);

        assertThat(r.outcome()).isEqualTo(Outcome.DECLINE);
        assertThat(r.reasons()).anyMatch(s -> s.contains("Credit score"));
    }

    @Test
    void highDebtToIncome_isDeclined() {
        DecisionEngine.Result r = engine.decide(
                700, money("30000"), money("40000"), 36, money("1200"), 4);

        assertThat(r.outcome()).isEqualTo(Outcome.DECLINE);
        assertThat(r.debtToIncomeRatio()).isGreaterThan(0.43);
    }

    @Test
    void midBandCreditScore_isReferred() {
        DecisionEngine.Result r = engine.decide(
                640, money("60000"), money("15000"), 48, money("500"), 3);

        assertThat(r.outcome()).isEqualTo(Outcome.REFER);
    }

    @Test
    void amortizedPayment_isPositiveAndReasonable() {
        BigDecimal payment = DecisionEngine.estimateMonthlyPayment(money("12000"), 0.0899, 24);
        // 12k over 24 months at ~9% APR should be a few hundred a month
        assertThat(payment.doubleValue()).isBetween(500.0, 600.0);
    }
}
