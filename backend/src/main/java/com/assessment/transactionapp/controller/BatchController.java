package com.assessment.transactionapp.controller;

import com.assessment.transactionapp.batch.BatchImportService;
import com.assessment.transactionapp.dto.BatchImportResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Re-triggerable on demand without restarting the app - handy for the live
 * demo ("watch the table reload right now") and for re-running after the
 * source file changes.
 */
@Tag(name = "Batch", description = "Trigger the dataSource.txt batch import")
@RestController
@RequestMapping("/api/v1/batch")
@RequiredArgsConstructor
public class BatchController {

    private final BatchImportService batchImportService;

    @Operation(summary = "Re-import the bundled dataSource.txt (truncates and reloads the transactions table)")
    @PostMapping("/import")
    public ResponseEntity<BatchImportResult> importBundledFile() {
        return ResponseEntity.ok(batchImportService.importFromClasspath());
    }
}
