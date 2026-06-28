package com.assessment.transactionapp.batch;

import java.io.InputStream;
import java.util.List;

/**
 * Strategy pattern: BatchImportService depends on this interface, not on
 * any specific file format. Today's source file is pipe-delimited; adding
 * support for CSV or JSON tomorrow means writing a new implementation of
 * this interface, not modifying BatchImportService (open/closed principle).
 */
public interface FileParser {

    /**
     * Parses every data line in the stream into a ParsedTransaction.
     * Implementations should not throw on a single malformed line - they
     * should record it as a ParseFailure instead, so one bad row doesn't
     * kill the whole batch. See ParseOutcome.
     */
    ParseOutcome parse(InputStream inputStream);

    /**
     * Result of parsing a file: the rows that parsed cleanly, plus the rows
     * that didn't (with a human-readable reason for each).
     */
    record ParseOutcome(List<ParsedTransaction> parsed, List<ParseFailure> failures, int totalLinesRead) {
    }

    record ParseFailure(int lineNumber, String rawLine, String reason) {
    }
}
