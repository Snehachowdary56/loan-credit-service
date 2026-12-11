package com.sneha.loans;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Spring integration test: boots the context and drives the loan API end to end.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LoanControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void submitApplication_returnsDecisionAndPersists() throws Exception {
        String payload = """
                {
                  "applicantName": "Grace Hopper",
                  "amount": 20000.00,
                  "termMonths": 60,
                  "annualIncome": 90000.00,
                  "creditScore": 780,
                  "existingMonthlyDebt": 300.00,
                  "employmentYears": 5
                }
                """;

        mockMvc.perform(post("/api/v1/loan-applications")
                        .contentType(APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.decision").value("APPROVE"))
                .andExpect(jsonPath("$.estimatedMonthlyPayment").isNumber())
                .andExpect(jsonPath("$.reasons").isArray());

        mockMvc.perform(get("/api/v1/loan-applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void invalidApplication_isRejected() throws Exception {
        String payload = """
                {
                  "applicantName": "",
                  "amount": 100.00,
                  "termMonths": 3,
                  "annualIncome": 50000.00,
                  "creditScore": 700,
                  "existingMonthlyDebt": 0.00,
                  "employmentYears": 2
                }
                """;

        mockMvc.perform(post("/api/v1/loan-applications")
                        .contentType(APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest());
    }
}
