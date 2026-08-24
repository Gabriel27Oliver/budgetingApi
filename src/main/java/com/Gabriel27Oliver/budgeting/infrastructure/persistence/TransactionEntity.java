package com.Gabriel27Oliver.budgeting.infrastructure.persistence;

import com.Gabriel27Oliver.budgeting.domain.model.Transaction;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionCategory;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionId;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    private TransactionCategory category;

    private String description;

    @Column(nullable = false)
    private LocalDateTime occurredAt;

    public static TransactionEntity fromDomain(Transaction transaction) {
        return new TransactionEntity(
                transaction.getId().value(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getCategory(),
                transaction.getDescription(),
                transaction.getOccurredAt()
        );
    }

    public Transaction toDomain() {
        return new Transaction(
                new TransactionId(id),
                amount,
                type,
                category,
                description,
                occurredAt
        );
    }
}