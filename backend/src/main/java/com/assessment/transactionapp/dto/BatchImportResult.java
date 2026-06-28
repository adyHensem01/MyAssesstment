package com.assessment.transactionapp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Summary returned after a batch import run - rows read / inserted / skipped,
 * plus the reasons for any skipped rows so a bad file doesn't fail silently.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchImportResult {
    private int rowsRead;
    private int rowsInserted;
    private int rowsSkipped;
    private List<String> skippedReasons;
    private long durationMillis;
}
