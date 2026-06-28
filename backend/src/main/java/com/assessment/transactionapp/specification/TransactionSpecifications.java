package com.assessment.transactionapp.specification;

import com.assessment.transactionapp.entity.Transaction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

/**
 * Specification pattern: each method returns a composable filter that is
 * only applied when the corresponding search parameter is present. The
 * service combines them with .and(...) - see TransactionServiceImpl#search.
 *
 * This is what keeps the repository clean (no findByCustomerIdAndAccountNumber...
 * method explosion) while still supporting any combination of filters.
 */
public final class TransactionSpecifications {

    private TransactionSpecifications() {
    }

    public static Specification<Transaction> hasCustomerId(String customerId) {
        if (!StringUtils.hasText(customerId)) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("customerId"), customerId);
    }

    public static Specification<Transaction> hasAccountNumber(String accountNumber) {
        if (!StringUtils.hasText(accountNumber)) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("accountNumber"), accountNumber);
    }

    public static Specification<Transaction> descriptionContains(String description) {
        if (!StringUtils.hasText(description)) {
            return null;
        }
        String pattern = "%" + description.toLowerCase() + "%";
        return (root, query, cb) -> cb.like(cb.lower(root.get("description")), pattern);
    }

    /**
     * Combines all non-null specs with AND. Any filter left null by the
     * caller (i.e. not provided in the request) is simply skipped.
     */
    public static Specification<Transaction> combine(String customerId, String accountNumber, String description) {
        Specification<Transaction> spec = Specification.where(null);

        Specification<Transaction> byCustomer = hasCustomerId(customerId);
        if (byCustomer != null) {
            spec = spec.and(byCustomer);
        }

        Specification<Transaction> byAccount = hasAccountNumber(accountNumber);
        if (byAccount != null) {
            spec = spec.and(byAccount);
        }

        Specification<Transaction> byDescription = descriptionContains(description);
        if (byDescription != null) {
            spec = spec.and(byDescription);
        }

        return spec;
    }
}
