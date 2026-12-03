package com.example.transactions.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record TransactionResponse(
        String transactionDate,
        String accountNumber,
        String accountHolderName,
        String amount,
        @Schema(allowableValues = {"Pending", "Settled", "Failed"}) String status
) {}
