package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionId;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UpdateTransactionUseCase {
    private final TransactionRepository transactionRepository;

    public UpdateTransactionUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public TransactionOutput execute(String id, PersistTransactionInput input) {
        if (id == null || input == null) {
            throw new IllegalArgumentException("O ID e os dados da transação são obrigatórios.");
        }
        if (input.description() == null || input.description().isBlank()) {
            throw new IllegalArgumentException("A descrição da transação não pode estar vazia.");
        }
        if (input.description().trim().length() > 120) {
            throw new IllegalArgumentException("A descrição deve ter no máximo 120 caracteres.");
        }
        if (input.amount() <= 0) {
            throw new IllegalArgumentException("O valor da transação deve ser maior que zero.");
        }
        if (input.category() == null) {
            throw new IllegalArgumentException("A categoria da transação é obrigatória.");
        }

        final UUID uuid;
        try {
            uuid = UUID.fromString(id);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("O ID da transação deve ser um UUID válido.");
        }

        var existing = transactionRepository.findById(new TransactionId(uuid))
                .orElseThrow(() -> new TransactionNotFoundException(id));

        var updated = new Transaction(existing.getId(), input.description().trim(), input.amount(),
                input.category(), existing.getCreatedAt(), existing.getUpdatedAt());

        return TransactionOutput.from(transactionRepository.save(updated));
    }
}
