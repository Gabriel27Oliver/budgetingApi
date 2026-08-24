package com.Gabriel27Oliver.budgeting.domain.exception;

import com.Gabriel27Oliver.budgeting.domain.model.TransactionId;

public class TransactionNotFoundException extends RuntimeException {
  public TransactionNotFoundException(TransactionId id) {
    super("Transação não encontrada com id: " + id);
  }
}