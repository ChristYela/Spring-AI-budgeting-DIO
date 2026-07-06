package dio.budgeting.application;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * DTO que representa o resultado da verificação de orçamento.
 * 
 * Contém todas as informações necessárias para a IA
 * gerar uma resposta contextualizada ao usuário.
 * 
 * @author DIO - Digital Innovation One
 */
@Data
@Builder
public class BudgetCheckResult {

    /** Categoria verificada */
    private String category;

    /** Se existe orçamento para esta categoria */
    private boolean hasBudget;

    /** Se a transação pode prosseguir */
    private boolean canProceed;

    /** Se está próximo do limite (acima do threshold) */
    private boolean isNearLimit;

    /** Se ultrapassou o limite */
    private boolean isOverLimit;

    /** Valor já gasto no mês */
    private BigDecimal currentSpent;

    /** Limite mensal da categoria */
    private BigDecimal monthlyLimit;

    /** Quanto restará após a transação */
    private BigDecimal remainingAfterExpense;

    /** Percentual de uso após a transação */
    private BigDecimal usagePercentage;

    /** Mensagem formatada para o usuário */
    private String message;
}
