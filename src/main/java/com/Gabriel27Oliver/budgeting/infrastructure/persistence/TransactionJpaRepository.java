package com.Gabriel27Oliver.budgeting.infrastructure.persistence;

import com.Gabriel27Oliver.budgeting.domain.model.TransactionCategory;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TransactionJpaRepository extends JpaRepository<TransactionEntity, UUID> {

    List<TransactionEntity> findByType(TransactionType type);

    List<TransactionEntity> findByCategory(TransactionCategory category);
}