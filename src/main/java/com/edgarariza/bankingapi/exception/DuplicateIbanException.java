package com.edgarariza.bankingapi.exception;

public class DuplicateIbanException extends RuntimeException {
    public DuplicateIbanException(String iban) {
        super("Ya existe una cuenta registrada con el IBAN " + iban);
    }
}
