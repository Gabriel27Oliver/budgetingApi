package com.Gabriel27Oliver.budgeting.domain.exception;

import java.math.BigDecimal;

public class InvalidTransactionAmountException extends RuntimeException {
    public InvalidTransactionAmountException(BigDecimal amount) {
        super("O valor da transação deve ser maior que zero, recebido: " + amount);
    }
}