package com.Gabriel27Oliver.budgeting.infrastructure.persistence;

import com.Gabriel27Oliver.budgeting.domain.model.Transaction;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionCategory;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionId;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionType;
import com.Gabriel27Oliver.budgeting.domain.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TransactionRepositoryAdapter implements TransactionRepository {

    private final TransactionJpaRepository jpaRepository;

    @Override
    public Transaction save(Transaction transaction) {
        TransactionEntity saved = jpaRepository.save(TransactionEntity.fromDomain(transaction));
        return saved.toDomain();
    }

    @Override
    public Optional<Transaction> findById(TransactionId id) {
        return jpaRepository.findById(id.value()).map(TransactionEntity::toDomain);
    }

    @Override
    public List<Transaction> findAll() {
        return jpaRepository.findAll().stream().map(TransactionEntity::toDomain).toList();
    }

    @Override
    public List<Transaction> findByType(TransactionType type) {
        return jpaRepository.findByType(type).stream().map(TransactionEntity::toDomain).toList();
    }

    @Override
    public List<Transaction> findByCategory(TransactionCategory category) {
        return jpaRepository.findByCategory(category).stream().map(TransactionEntity::toDomain).toList();
    }
}