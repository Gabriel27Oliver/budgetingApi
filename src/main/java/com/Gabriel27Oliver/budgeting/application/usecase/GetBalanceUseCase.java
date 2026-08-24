package com.Gabriel27Oliver.budgeting.application.usecase;

import com.Gabriel27Oliver.budgeting.domain.model.Transaction;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionType;
import com.Gabriel27Oliver.budgeting.domain.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class GetBalanceUseCase {

    private final TransactionRepository transactionRepository;

    public BigDecimal execute() {
        return transactionRepository.findAll().stream()
                .map(Transaction::signedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal executeForType(TransactionType type) {
        return transactionRepository.findByType(type).stream()
                .map(Transaction::signedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}