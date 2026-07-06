package dio.budgeting.domain;

/**
 * Enumeração dos tipos possíveis de transação financeira.
 * 
 * INCOME  - Representa uma entrada de dinheiro (salário, investimento, etc.)
 * EXPENSE - Representa uma saída de dinheiro (compras, contas, etc.)
 */
public enum TransactionType {
    INCOME("Receita"),
    EXPENSE("Despesa");

    private final String displayName;

    TransactionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
