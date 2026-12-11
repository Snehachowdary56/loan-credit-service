package com.sneha.loans;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Loan application and credit-decisioning microservice.
 *
 * <p>Accepts loan applications over a versioned REST API, runs them through a
 * transparent rules-based decision engine, and persists the outcome.</p>
 */
@SpringBootApplication
public class LoanCreditApplication {

    public static void main(String[] args) {
        SpringApplication.run(LoanCreditApplication.class, args);
    }
}
