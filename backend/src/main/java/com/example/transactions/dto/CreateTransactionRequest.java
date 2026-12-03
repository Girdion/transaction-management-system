package com.example.transactions.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(additionalProperties = Schema.AdditionalPropertiesValue.FALSE)
public record CreateTransactionRequest(
        @NotBlank @Schema(example = "2025-03-11") String transactionDate,
        @NotBlank @Schema(example = "0042-5678-9012") String accountNumber,
        @NotBlank @Schema(example = "Alex Rivera") String accountHolderName,
        @NotBlank @Schema(example = "125.50") String amount
) {}
