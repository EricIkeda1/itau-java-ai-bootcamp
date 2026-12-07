package dio.budgeting.application;

import dio.budgeting.application.output.SpendingSummaryOutput;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

@Service
public class GetSpendingSummaryUseCase {
    private final TransactionRepository transactionRepository;

    public GetSpendingSummaryUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "get-spending-summary", description = "Calcula o total de gastos registrados e os totais separados por categoria. Use esta ferramenta quando o usuário pedir um resumo ou total de despesas.")
    public SpendingSummaryOutput execute() {
        return SpendingSummaryOutput.from(transactionRepository.findAll());
    }
}
