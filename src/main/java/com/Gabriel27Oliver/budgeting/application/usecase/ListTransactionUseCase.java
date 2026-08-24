package com.Gabriel27Oliver.budgeting.application.usecase;

import com.Gabriel27Oliver.budgeting.domain.model.Transaction;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionCategory;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionType;
import com.Gabriel27Oliver.budgeting.domain.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListTransactionUseCase {

    private final TransactionRepository transactionRepository;

    public List<Transaction> execute() {
        return transactionRepository.findAll();
    }

    public List<Transaction> execute(TransactionType type) {
        if (type == null) {
            return execute();
        }
        return transactionRepository.findByType(type);
    }

    public List<Transaction> execute(TransactionCategory category) {
        if (category == null) {
            return execute();
        }
        return transactionRepository.findByCategory(category);
    }
}