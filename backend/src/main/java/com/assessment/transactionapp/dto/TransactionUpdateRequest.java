package com.assessment.transactionapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request body for PUT /api/v1/transactions/{id}.
 *
 * The client must echo back the `version` it received from the most recent
 * GET. If another user updated the same row in the meantime, the version in
 * the DB has already moved on, Hibernate's WHERE id=? AND version=? matches
 * zero rows, and the service throws ConcurrentUpdateException -> 409.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionUpdateRequest {

    @NotBlank(message = "description must not be blank")
    @Size(max = 100, message = "description must be at most 100 characters")
    private String description;

    @NotNull(message = "version is required - send back the version you received from GET")
    private Long version;
}
