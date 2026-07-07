package com.edgarariza.bankingapi.exception;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(Long id) {
        super("No se ha encontrado ninguna cuenta con id " + id);
    }
}
