package dio.budgeting.application;

import dio.budgeting.domain.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Caso de uso para verificação e validação de orçamento.
 * 
 * EVOLUÇÃO DO PROJETO:
 * Esta classe representa a melhoria implementada no desafio.
 * Antes de salvar uma despesa, verifica se o valor está dentro
 * do limite de orçamento da categoria e gera alertas inteligentes.
 * 
 * Funcionalidades:
 * - Verificar se uma categoria possui orçamento definido
 * - Calcular gasto atual do mês na categoria
 * - Verificar se a nova transação ultrapassa o limite
 * - Gerar mensagens de alerta personalizadas
 * 
 * @author DIO - Digital Innovation One
 * @version 1.1.0 - Evolução com validação de orçamento
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CheckBudgetUseCase {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;

    /**
     * Verifica se uma nova despesa pode ser registrada na categoria.
     * 
     * @param category categoria da despesa
     * @param amount valor da nova despesa (positivo)
     * @return resultado da validação com alerta se necessário
     */
    public BudgetCheckResult checkBeforeExpense(String category, BigDecimal amount) {
        String catUpper = category.toUpperCase();

        // Busca o orçamento da categoria
        Budget budget = budgetRepository.findByCategory(catUpper).orElse(null);

        if (budget == null) {
            log.info("Nenhum orçamento definido para categoria: {}", catUpper);
            return BudgetCheckResult.builder()
                    .category(catUpper)
                    .hasBudget(false)
                    .canProceed(true)
                    .message("Nenhum orçamento definido para esta categoria. Transação pode prosseguir.")
                    .build();
        }

        // Calcula o gasto atual do mês na categoria
        YearMonth currentMonth = YearMonth.now();
        LocalDate start = currentMonth.atDay(1);
        LocalDate end = currentMonth.atEndOfMonth();

        BigDecimal currentSpent = transactionRepository
                .sumExpensesByCategoryAndMonth(catUpper, start, end);

        BigDecimal projectedSpent = currentSpent.add(amount);
        BigDecimal limit = budget.getMonthlyLimit();
        BigDecimal remaining = limit.subtract(currentSpent);
        BigDecimal afterExpenseRemaining = limit.subtract(projectedSpent);

        // Calcula percentuais
        BigDecimal usageBefore = limit.compareTo(BigDecimal.ZERO) > 0
                ? currentSpent.divide(limit, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;

        BigDecimal usageAfter = limit.compareTo(BigDecimal.ZERO) > 0
                ? projectedSpent.divide(limit, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;

        log.info("Orçamento {}: gasto atual R$ {}, limite R$ {}, após despesa R$ {}",
                catUpper, currentSpent, limit, projectedSpent);

        // Verifica se ultrapassa o limite
        if (projectedSpent.compareTo(limit) > 0) {
            BigDecimal overAmount = projectedSpent.subtract(limit);
            String message = String.format(
                "⚠️ ALERTA DE ORÇAMENTO!
" +
                "Categoria: %s
" +
                "Limite mensal: R$ %.2f
" +
                "Já gasto: R$ %.2f (%.1f%%)
" +
                "Nova despesa: R$ %.2f
" +
                "Total projetado: R$ %.2f (%.1f%%)
" +
                "⚠️ Você ULTRAPASSARÁ o limite em R$ %.2f!
" +
                "Deseja prosseguir mesmo assim?",
                catUpper, limit, currentSpent, usageBefore, amount, 
                projectedSpent, usageAfter, overAmount
            );

            return BudgetCheckResult.builder()
                    .category(catUpper)
                    .hasBudget(true)
                    .canProceed(true) // Permite, mas com alerta
                    .isOverLimit(true)
                    .currentSpent(currentSpent)
                    .monthlyLimit(limit)
                    .remainingAfterExpense(afterExpenseRemaining)
                    .usagePercentage(usageAfter)
                    .message(message)
                    .build();
        }

        // Verifica se está próximo do limite (acima do threshold)
        BigDecimal thresholdAmount = limit.multiply(budget.getAlertThreshold());
        boolean nearLimit = projectedSpent.compareTo(thresholdAmount) >= 0;

        if (nearLimit) {
            String message = String.format(
                "⚠️ ATENÇÃO! Você está próximo do limite de orçamento.
" +
                "Categoria: %s
" +
                "Limite mensal: R$ %.2f
" +
                "Já gasto: R$ %.2f (%.1f%%)
" +
                "Nova despesa: R$ %.2f
" +
                "Total após despesa: R$ %.2f (%.1f%%)
" +
                "Restante: R$ %.2f",
                catUpper, limit, currentSpent, usageBefore, amount,
                projectedSpent, usageAfter, afterExpenseRemaining
            );

            return BudgetCheckResult.builder()
                    .category(catUpper)
                    .hasBudget(true)
                    .canProceed(true)
                    .isNearLimit(true)
                    .currentSpent(currentSpent)
                    .monthlyLimit(limit)
                    .remainingAfterExpense(afterExpenseRemaining)
                    .usagePercentage(usageAfter)
                    .message(message)
                    .build();
        }

        // Tudo ok
        String message = String.format(
            "✅ Orçamento OK!
" +
            "Categoria: %s
" +
            "Limite: R$ %.2f | Gasto atual: R$ %.2f (%.1f%%)
" +
            "Após esta despesa: R$ %.2f (%.1f%%)
" +
            "Ainda resta: R$ %.2f",
            catUpper, limit, currentSpent, usageBefore,
            projectedSpent, usageAfter, afterExpenseRemaining
        );

        return BudgetCheckResult.builder()
                .category(catUpper)
                .hasBudget(true)
                .canProceed(true)
                .isNearLimit(false)
                .isOverLimit(false)
                .currentSpent(currentSpent)
                .monthlyLimit(limit)
                .remainingAfterExpense(afterExpenseRemaining)
                .usagePercentage(usageAfter)
                .message(message)
                .build();
    }

    /**
     * Retorna o status do orçamento de uma categoria (para consultas).
     * 
     * @param category categoria desejada
     * @return mensagem com status do orçamento
     */
    public String getBudgetStatus(String category) {
        String catUpper = category.toUpperCase();
        Budget budget = budgetRepository.findByCategory(catUpper).orElse(null);

        if (budget == null) {
            return String.format("Nenhum orçamento definido para a categoria '%s'.", catUpper);
        }

        YearMonth currentMonth = YearMonth.now();
        LocalDate start = currentMonth.atDay(1);
        LocalDate end = currentMonth.atEndOfMonth();

        BigDecimal currentSpent = transactionRepository
                .sumExpensesByCategoryAndMonth(catUpper, start, end);

        BigDecimal limit = budget.getMonthlyLimit();
        BigDecimal remaining = limit.subtract(currentSpent);
        BigDecimal usage = limit.compareTo(BigDecimal.ZERO) > 0
                ? currentSpent.divide(limit, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;

        String status = budget.isOverLimit() ? "🔴 ULTRAPASSADO" 
                : budget.isOverAlertThreshold() ? "🟡 PRÓXIMO DO LIMITE" 
                : "🟢 DENTRO DO ORÇAMENTO";

        return String.format(
            "Orçamento de %s:
" +
            "Status: %s
" +
            "Limite mensal: R$ %.2f
" +
            "Gasto atual: R$ %.2f (%.1f%%)
" +
            "Restante: R$ %.2f",
            catUpper, status, limit, currentSpent, usage, remaining
        );
    }
}
