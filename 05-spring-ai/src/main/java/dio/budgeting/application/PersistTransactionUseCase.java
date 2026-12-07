package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.application.output.TransactionOutput;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

@Service
public class PersistTransactionUseCase {
    private final TransactionRepository transactionRepository;

    public PersistTransactionUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "persist-transaction", description = "Registra um gasto financeiro. O valor deve ser informado em centavos e a categoria deve ser GROCERIES, PHARMA ou AUTO.")
    public TransactionOutput execute(PersistTransactionInput input) {
        validate(input);

        var transaction = transactionRepository.save(
                new Transaction(input.description().trim(), input.amount(), input.category()));

        return TransactionOutput.from(transaction);
    }

    private void validate(PersistTransactionInput input) {
        if (input == null) {
            throw new IllegalArgumentException("Os dados da transação são obrigatórios.");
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
    }
}
