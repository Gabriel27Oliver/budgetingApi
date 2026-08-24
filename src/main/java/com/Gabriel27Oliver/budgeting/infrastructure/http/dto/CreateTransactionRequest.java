package com.Gabriel27Oliver.budgeting.infrastructure.http.dto;

import com.Gabriel27Oliver.budgeting.domain.model.TransactionCategory;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionType;

import java.math.BigDecimal;

public record CreateTransactionRequest(
        BigDecimal amount,
        TransactionType type,
        TransactionCategory category,
        String description) {
}