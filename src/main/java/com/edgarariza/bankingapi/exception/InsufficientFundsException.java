package com.edgarariza.bankingapi.exception;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(Long accountId) {
        super("Saldo insuficiente en la cuenta con id " + accountId + " para realizar la operación");
    }
}
