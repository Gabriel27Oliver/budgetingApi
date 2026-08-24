package com.Gabriel27Oliver.budgeting.application.usecase;

import com.Gabriel27Oliver.budgeting.domain.exception.TransactionNotFoundException;
import com.Gabriel27Oliver.budgeting.domain.model.Transaction;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionId;
import com.Gabriel27Oliver.budgeting.domain.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetTransactionUseCase {

    private final TransactionRepository transactionRepository;

    public Transaction execute(TransactionId id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));
    }
}