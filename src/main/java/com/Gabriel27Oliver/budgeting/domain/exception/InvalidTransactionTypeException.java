package com.Gabriel27Oliver.budgeting.domain.exception;


public class InvalidTransactionTypeException extends RuntimeException {
  public InvalidTransactionTypeException() {
    super("O tipo da transação é obrigatório: informe INCOME ou EXPENSE");
  }
}