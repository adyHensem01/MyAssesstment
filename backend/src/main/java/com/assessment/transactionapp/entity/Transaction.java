package com.assessment.transactionapp.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Single denormalized table for this dataset (account / customer / transaction
 * collapsed into one entity). See README "Why a single table?" for the
 * reasoning - short version: the source data is one flat entity, and
 * over-normalizing here adds joins without adding value at this scale.
 */
@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, length = 20)
    private String accountNumber;

    @Column(name = "trx_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal trxAmount;

    @Column(name = "description", nullable = false, length = 100)
    private String description;

    @Column(name = "trx_date", nullable = false)
    private LocalDate trxDate;

    @Column(name = "trx_time", nullable = false)
    private LocalTime trxTime;

    @Column(name = "customer_id", nullable = false, length = 20)
    private String customerId;

    /**
     * Optimistic locking column. Hibernate auto-increments this on every
     * UPDATE and includes "WHERE version = ?" in the SQL. If a concurrent
     * editor already bumped it, zero rows match and Hibernate throws
     * OptimisticLockException -> we translate that to HTTP 409 in
     * GlobalExceptionHandler.
     */
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
