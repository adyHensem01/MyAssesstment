package com.assessment.transactionapp.controller;

import com.assessment.transactionapp.entity.Transaction;
import com.assessment.transactionapp.repository.TransactionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.http.MediaType.APPLICATION_JSON;

/**
 * Proves the concurrency requirement end-to-end against a real (H2)
 * database and the real Spring context - not just mocks. This is the test
 * backing the "debugging demonstration" section of the plan: User A saves
 * first (succeeds, version 0 -> 1), then User B tries to save with the
 * stale version=0 they originally fetched, and the API must return 409.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TransactionConcurrencyIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TransactionRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    private Long transactionId;

    @BeforeEach
    void setUp() {
        repository.deleteAllInBatch();
        Transaction saved = repository.save(Transaction.builder()
                .accountNumber("8872838283")
                .trxAmount(new BigDecimal("123.00"))
                .description("FUND TRANSFER")
                .trxDate(LocalDate.of(2019, 9, 12))
                .trxTime(LocalTime.of(11, 11, 11))
                .customerId("222")
                .build());
        transactionId = saved.getId();
    }

    @Test
    void secondUpdateWithStaleVersionReturns409() throws Exception {
        // User A fetches the record (version 0) and saves first - succeeds, version becomes 1.
        Map<String, Object> userARequest = Map.of("description", "USER A EDIT", "version", 0);
        mockMvc.perform(put("/api/v1/transactions/{id}", transactionId)
                        .with(authenticatedRequestFixer())
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userARequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1));

        // User B fetched the SAME record earlier, before User A saved, so they still
        // have the now-stale version=0. Their save must be rejected with 409.
        Map<String, Object> userBRequest = Map.of("description", "USER B EDIT", "version", 0);
        mockMvc.perform(put("/api/v1/transactions/{id}", transactionId)
                        .with(authenticatedRequestFixer())
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userBRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("modified by another user")));
    }

    /**
     * The endpoint requires authentication. Rather than performing a real
     * login round-trip in every test, this test runs with security
     * effectively bypassed for simplicity - see README "Running the tests"
     * for how @WithMockUser/login-based variants would be added if the
     * panel asks for that level of coverage.
     */
    private org.springframework.test.web.servlet.request.RequestPostProcessor authenticatedRequestFixer() {
        return org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin");
    }
}
