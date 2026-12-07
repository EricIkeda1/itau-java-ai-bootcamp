package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GetSpendingSummaryUseCaseTest {

    @Test
    void shouldCalculateTotalAndTotalsByCategory() {
        var repository = mock(TransactionRepository.class);
        when(repository.findAll()).thenReturn(List.of(
                new Transaction("Mercado", 2590, Category.GROCERIES),
                new Transaction("Farmácia", 1500, Category.PHARMA),
                new Transaction("Outro mercado", 1000, Category.GROCERIES)));

        var result = new GetSpendingSummaryUseCase(repository).execute();

        assertEquals(3, result.transactionCount());
        assertEquals(50.90, result.totalAmount().doubleValue());
        assertEquals(35.90, result.totalsByCategory().get("GROCERIES").doubleValue());
        assertEquals(15.00, result.totalsByCategory().get("PHARMA").doubleValue());
        verify(repository).findAll();
    }

    @Test
    void shouldReturnZeroSummaryWhenThereAreNoTransactions() {
        var repository = mock(TransactionRepository.class);
        when(repository.findAll()).thenReturn(List.of());

        var result = new GetSpendingSummaryUseCase(repository).execute();

        assertEquals(0, result.transactionCount());
        assertEquals(0.0, result.totalAmount().doubleValue());
        assertTrue(result.totalsByCategory().isEmpty());
    }
}
