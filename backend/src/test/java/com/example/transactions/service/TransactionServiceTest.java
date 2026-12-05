package com.example.transactions.service;

import com.example.transactions.dto.CreateTransactionRequest;
import com.example.transactions.exception.TransactionStorageException;
import com.example.transactions.exception.TransactionValidationException;
import com.example.transactions.model.Transaction;
import com.example.transactions.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TransactionServiceTest {
    private final TransactionRepository repository = mock(TransactionRepository.class);
    private final TransactionService service = new TransactionService(repository);

    @Test
    void normalizesInputAndReturnsTheStatusItSaved() {
        var response = service.create(new CreateTransactionRequest("2024-02-29", " 0042 ", " Alex Rivera ", "125.5"));
        var saved = ArgumentCaptor.forClass(Transaction.class);
        verify(repository).save(saved.capture());

        assertThat(response.accountNumber()).isEqualTo("0042");
        assertThat(response.accountHolderName()).isEqualTo("Alex Rivera");
        assertThat(response.amount()).isEqualTo("125.50");
        assertThat(response.status()).isIn("Pending", "Settled", "Failed")
                .isEqualTo(saved.getValue().status().label());
    }

    @Test
    void collectsInvalidFieldsBeforeCallingTheRepository() {
        var request = new CreateTransactionRequest("2025-02-29", " ", "Alex\nRivera", "1.001");
        assertThatThrownBy(() -> service.create(request)).isInstanceOfSatisfying(
                TransactionValidationException.class, error -> assertThat(error.fieldErrors())
                        .containsOnlyKeys("transactionDate", "accountNumber", "accountHolderName", "amount"));
        verifyNoInteractions(repository);
    }

    @Test
    void propagatesRepositoryFailure() {
        var failure = new TransactionStorageException("Write failed");
        doThrow(failure).when(repository).save(any());
        var request = new CreateTransactionRequest("2025-03-11", "0042", "Alex Rivera", "125.5");
        assertThatThrownBy(() -> service.create(request)).isSameAs(failure);
    }
}
