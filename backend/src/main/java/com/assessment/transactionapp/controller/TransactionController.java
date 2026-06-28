package com.assessment.transactionapp.controller;

import com.assessment.transactionapp.dto.PagedResponse;
import com.assessment.transactionapp.dto.TransactionResponse;
import com.assessment.transactionapp.dto.TransactionUpdateRequest;
import com.assessment.transactionapp.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Transactions", description = "List, search, retrieve and update transactions")
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @Operation(summary = "List transactions, paginated", description = "e.g. ?page=0&size=20&sort=trxDate,desc")
    @GetMapping
    public ResponseEntity<PagedResponse<TransactionResponse>> list(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(transactionService.list(pageable));
    }

    @Operation(summary = "Search transactions by any combination of customerId / accountNumber / description")
    @GetMapping("/search")
    public ResponseEntity<PagedResponse<TransactionResponse>> search(
            @Parameter(description = "Exact match") @RequestParam(required = false) String customerId,
            @Parameter(description = "Exact match") @RequestParam(required = false) String accountNumber,
            @Parameter(description = "Case-insensitive partial match") @RequestParam(required = false) String description,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(transactionService.search(customerId, accountNumber, description, pageable));
    }

    @Operation(summary = "Get a single transaction by id (used to populate the edit screen, including its current version)")
    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getById(id));
    }

    @Operation(
            summary = "Update a transaction's description",
            description = "Send back the 'version' you received from GET. " +
                    "If another user has updated this record since your GET, this returns 409 Conflict."
    )
    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponse> updateDescription(
            @PathVariable Long id,
            @Valid @RequestBody TransactionUpdateRequest request) {
        return ResponseEntity.ok(transactionService.updateDescription(id, request));
    }
}
