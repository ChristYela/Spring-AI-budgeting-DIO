package dio.budgeting.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade de domínio que representa uma transação financeira.
 * 
 * Uma transação pode ser uma RECEITA (INCOME) ou uma DESPESA (EXPENSE).
 * Cada transação possui uma descrição, valor, categoria e data.
 * 
 * @author DIO - Digital Innovation One
 * @version 1.0.0
 */
@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Descrição da transação (ex: "Supermercado Extra") */
    @Column(nullable = false, length = 255)
    private String description;

    /** Valor da transação (positivo para receitas, negativo para despesas) */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    /** Categoria da transação (ex: ALIMENTACAO, TRANSPORTE) */
    @Column(nullable = false, length = 100)
    private String category;

    /** Tipo da transação: INCOME (receita) ou EXPENSE (despesa) */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType type;

    /** Data em que a transação ocorreu */
    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    /** Data de criação do registro */
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /** Data da última atualização do registro */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Verifica se a transação é uma despesa.
     * 
     * @return true se for despesa, false caso contrário
     */
    public boolean isExpense() {
        return type == TransactionType.EXPENSE;
    }

    /**
     * Verifica se a transação é uma receita.
     * 
     * @return true se for receita, false caso contrário
     */
    public boolean isIncome() {
        return type == TransactionType.INCOME;
    }

    /**
     * Retorna o valor absoluto da transação.
     * Útil para cálculos de orçamento onde o sinal não importa.
     * 
     * @return valor absoluto
     */
    public BigDecimal getAbsoluteAmount() {
        return amount.abs();
    }
}
