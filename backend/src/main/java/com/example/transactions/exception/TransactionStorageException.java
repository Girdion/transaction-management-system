package com.example.transactions.exception;

public class TransactionStorageException extends RuntimeException {
    public TransactionStorageException(String message) {
        super(message);
    }

    public TransactionStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
