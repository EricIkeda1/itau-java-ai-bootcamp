package dio.budgeting.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class Transaction {
    private TransactionId id;
    private String description;
    private long amount;
    private Category category;
    private Instant createdAt;
    private Instant updatedAt;

    public Transaction(String description, long amount, Category category) {
        this(new TransactionId(), description, amount, category, null, null);
    }
}
