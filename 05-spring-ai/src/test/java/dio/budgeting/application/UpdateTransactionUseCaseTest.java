package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionId;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateTransactionUseCaseTest {

    @Mock
    private TransactionRepository transactionRepository;

    private UpdateTransactionUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new UpdateTransactionUseCase(transactionRepository);
    }

    @Test
    void shouldUpdateTransactionAndPreserveCreationDate() {
        var id = UUID.randomUUID();
        var createdAt = Instant.parse("2026-01-01T10:00:00Z");
        var existing = new Transaction(new TransactionId(id), "Mercado", 2500,
                Category.GROCERIES, createdAt, createdAt);

        when(transactionRepository.findById(any())).thenReturn(Optional.of(existing));
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = useCase.execute(id.toString(),
                new PersistTransactionInput("Farmácia", 3990, Category.PHARMA));

        assertEquals(id.toString(), result.id());
        assertEquals("Farmácia", result.description());
        assertEquals("PHARMA", result.category());
        assertEquals(39.90, result.value());
        assertEquals(createdAt, result.createdAt());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void shouldRejectInvalidUuid() {
        assertThrows(IllegalArgumentException.class, () -> useCase.execute("id-invalido",
                new PersistTransactionInput("Mercado", 1000, Category.GROCERIES)));

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void shouldThrowWhenTransactionDoesNotExist() {
        when(transactionRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(TransactionNotFoundException.class, () -> useCase.execute(UUID.randomUUID().toString(),
                new PersistTransactionInput("Mercado", 1000, Category.GROCERIES)));

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void shouldRejectInvalidAmount() {
        assertThrows(IllegalArgumentException.class, () -> useCase.execute(UUID.randomUUID().toString(),
                new PersistTransactionInput("Mercado", 0, Category.GROCERIES)));

        verifyNoInteractions(transactionRepository);
    }
}
