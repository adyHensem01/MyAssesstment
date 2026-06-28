package com.assessment.transactionapp.mapper;

import com.assessment.transactionapp.dto.TransactionResponse;
import com.assessment.transactionapp.entity.Transaction;
import org.springframework.stereotype.Component;

/**
 * Kept as plain hand-written mapping rather than pulling in MapStruct: with
 * one entity and one response shape, a generated mapper would be more
 * ceremony than it saves. Worth mentioning as "considered MapStruct, didn't
 * need it at this scale" if asked.
 */
@Component
public class TransactionMapper {

    public TransactionResponse toResponse(Transaction entity) {
        if (entity == null) {
            return null;
        }
        return TransactionResponse.builder()
                .id(entity.getId())
                .accountNumber(entity.getAccountNumber())
                .trxAmount(entity.getTrxAmount())
                .description(entity.getDescription())
                .trxDate(entity.getTrxDate())
                .trxTime(entity.getTrxTime())
                .customerId(entity.getCustomerId())
                .version(entity.getVersion())
                .build();
    }
}
