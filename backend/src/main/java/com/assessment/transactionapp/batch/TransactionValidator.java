package com.assessment.transactionapp.batch;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Separate from parsing on purpose: parsing answers "is this text
 * well-formed", validation answers "is this business-acceptable data".
 * Keeping them apart means a parsing-format change (Strategy pattern in
 * FileParser) never has to touch business rules, and vice versa.
 */
@Component
public class TransactionValidator {

    private static final int MAX_ACCOUNT_NUMBER_LENGTH = 20;
    private static final int MAX_DESCRIPTION_LENGTH = 100;
    private static final int MAX_CUSTOMER_ID_LENGTH = 20;
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("999999999999999.99"); // fits DECIMAL(18,2)

    /**
     * Returns the list of validation problems for this row. An empty list
     * means the row is valid. Returning a list (rather than throwing on the
     * first problem) lets the batch log every issue with a single row in
     * one pass, which is more useful in the import summary.
     */
    public List<String> validate(ParsedTransaction txn) {
        List<String> problems = new ArrayList<>();

        if (txn.getAccountNumber() == null || txn.getAccountNumber().length() > MAX_ACCOUNT_NUMBER_LENGTH) {
            problems.add("accountNumber must be 1-" + MAX_ACCOUNT_NUMBER_LENGTH + " characters");
        }
        if (txn.getCustomerId() == null || txn.getCustomerId().length() > MAX_CUSTOMER_ID_LENGTH) {
            problems.add("customerId must be 1-" + MAX_CUSTOMER_ID_LENGTH + " characters");
        }
        if (txn.getDescription() == null || txn.getDescription().isBlank()
                || txn.getDescription().length() > MAX_DESCRIPTION_LENGTH) {
            problems.add("description must be 1-" + MAX_DESCRIPTION_LENGTH + " characters");
        }
        if (txn.getTrxAmount() == null || txn.getTrxAmount().signum() < 0) {
            problems.add("trxAmount must be present and non-negative");
        } else if (txn.getTrxAmount().compareTo(MAX_AMOUNT) > 0) {
            problems.add("trxAmount exceeds the maximum storable value");
        }
        if (txn.getTrxDate() == null) {
            problems.add("trxDate is required");
        }
        if (txn.getTrxTime() == null) {
            problems.add("trxTime is required");
        }

        return problems;
    }
}
