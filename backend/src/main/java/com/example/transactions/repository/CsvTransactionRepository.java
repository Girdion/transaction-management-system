package com.example.transactions.repository;

import com.example.transactions.exception.TransactionStorageException;
import com.example.transactions.model.Transaction;
import com.example.transactions.model.TransactionStatus;
import jakarta.annotation.PostConstruct;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Repository
public class CsvTransactionRepository implements TransactionRepository {
    private static final List<String> HEADER = List.of(
            "Transaction Date", "Account Number", "Account Holder Name", "Amount", "Status");
    private static final CSVFormat READ_FORMAT = CSVFormat.RFC4180.builder().setHeader().get();
    private static final CSVFormat WRITE_FORMAT = CSVFormat.RFC4180.builder()
            .setHeader(HEADER.toArray(String[]::new))
            .get();
    private static final Pattern DATE = Pattern.compile("[0-9]{4}-[0-9]{2}-[0-9]{2}");
    private static final Pattern AMOUNT = Pattern.compile("[0-9]+(\\.[0-9]{1,2})?");

    private final Path csvPath;
    private final Object fileLock = new Object();

    public CsvTransactionRepository(@Value("${app.transactions.csv-path}") String csvPath) {
        this.csvPath = Path.of(csvPath).toAbsolutePath().normalize();
    }

    @PostConstruct
    void initialize() {
        try {
            Files.createDirectories(csvPath.getParent());
            seedIfMissing();
        } catch (IOException e) {
            throw new TransactionStorageException("Could not initialize transaction CSV.", e);
        }
    }

    private void seedIfMissing() throws IOException {
        OutputStream output;
        try {
            output = Files.newOutputStream(csvPath, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (FileAlreadyExistsException e) {
            return;
        }

        try (output; var sample = new ClassPathResource("sample-transactions.csv").getInputStream()) {
            sample.transferTo(output);
        } catch (IOException e) {
            deleteAfterFailure(csvPath, e);
            throw e;
        }
    }

    @Override
    public List<Transaction> findAll() {
        synchronized (fileLock) {
            try (CSVParser parser = openCsv()) {
                validateHeader(parser);
                var transactions = new ArrayList<Transaction>();
                for (CSVRecord row : parser) {
                    transactions.add(parseRow(row));
                }
                return List.copyOf(transactions);
            } catch (IOException | UncheckedIOException | IllegalArgumentException e) {
                throw new TransactionStorageException("Could not read transaction CSV.", e);
            }
        }
    }

    @Override
    public void save(Transaction transaction) {
        synchronized (fileLock) {
            Path temporaryFile = null;
            try {
                temporaryFile = Files.createTempFile(csvPath.getParent(), ".transactions-", ".tmp");
                writeReplacement(temporaryFile, transaction);
                Files.move(temporaryFile, csvPath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException | RuntimeException e) {
                if (temporaryFile != null) {
                    deleteAfterFailure(temporaryFile, e);
                }
                if (e instanceof TransactionStorageException storageException) {
                    throw storageException;
                }
                throw new TransactionStorageException("Could not save transaction CSV.", e);
            }
        }
    }

    private void writeReplacement(Path temporaryFile, Transaction transaction) throws IOException {
        try (var parser = openCsv();
             var writer = Files.newBufferedWriter(temporaryFile, StandardCharsets.UTF_8);
             var printer = new CSVPrinter(writer, WRITE_FORMAT)) {
            validateHeader(parser);
            for (CSVRecord row : parser) {
                parseRow(row);
                printer.printRecord(row);
            }
            printer.printRecord(
                    transaction.transactionDate(),
                    transaction.accountNumber(),
                    transaction.accountHolderName(),
                    transaction.amount().setScale(2, RoundingMode.UNNECESSARY).toPlainString(),
                    transaction.status().label());
        }
    }

    private CSVParser openCsv() throws IOException {
        return CSVParser.parse(csvPath, StandardCharsets.UTF_8, READ_FORMAT);
    }

    private void validateHeader(CSVParser parser) {
        if (!HEADER.equals(parser.getHeaderNames())) {
            throw new TransactionStorageException("Transaction CSV header does not match the expected columns.");
        }
    }

    private void deleteAfterFailure(Path path, Exception failure) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException | SecurityException cleanupFailure) {
            failure.addSuppressed(cleanupFailure);
        }
    }

    private Transaction parseRow(CSVRecord row) {
        if (row.size() != HEADER.size()) {
            throw invalidRow(row, "expected five fields");
        }

        String dateText = row.get(0);
        String accountNumber = row.get(1);
        String accountHolderName = row.get(2);
        String amountText = row.get(3);

        if (!DATE.matcher(dateText).matches() || dateText.startsWith("0000")) {
            throw invalidRow(row, "invalid transaction date");
        }
        LocalDate date;
        try {
            date = LocalDate.parse(dateText);
        } catch (DateTimeParseException e) {
            throw invalidRow(row, "invalid transaction date");
        }

        if (invalidAccountText(accountNumber) || invalidAccountText(accountHolderName)) {
            throw invalidRow(row, "invalid account text");
        }
        if (!AMOUNT.matcher(amountText).matches()) {
            throw invalidRow(row, "invalid amount");
        }
        BigDecimal amount = new BigDecimal(amountText).setScale(2, RoundingMode.UNNECESSARY);
        if (amount.signum() <= 0) {
            throw invalidRow(row, "invalid amount");
        }

        for (TransactionStatus status : TransactionStatus.values()) {
            if (status.label().equals(row.get(4))) {
                return new Transaction(date, accountNumber, accountHolderName, amount, status);
            }
        }
        throw invalidRow(row, "invalid status");
    }

    private boolean invalidAccountText(String value) {
        return value.isBlank() || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0;
    }

    private TransactionStorageException invalidRow(CSVRecord row, String reason) {
        return new TransactionStorageException("Invalid transaction CSV record " + row.getRecordNumber() + ": " + reason);
    }
}
