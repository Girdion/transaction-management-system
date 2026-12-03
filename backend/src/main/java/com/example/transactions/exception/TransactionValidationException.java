package com.example.transactions.exception;

import java.util.Map;

public class TransactionValidationException extends RuntimeException {
    private final Map<String, String> fieldErrors;

    public TransactionValidationException(Map<String, String> fieldErrors) {
        super("Check the transaction fields and try again.");
        this.fieldErrors = Map.copyOf(fieldErrors);
    }

    public Map<String, String> fieldErrors() {
        return fieldErrors;
    }
}
