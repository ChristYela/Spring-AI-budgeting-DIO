package dio.budgeting.infrastructure.ai;

import dio.budgeting.application.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Ferramentas expostas a Inteligencia Artificial via Tool Calling.
 * 
 * Cada metodo anotado com @Tool representa uma capacidade da aplicacao
 * que a IA pode invocar para executar acoes reais no sistema.
 * 
 * @author DIO - Digital Innovation One
 * @version 1.1.0 - Com validacao de orcamento
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BudgetTools {

    private final CreateTransactionUseCase createTransactionUseCase;
    private final ListTransactionsUseCase listTransactionsUseCase;
    private final CheckBudgetUseCase checkBudgetUseCase;

    @Tool(name = "createTransaction", 
          description = "Cria uma nova transacao financeira (receita ou despesa). " +
                       "Use quando o usuario quiser registrar um gasto ou receita. " +
                       "Para despesas, o valor deve ser positivo e o tipo EXPENSE.")
    public String createTransaction(
            @ToolParam(description = "Descricao da transacao") String description,
            @ToolParam(description = "Valor em reais (positivo)") BigDecimal amount,
            @ToolParam(description = "Categoria: ALIMENTACAO, TRANSPORTE, LAZER, MORADIA, SAUDE, EDUCACAO, OUTROS") String category,
            @ToolParam(description = "Tipo: INCOME (receita) ou EXPENSE (despesa)") String type,
            @ToolParam(description = "Data no formato YYYY-MM-DD") String transactionDate) {

        log.info("IA chamou createTransaction: {} - R$ {} - {}", description, amount, category);

        if ("EXPENSE".equalsIgnoreCase(type)) {
            var check = checkBudgetUseCase.checkBeforeExpense(category, amount);
            log.info("Verificacao de orcamento: {} - pode prosseguir: {}", 
                    check.getCategory(), check.isCanProceed());

            if (check.isOverLimit()) {
                return check.getMessage() + 
                       "

Para prosseguir, o usuario deve confirmar.";
            }

            if (check.isNearLimit()) {
                String result = createTransactionUseCase.executeForAI(
                        description, amount, category, type, transactionDate);
                return check.getMessage() + "

" + result;
            }
        }

        return createTransactionUseCase.executeForAI(
                description, amount, category, type, transactionDate);
    }

    @Tool(name = "listTransactions",
          description = "Lista todas as transacoes financeiras registradas. " +
                       "Use quando o usuario quiser ver o historico de gastos ou receitas.")
    public String listTransactions() {
        log.info("IA chamou listTransactions");
        return listTransactionsUseCase.getRecentTransactionsForAI();
    }

    @Tool(name = "getBalance",
          description = "Consulta o saldo total (receitas - despesas). " +
                       "Use quando o usuario perguntar quanto tem, saldo, etc.")
    public String getBalance() {
        log.info("IA chamou getBalance");
        return listTransactionsUseCase.getBalance();
    }

    @Tool(name = "getFinancialSummary",
          description = "Obtem um resumo financeiro completo com receitas, despesas e saldo. " +
                       "Use quando o usuario pedir um resumo ou overview financeiro.")
    public String getFinancialSummary() {
        log.info("IA chamou getFinancialSummary");
        return listTransactionsUseCase.getSummaryForAI();
    }

    @Tool(name = "checkBudget",
          description = "Verifica se uma despesa esta dentro do orcamento da categoria. " +
                       "Use ANTES de criar uma transacao de despesa para alertar o usuario. " +
                       "Retorna informacoes sobre limite, gasto atual e se ultrapassa.")
    public String checkBudget(
            @ToolParam(description = "Categoria da despesa") String category,
            @ToolParam(description = "Valor da despesa em reais") BigDecimal amount) {

        log.info("IA chamou checkBudget: {} - R$ {}", category, amount);
        var result = checkBudgetUseCase.checkBeforeExpense(category, amount);
        return result.getMessage();
    }

    @Tool(name = "getBudgetStatus",
          description = "Consulta o status do orcamento de uma categoria especifica. " +
                       "Use quando o usuario perguntar sobre orcamento de uma categoria.")
    public String getBudgetStatus(
            @ToolParam(description = "Categoria para consultar") String category) {

        log.info("IA chamou getBudgetStatus: {}", category);
        return checkBudgetUseCase.getBudgetStatus(category);
    }
}
