package com.assessment.transactionapp.repository;

import com.assessment.transactionapp.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * JpaSpecificationExecutor is what lets the service combine optional filters
 * (customerId / accountNumber / description) dynamically instead of needing
 * a findByX, findByY, findByXAndY, ... explosion of derived query methods.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long>,
        JpaSpecificationExecutor<Transaction> {
}
