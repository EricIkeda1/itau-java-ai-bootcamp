package dio.budgeting.application.output;

import dio.budgeting.domain.Transaction;

import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;

public record SpendingSummaryOutput(long transactionCount,
                                    BigDecimal totalAmount,
                                    Map<String, BigDecimal> totalsByCategory) {
    public static SpendingSummaryOutput from(java.util.List<Transaction> transactions) {
        var total = transactions.stream()
                .map(transaction -> BigDecimal.valueOf(transaction.getAmount(), 2))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var byCategory = transactions.stream()
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().name(),
                        Collectors.mapping(
                                transaction -> BigDecimal.valueOf(transaction.getAmount(), 2),
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));

        return new SpendingSummaryOutput(transactions.size(), total, byCategory);
    }
}
