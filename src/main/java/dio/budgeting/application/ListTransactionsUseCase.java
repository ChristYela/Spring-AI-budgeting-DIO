package dio.budgeting.application;

import dio.budgeting.domain.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Caso de uso para listagem e consulta de transações.
 * 
 * Responsável por:
 * - Listar todas as transações
 * - Filtrar por categoria, tipo e período
 * - Calcular saldo e totais
 * - Fornecer dados para a IA responder consultas
 * 
 * @author DIO - Digital Innovation One
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ListTransactionsUseCase {

    private final TransactionRepository transactionRepository;

    /**
     * Lista todas as transações ordenadas por data (mais recentes primeiro).
     * 
     * @return lista de transações como DTOs
     */
    public List<TransactionResponse> listAll() {
        log.info("Listando todas as transações");
        return transactionRepository.findAll().stream()
                .sorted((a, b) -> b.getTransactionDate().compareTo(a.getTransactionDate()))
                .map(TransactionResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Lista transações por categoria.
     * 
     * @param category categoria desejada
     * @return lista de transações da categoria
     */
    public List<TransactionResponse> listByCategory(String category) {
        log.info("Listando transações da categoria: {}", category);
        return transactionRepository.findByCategoryOrderByTransactionDateDesc(category.toUpperCase())
                .stream()
                .map(TransactionResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Lista transações do mês atual.
     * 
     * @return lista de transações do mês
     */
    public List<TransactionResponse> listCurrentMonth() {
        YearMonth currentMonth = YearMonth.now();
        LocalDate start = currentMonth.atDay(1);
        LocalDate end = currentMonth.atEndOfMonth();

        log.info("Listando transações de {} a {}", start, end);
        return transactionRepository.findByTransactionDateBetweenOrderByTransactionDateDesc(start, end)
                .stream()
                .map(TransactionResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Calcula o saldo total (receitas - despesas).
     * 
     * @return saldo como string formatada
     */
    public String getBalance() {
        BigDecimal balance = transactionRepository.calculateTotalBalance();
        return String.format("Saldo total: R$ %.2f", balance);
    }

    /**
     * Calcula o total de despesas do mês atual.
     * 
     * @return total de despesas
     */
    public String getCurrentMonthExpenses() {
        YearMonth currentMonth = YearMonth.now();
        LocalDate start = currentMonth.atDay(1);
        LocalDate end = currentMonth.atEndOfMonth();

        List<Transaction> expenses = transactionRepository
                .findByTransactionDateBetweenOrderByTransactionDateDesc(start, end)
                .stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .toList();

        BigDecimal total = expenses.stream()
                .map(Transaction::getAbsoluteAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return String.format("Total de despesas deste mês: R$ %.2f (%d transações)", 
                total, expenses.size());
    }

    /**
     * Versão para a IA - retorna resumo formatado.
     * 
     * @return resumo das transações
     */
    public String getSummaryForAI() {
        List<Transaction> all = transactionRepository.findAll();

        BigDecimal totalIncome = all.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpense = all.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAbsoluteAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal balance = totalIncome.subtract(totalExpense);

        return String.format(
            "Resumo financeiro:
" +
            "- Total de transações: %d
" +
            "- Receitas totais: R$ %.2f
" +
            "- Despesas totais: R$ %.2f
" +
            "- Saldo: R$ %.2f",
            all.size(), totalIncome, totalExpense, balance
        );
    }

    /**
     * Lista transações recentes para a IA.
     * 
     * @return lista formatada
     */
    public String getRecentTransactionsForAI() {
        List<Transaction> recent = transactionRepository.findAll().stream()
                .sorted((a, b) -> b.getTransactionDate().compareTo(a.getTransactionDate()))
                .limit(10)
                .toList();

        if (recent.isEmpty()) {
            return "Nenhuma transação registrada ainda.";
        }

        StringBuilder sb = new StringBuilder("Últimas transações:
");
        for (Transaction t : recent) {
            String sign = t.getType() == TransactionType.INCOME ? "+" : "-";
            sb.append(String.format("- %s: %s R$ %.2f (%s)
",
                    t.getTransactionDate(),
                    sign,
                    t.getAbsoluteAmount(),
                    t.getDescription()));
        }
        return sb.toString();
    }
}
