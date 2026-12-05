package com.example.transactions.repository;

import com.example.transactions.exception.TransactionStorageException;
import com.example.transactions.model.Transaction;
import com.example.transactions.model.TransactionStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mockStatic;

class CsvTransactionRepositoryTest {
    private static final String HEADER = "Transaction Date,Account Number,Account Holder Name,Amount,Status\n";

    @TempDir Path directory;

    @Test
    void seedsSamplesOnceAndPreservesAnExistingHeaderOnlyFile() throws Exception {
        Path csv = directory.resolve("nested/transactions.csv");
        var repository = new CsvTransactionRepository(csv.toString());
        repository.initialize();
        assertThat(repository.findAll()).hasSize(12);
        assertThat(repository.findAll().getFirst().amount()).isEqualTo(new BigDecimal("150.00"));

        Files.writeString(csv, HEADER);
        repository.initialize();
        assertThat(Files.readString(csv)).isEqualTo(HEADER);
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void savesAndReloadsQuotedNamesAndExactDecimals() throws Exception {
        Path csv = directory.resolve("transactions.csv");
        Files.writeString(csv, HEADER + "2025-03-01,0042,Existing,125.5,Pending\n");
        var repository = new CsvTransactionRepository(csv.toString());
        Transaction added = transaction("0099");
        repository.save(added);

        assertThat(Files.readString(csv)).contains("0042,Existing,125.5,Pending");
        assertThat(new CsvTransactionRepository(csv.toString()).findAll())
                .hasSize(2).last().isEqualTo(added);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "Status,Amount\n", "2025-02-30,0042,Alex,1.00,Pending\n",
            "2025-03-01,0042,\"unclosed,1.00,Pending\n", "2025-03-01,0042,Alex,1.001,Pending\n"})
    void rejectsMalformedStorageWithoutChangingIt(String badData) throws Exception {
        Path csv = directory.resolve("transactions.csv");
        String contents = badData.startsWith("2025-") ? HEADER + badData : badData;
        Files.writeString(csv, contents);
        var repository = new CsvTransactionRepository(csv.toString());

        assertThatThrownBy(repository::findAll).isInstanceOf(TransactionStorageException.class);
        assertThatThrownBy(() -> repository.save(transaction("0099"))).isInstanceOf(TransactionStorageException.class);
        assertThat(Files.readString(csv)).isEqualTo(contents);
        try (var files = Files.list(directory)) {
            assertThat(files.toList()).containsExactly(csv);
        }
    }

    @Test
    void preservesOriginalAndCleansUpWhenAtomicMoveFails() throws Exception {
        Path csv = directory.resolve("transactions.csv");
        Files.writeString(csv, HEADER);
        var repository = new CsvTransactionRepository(csv.toString());

        try (var ignored = mockStatic(Files.class, invocation -> {
            if (invocation.getMethod().getName().equals("move")) {
                throw new AtomicMoveNotSupportedException("temporary CSV", "transactions.csv", "test failure");
            }
            return invocation.callRealMethod();
        })) {
            assertThatThrownBy(() -> repository.save(transaction("0099")))
                    .isInstanceOf(TransactionStorageException.class)
                    .hasCauseInstanceOf(AtomicMoveNotSupportedException.class);
        }

        assertThat(Files.readString(csv)).isEqualTo(HEADER);
        try (var files = Files.list(directory)) {
            assertThat(files.toList()).containsExactly(csv);
        }
    }

    @Test
    void reportsMissingAndUnreadableRuntimePaths() throws Exception {
        Path csv = directory.resolve("transactions.csv");
        var repository = new CsvTransactionRepository(csv.toString());
        assertThatThrownBy(repository::findAll).isInstanceOf(TransactionStorageException.class);
        Files.createDirectory(csv);
        assertThatThrownBy(repository::findAll).isInstanceOf(TransactionStorageException.class);
    }

    @Test
    void keepsEveryConcurrentSaveAndLetsReadsSeeCompleteRows() throws Exception {
        Path csv = directory.resolve("transactions.csv");
        Files.writeString(csv, HEADER);
        var repository = new CsvTransactionRepository(csv.toString());
        var accounts = IntStream.range(0, 16).mapToObj(i -> "00" + i).toList();

        try (var executor = Executors.newFixedThreadPool(4)) {
            var tasks = new ArrayList<Future<?>>();
            for (String account : accounts) {
                tasks.add(executor.submit(() -> repository.save(transaction(account))));
                tasks.add(executor.submit(() -> assertThat(repository.findAll()).hasSizeLessThanOrEqualTo(16)));
            }
            for (Future<?> task : tasks) {
                task.get(10, TimeUnit.SECONDS);
            }
        }

        assertThat(repository.findAll()).extracting(Transaction::accountNumber)
                .containsExactlyInAnyOrderElementsOf(accounts);
    }

    private static Transaction transaction(String account) {
        return new Transaction(LocalDate.of(2025, 3, 11), account, "Rivera, Alex \"AJ\"",
                new BigDecimal("9007199254740993.01"), TransactionStatus.SETTLED);
    }
}
