package com.assessment.transactionapp.batch;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Intermediate representation between "raw line of text" and "Transaction
 * entity". Keeping this separate from the entity means the parser has no
 * dependency on JPA at all - it's a pure text-to-fields concern.
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ParsedTransaction {
    private String accountNumber;
    private BigDecimal trxAmount;
    private String description;
    private LocalDate trxDate;
    private LocalTime trxTime;
    private String customerId;
}
