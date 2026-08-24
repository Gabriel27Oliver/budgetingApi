package com.Gabriel27Oliver.budgeting.domain.repository;

import com.Gabriel27Oliver.budgeting.domain.model.Transaction;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionCategory;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionId;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionType;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository {

    Transaction save(Transaction transaction);

    Optional<Transaction> findById(TransactionId id);

    List<Transaction> findAll();

    List<Transaction> findByType(TransactionType type);

    List<Transaction> findByCategory(TransactionCategory category);
}