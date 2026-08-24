package com.Gabriel27Oliver.budgeting.application.usecase;

import com.Gabriel27Oliver.budgeting.domain.model.Transaction;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionCategory;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionType;
import com.Gabriel27Oliver.budgeting.domain.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CreateTransactionUseCase {

    private final TransactionRepository transactionRepository;

    public Transaction execute(BigDecimal amount, TransactionType type, TransactionCategory category,
                               String description, LocalDateTime occurredAt) {
        Transaction transaction = Transaction.create(amount, type, category, description, occurredAt);
        return transactionRepository.save(transaction);
    }
}