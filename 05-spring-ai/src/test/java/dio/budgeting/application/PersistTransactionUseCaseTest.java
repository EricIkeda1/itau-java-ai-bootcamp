package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersistTransactionUseCaseTest {

    @Mock
    private TransactionRepository transactionRepository;

    private PersistTransactionUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new PersistTransactionUseCase(transactionRepository);
    }

    @Test
    void shouldPersistValidTransaction() {
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = useCase.execute(new PersistTransactionInput("  Mercado  ", 2590, Category.GROCERIES));

        assertEquals("Mercado", result.description());
        assertEquals("GROCERIES", result.category());
        assertEquals(25.90, result.value());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void shouldRejectBlankDescription() {
        assertThrows(IllegalArgumentException.class,
                () -> useCase.execute(new PersistTransactionInput("  ", 1000, Category.GROCERIES)));

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void shouldRejectZeroOrNegativeAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> useCase.execute(new PersistTransactionInput("Mercado", 0, Category.GROCERIES)));
        assertThrows(IllegalArgumentException.class,
                () -> useCase.execute(new PersistTransactionInput("Mercado", -1, Category.GROCERIES)));

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void shouldRejectMissingCategory() {
        assertThrows(IllegalArgumentException.class,
                () -> useCase.execute(new PersistTransactionInput("Mercado", 1000, null)));

        verifyNoInteractions(transactionRepository);
    }
}
