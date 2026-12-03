package com.example.transactions.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.example.transactions.dto.CreateTransactionRequest;
import com.example.transactions.dto.TransactionResponse;
import com.example.transactions.exception.TransactionValidationException;
import com.example.transactions.model.Transaction;
import com.example.transactions.model.TransactionStatus;
import com.example.transactions.repository.TransactionRepository;

@Service
public class TransactionService {
    private static final Pattern DATE = Pattern.compile("[0-9]{4}-[0-9]{2}-[0-9]{2}");
    private static final Pattern AMOUNT = Pattern.compile("[0-9]+(\\.[0-9]{1,2})?");

    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    public List<TransactionResponse> findAll() {
        return repository.findAll().stream().map(TransactionService::toResponse).toList();
    }

    public TransactionResponse create(CreateTransactionRequest request) {
        Map<String, String> fieldErrors = new HashMap<>();
        LocalDate date = parseDate(request.transactionDate(), fieldErrors);
        String accountNumber = normalizeText("accountNumber", request.accountNumber(), fieldErrors);
        String accountHolderName = normalizeText("accountHolderName", request.accountHolderName(), fieldErrors);
        BigDecimal amount = parseAmount(request.amount(), fieldErrors);
        if (!fieldErrors.isEmpty()) {
            throw new TransactionValidationException(fieldErrors);
        }

        TransactionStatus[] statuses = TransactionStatus.values();
        TransactionStatus status = statuses[ThreadLocalRandom.current().nextInt(statuses.length)];
        var transaction = new Transaction(date, accountNumber, accountHolderName, amount, status);
        repository.save(transaction);
        return toResponse(transaction);
    }

    private static LocalDate parseDate(String value, Map<String, String> errors) {
        if (value != null && DATE.matcher(value).matches() && !value.startsWith("0000")) {
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException ignored) {
                // The input matches the shape but is not a valid calendar date.
            }
        }
        errors.put("transactionDate", "Enter a valid date in YYYY-MM-DD format.");
        return null;
    }

    private static BigDecimal parseAmount(String value, Map<String, String> errors) {
        if (value != null && AMOUNT.matcher(value).matches()) {
            BigDecimal amount = new BigDecimal(value);
            if (amount.signum() > 0) {
                return amount.setScale(2, RoundingMode.UNNECESSARY);
            }
        }
        errors.put("amount", "Enter a positive amount with up to two decimal places.");
        return null;
    }

    private static String normalizeText(String field, String value, Map<String, String> errors) {
        if (value == null || value.isBlank()) {
            errors.put(field, "This field is required.");
            return null;
        }
        String stripped = value.strip();
        if (stripped.indexOf('\r') >= 0 || stripped.indexOf('\n') >= 0) {
            errors.put(field, "Enter text on a single line.");
        }
        return stripped;
    }

    private static TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.transactionDate().toString(),
                transaction.accountNumber(),
                transaction.accountHolderName(),
                transaction.amount().toPlainString(),
                transaction.status().label());
    }
}
