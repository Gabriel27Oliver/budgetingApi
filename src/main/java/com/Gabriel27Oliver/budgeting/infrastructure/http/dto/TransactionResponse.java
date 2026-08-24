package com.Gabriel27Oliver.budgeting.infrastructure.http.dto;

import com.Gabriel27Oliver.budgeting.domain.model.Transaction;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionCategory;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        BigDecimal amount,
        TransactionType type,
        TransactionCategory category,
        String description,
        LocalDateTime occurredAt) {

    public static TransactionResponse fromDomain(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId().value(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getCategory(),
                transaction.getDescription(),
                transaction.getOccurredAt());
    }
}