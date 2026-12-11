package com.sneha.loans.loan;

import com.sneha.loans.common.NotFoundException;
import com.sneha.loans.decision.DecisionEngine;
import com.sneha.loans.loan.LoanDtos.LoanApplicationRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LoanService {

    private final LoanRepository repository;
    private final DecisionEngine decisionEngine;

    public LoanService(LoanRepository repository, DecisionEngine decisionEngine) {
        this.repository = repository;
        this.decisionEngine = decisionEngine;
    }

    /**
     * Scores a loan application through the decision engine and persists the result.
     * Returns the saved entity plus the list of decision reasons.
     */
    @Transactional
    public Decided apply(LoanApplicationRequest req) {
        DecisionEngine.Result result = decisionEngine.decide(
                req.creditScore(), req.annualIncome(), req.amount(),
                req.termMonths(), req.existingMonthlyDebt(), req.employmentYears());

        LoanApplication entity = new LoanApplication();
        entity.setApplicantName(req.applicantName());
        entity.setAmount(req.amount());
        entity.setTermMonths(req.termMonths());
        entity.setAnnualIncome(req.annualIncome());
        entity.setCreditScore(req.creditScore());
        entity.setExistingMonthlyDebt(req.existingMonthlyDebt());
        entity.setEmploymentYears(req.employmentYears());
        entity.setDecision(result.outcome().name());
        entity.setApr(result.apr());
        entity.setEstimatedMonthlyPayment(result.estimatedMonthlyPayment());
        entity.setDebtToIncomeRatio(result.debtToIncomeRatio());
        entity.setDecisionReasons(String.join(" | ", result.reasons()));

        LoanApplication saved = repository.save(entity);
        return new Decided(saved, result.reasons());
    }

    @Transactional(readOnly = true)
    public List<LoanApplication> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Decided getById(Long id) {
        LoanApplication entity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Loan application " + id + " not found"));
        return new Decided(entity, splitReasons(entity.getDecisionReasons()));
    }

    private static List<String> splitReasons(String joined) {
        if (joined == null || joined.isBlank()) {
            return List.of();
        }
        return List.of(joined.split(" \\| "));
    }

    public record Decided(LoanApplication application, List<String> reasons) {
    }
}
