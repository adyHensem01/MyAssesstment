package com.assessment.transactionapp.service;

import com.assessment.transactionapp.dto.PagedResponse;
import com.assessment.transactionapp.dto.TransactionResponse;
import com.assessment.transactionapp.dto.TransactionUpdateRequest;
import org.springframework.data.domain.Pageable;

public interface TransactionService {

    PagedResponse<TransactionResponse> list(Pageable pageable);

    PagedResponse<TransactionResponse> search(String customerId, String accountNumber, String description, Pageable pageable);

    TransactionResponse getById(Long id);

    TransactionResponse updateDescription(Long id, TransactionUpdateRequest request);
}
