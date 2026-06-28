package com.assessment.transactionapp.batch;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses files matching dataSource.txt's layout:
 *
 *   ACCOUNT_NUMBER|TRX_AMOUNT|DESCRIPTION|TRX_DATE|TRX_TIME|CUSTOMER_ID
 *   8872838283|123.00|FUND TRANSFER|2019-09-12|11:11:11|222
 *
 * The header row (first line) is always skipped. Each subsequent line is
 * parsed independently - a malformed line is recorded as a ParseFailure and
 * the loop continues, so one bad row never kills the whole batch.
 */
@Slf4j
@Component
public class PipeDelimitedTransactionParser implements FileParser {

    private static final String DELIMITER = "\\|";
    private static final int EXPECTED_FIELDS = 6;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public ParseOutcome parse(InputStream inputStream) {
        List<ParsedTransaction> parsed = new ArrayList<>();
        List<ParseFailure> failures = new ArrayList<>();
        int lineNumber = 0;
        int dataLinesRead = 0;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (lineNumber == 1) {
                    // header row, e.g. ACCOUNT_NUMBER|TRX_AMOUNT|...
                    continue;
                }
                if (line.isBlank()) {
                    continue;
                }

                dataLinesRead++;
                try {
                    parsed.add(parseLine(line));
                } catch (Exception ex) {
                    failures.add(new ParseFailure(lineNumber, line, ex.getMessage()));
                    log.warn("Skipping malformed line {}: {} (reason: {})", lineNumber, line, ex.getMessage());
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read import file", e);
        }

        return new ParseOutcome(parsed, failures, dataLinesRead);
    }

    private ParsedTransaction parseLine(String line) {
        String[] fields = line.split(DELIMITER);
        if (fields.length != EXPECTED_FIELDS) {
            throw new IllegalArgumentException(
                    "Expected " + EXPECTED_FIELDS + " fields, found " + fields.length);
        }

        String accountNumber = fields[0].trim();
        BigDecimal trxAmount = parseAmount(fields[1].trim());
        String description = fields[2].trim();
        LocalDate trxDate = parseDate(fields[3].trim());
        LocalTime trxTime = parseTime(fields[4].trim());
        String customerId = fields[5].trim();

        if (accountNumber.isEmpty()) {
            throw new IllegalArgumentException("accountNumber is blank");
        }
        if (description.isEmpty()) {
            throw new IllegalArgumentException("description is blank");
        }
        if (customerId.isEmpty()) {
            throw new IllegalArgumentException("customerId is blank");
        }

        return ParsedTransaction.builder()
                .accountNumber(accountNumber)
                .trxAmount(trxAmount)
                .description(description)
                .trxDate(trxDate)
                .trxTime(trxTime)
                .customerId(customerId)
                .build();
    }

    private BigDecimal parseAmount(String raw) {
        try {
            BigDecimal amount = new BigDecimal(raw);
            if (amount.signum() < 0) {
                throw new IllegalArgumentException("trxAmount must not be negative: " + raw);
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("trxAmount is not a valid number: " + raw);
        }
    }

    private LocalDate parseDate(String raw) {
        try {
            return LocalDate.parse(raw, DATE_FORMAT);
        } catch (Exception e) {
            throw new IllegalArgumentException("trxDate is not a valid yyyy-MM-dd date: " + raw);
        }
    }

    private LocalTime parseTime(String raw) {
        try {
            return LocalTime.parse(raw, TIME_FORMAT);
        } catch (Exception e) {
            throw new IllegalArgumentException("trxTime is not a valid HH:mm:ss time: " + raw);
        }
    }
}
