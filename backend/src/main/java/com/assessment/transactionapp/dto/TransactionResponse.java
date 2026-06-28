package com.assessment.transactionapp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * What the API returns to clients. Deliberately separate from the JPA
 * entity so the DB schema can evolve without breaking the API contract.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionResponse {

    private Long id;
    private String accountNumber;
    private BigDecimal trxAmount;
    private String description;
    private LocalDate trxDate;
    private LocalTime trxTime;
    private String customerId;

    /**
     * Sent back to the client so it can be echoed in a later PUT request.
     * This is what makes the optimistic-locking / 409 flow work end to end.
     */
    private Long version;
}
