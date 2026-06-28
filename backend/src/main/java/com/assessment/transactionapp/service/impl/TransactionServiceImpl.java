package com.assessment.transactionapp.service.impl;

import com.assessment.transactionapp.dto.PagedResponse;
import com.assessment.transactionapp.dto.TransactionResponse;
import com.assessment.transactionapp.dto.TransactionUpdateRequest;
import com.assessment.transactionapp.entity.Transaction;
import com.assessment.transactionapp.exception.ConcurrentUpdateException;
import com.assessment.transactionapp.exception.ResourceNotFoundException;
import com.assessment.transactionapp.mapper.TransactionMapper;
import com.assessment.transactionapp.repository.TransactionRepository;
import com.assessment.transactionapp.service.TransactionService;
import com.assessment.transactionapp.specification.TransactionSpecifications;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository repository;
    private final TransactionMapper mapper;

    @Override
    public PagedResponse<TransactionResponse> list(Pageable pageable) {
        return toPagedResponse(repository.findAll(pageable));
    }

    @Override
    public PagedResponse<TransactionResponse> search(String customerId, String accountNumber,
                                                       String description, Pageable pageable) {
        Specification<Transaction> spec = TransactionSpecifications.combine(customerId, accountNumber, description);
        return toPagedResponse(repository.findAll(spec, pageable));
    }

    @Override
    public TransactionResponse getById(Long id) {
        Transaction txn = findOrThrow(id);
        return mapper.toResponse(txn);
    }

    /**
     * The make-or-break requirement: optimistic locking via JPA @Version.
     *
     * Flow:
     *  1. Load the row by id.
     *  2. Set the entity's version to the value the client sent us.
     *     (Hibernate uses the in-memory version field as part of the
     *     UPDATE ... WHERE id = ? AND version = ? clause.)
     *  3. Set the new description and flush.
     *  4. If another user already saved a change in between, the WHERE
     *     clause matches zero rows and Hibernate throws
     *     OptimisticLockingFailureException - we catch it and rethrow as
     *     our own ConcurrentUpdateException, which GlobalExceptionHandler
     *     maps to HTTP 409.
     */
    @Override
    @Transactional
    public TransactionResponse updateDescription(Long id, TransactionUpdateRequest request) {
        Transaction txn = findOrThrow(id);

        if (!txn.getVersion().equals(request.getVersion())) {
            log.warn("Optimistic lock conflict updating transaction id={} (client version={}, db version={})",
                    id, request.getVersion(), txn.getVersion());
            throw new ConcurrentUpdateException(
                    "This record was modified by another user. Please refresh and try again.");
        }

        try {
            txn.setDescription(request.getDescription());
            Transaction saved = repository.saveAndFlush(txn);
            return mapper.toResponse(saved);
        } catch (OptimisticLockingFailureException ex) {
            log.warn("Optimistic lock conflict updating transaction id={} (client version={})",
                    id, request.getVersion());
            throw new ConcurrentUpdateException(
                    "This record was modified by another user. Please refresh and try again.");
        }
    }

    private Transaction findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
    }

    private PagedResponse<TransactionResponse> toPagedResponse(Page<Transaction> page) {
        return PagedResponse.<TransactionResponse>builder()
                .content(page.getContent().stream().map(mapper::toResponse).toList())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}
