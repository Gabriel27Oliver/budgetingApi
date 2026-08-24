package com.Gabriel27Oliver.budgeting.domain.model;

import com.Gabriel27Oliver.budgeting.domain.exception.InvalidTransactionAmountException;
import com.Gabriel27Oliver.budgeting.domain.exception.InvalidTransactionTypeException;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
public class Transaction {
    private final TransactionId id;
    private final BigDecimal amount;
    private final TransactionType type;
    private final TransactionCategory category;
    private final String description;
    private final LocalDateTime occurredAt;

    public Transaction(TransactionId id, BigDecimal amount, TransactionType type,
                       TransactionCategory category, String description, LocalDateTime occurredAt) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionAmountException(amount);
        }
        if (type == null) {
            throw new InvalidTransactionTypeException();
        }
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.description = description;
        this.occurredAt = occurredAt != null ? occurredAt : LocalDateTime.now();
    }

    public static Transaction create(BigDecimal amount, TransactionType type, TransactionCategory category,
                                     String description, LocalDateTime occurredAt) {
        return new Transaction(TransactionId.newId(), amount, type, category, description, occurredAt);
    }

    public BigDecimal signedAmount() {
        return type == TransactionType.EXPENSE ? amount.negate() : amount;
    }
}