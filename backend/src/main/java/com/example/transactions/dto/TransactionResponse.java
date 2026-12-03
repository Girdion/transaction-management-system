package com.example.transactions.dto;

public record TransactionResponse(
        String transactionDate,
        String accountNumber,
        String accountHolderName,
        String amount,
        String status
) {}
