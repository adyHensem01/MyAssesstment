package com.assessment.transactionapp.service;

import com.assessment.transactionapp.dto.TransactionResponse;
import com.assessment.transactionapp.dto.TransactionUpdateRequest;
import com.assessment.transactionapp.entity.Transaction;
import com.assessment.transactionapp.exception.ConcurrentUpdateException;
import com.assessment.transactionapp.exception.ResourceNotFoundException;
import com.assessment.transactionapp.mapper.TransactionMapper;
import com.assessment.transactionapp.repository.TransactionRepository;
import com.assessment.transactionapp.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.OptimisticLockingFailureException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private TransactionRepository repository;

    private final TransactionMapper mapper = new TransactionMapper();

    private TransactionServiceImpl service;

    private Transaction existing;

    @BeforeEach
    void setUp() {
        service = new TransactionServiceImpl(repository, mapper);

        existing = Transaction.builder()
                .id(1L)
                .accountNumber("8872838283")
                .trxAmount(new BigDecimal("123.00"))
                .description("FUND TRANSFER")
                .trxDate(LocalDate.of(2019, 9, 12))
                .trxTime(LocalTime.of(11, 11, 11))
                .customerId("222")
                .version(0L)
                .build();
    }

    @Test
    void getByIdReturnsMappedResponseWhenFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        TransactionResponse response = service.getById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getDescription()).isEqualTo("FUND TRANSFER");
        assertThat(response.getVersion()).isEqualTo(0L);
    }

    @Test
    void getByIdThrowsNotFoundWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateDescriptionSucceedsWithCurrentVersion() {
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.saveAndFlush(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionUpdateRequest request = new TransactionUpdateRequest("UPDATED DESCRIPTION", 0L);

        TransactionResponse response = service.updateDescription(1L, request);

        assertThat(response.getDescription()).isEqualTo("UPDATED DESCRIPTION");
    }

    @Test
    void updateDescriptionThrowsConcurrentUpdateExceptionOnStaleVersion() {
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.saveAndFlush(any(Transaction.class)))
                .thenThrow(new OptimisticLockingFailureException("stale version"));

        // Simulates User B sending back version=0 after User A already saved and bumped it to 1.
        TransactionUpdateRequest staleRequest = new TransactionUpdateRequest("ANOTHER EDIT", 0L);

        assertThatThrownBy(() -> service.updateDescription(1L, staleRequest))
                .isInstanceOf(ConcurrentUpdateException.class)
                .hasMessageContaining("modified by another user");
    }
}
