package com.assessment.transactionapp.batch;

import com.assessment.transactionapp.dto.BatchImportResult;
import com.assessment.transactionapp.entity.Transaction;
import com.assessment.transactionapp.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class BatchImportService {

    private static final int BATCH_SIZE = 500;

    private final FileParser fileParser;
    private final TransactionValidator validator;
    private final TransactionRepository repository;

    /** Imports the bundled demo file from the classpath (src/main/resources/dataSource.txt). */
    @Transactional
    public BatchImportResult importFromClasspath() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("dataSource.txt")) {
            if (is == null) {
                throw new IllegalStateException("dataSource.txt not found on classpath");
            }
            return runImport(is);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Imports an arbitrary file from disk, e.g. for re-running against an updated export. */
    @Transactional
    public BatchImportResult importFromFile(String absolutePath) {
        try (InputStream is = new FileInputStream(absolutePath)) {
            return runImport(is);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read file: " + absolutePath, e);
        }
    }

    private BatchImportResult runImport(InputStream inputStream) {
        long start = System.currentTimeMillis();

        FileParser.ParseOutcome outcome = fileParser.parse(inputStream);

        List<String> skippedReasons = new ArrayList<>();
        outcome.failures().forEach(f ->
                skippedReasons.add("Line " + f.lineNumber() + ": " + f.reason() + " (raw: \"" + f.rawLine() + "\")"));

        List<Transaction> toSave = new ArrayList<>();
        for (ParsedTransaction parsed : outcome.parsed()) {
            List<String> problems = validator.validate(parsed);
            if (!problems.isEmpty()) {
                skippedReasons.add("Account " + parsed.getAccountNumber() + ": " + String.join("; ", problems));
                continue;
            }
            toSave.add(Transaction.builder()
                    .accountNumber(parsed.getAccountNumber())
                    .trxAmount(parsed.getTrxAmount())
                    .description(parsed.getDescription())
                    .trxDate(parsed.getTrxDate())
                    .trxTime(parsed.getTrxTime())
                    .customerId(parsed.getCustomerId())
                    .build());
        }

        // Idempotent re-run: clear existing rows, then reload. See class javadoc.
        repository.deleteAllInBatch();

        for (int i = 0; i < toSave.size(); i += BATCH_SIZE) {
            int end = Math.min(i + BATCH_SIZE, toSave.size());
            repository.saveAll(toSave.subList(i, end));
        }

        long durationMillis = System.currentTimeMillis() - start;

        log.info("Batch import complete: read={}, inserted={}, skipped={}, durationMs={}",
                outcome.totalLinesRead(), toSave.size(), skippedReasons.size(), durationMillis);

        return BatchImportResult.builder()
                .rowsRead(outcome.totalLinesRead())
                .rowsInserted(toSave.size())
                .rowsSkipped(skippedReasons.size())
                .skippedReasons(skippedReasons)
                .durationMillis(durationMillis)
                .build();
    }
}
