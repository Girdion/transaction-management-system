package com.example.transactions.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateTransactionRequest(
        @NotBlank String transactionDate,
        @NotBlank String accountNumber,
        @NotBlank String accountHolderName,
        @NotBlank String amount
) {}
