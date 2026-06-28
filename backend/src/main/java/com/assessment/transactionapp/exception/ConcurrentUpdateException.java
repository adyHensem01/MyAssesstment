package com.assessment.transactionapp.exception;

/**
 * Thrown by the service layer when it catches Hibernate's
 * ObjectOptimisticLockingFailureException and translates it into a
 * domain-specific exception. Kept separate from the raw Hibernate exception
 * so the service/controller layers don't need a direct dependency on
 * Hibernate internals - GlobalExceptionHandler maps this to 409.
 */
public class ConcurrentUpdateException extends RuntimeException {
    public ConcurrentUpdateException(String message) {
        super(message);
    }
}
