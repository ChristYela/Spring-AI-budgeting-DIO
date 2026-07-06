package dio.budgeting.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade de domínio que representa um orçamento por categoria.
 * 
 * Cada categoria possui um limite mensal de gastos. Quando o gasto
 * se aproxima do limite (threshold de alerta), o sistema notifica
 * o usuário através da resposta da IA.
 * 
 * @author DIO - Digital Innovation One
 * @version 1.0.0
 */
@Entity
@Table(name = "budgets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Categoria do orçamento (ex: ALIMENTACAO, TRANSPORTE) */
    @Column(nullable = false, unique = true, length = 100)
    private String category;

    /** Limite mensal de gastos para esta categoria */
    @Column(name = "monthly_limit", nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyLimit;

    /** Total já gasto no mês atual (atualizado periodicamente) */
    @Column(name = "current_spent", precision = 15, scale = 2)
    private BigDecimal currentSpent;

    /** 
     * Percentual de alerta (0.0 a 1.0).
     * Quando currentSpent / monthlyLimit >= alertThreshold, dispara alerta.
     * Ex: 0.80 = alerta quando atingir 80% do limite.
     */
    @Column(name = "alert_threshold", precision = 5, scale = 2)
    private BigDecimal alertThreshold;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (currentSpent == null) currentSpent = BigDecimal.ZERO;
        if (alertThreshold == null) alertThreshold = new BigDecimal("0.80");
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Verifica se o orçamento está acima do limite de alerta.
     * 
     * @return true se ultrapassou o threshold, false caso contrário
     */
    public boolean isOverAlertThreshold() {
        if (monthlyLimit == null || monthlyLimit.compareTo(BigDecimal.ZERO) == 0) {
            return false;
        }
        BigDecimal ratio = currentSpent.divide(monthlyLimit, 4, java.math.RoundingMode.HALF_UP);
        return ratio.compareTo(alertThreshold) >= 0;
    }

    /**
     * Verifica se o orçamento foi totalmente ultrapassado.
     * 
     * @return true se currentSpent >= monthlyLimit
     */
    public boolean isOverLimit() {
        return currentSpent.compareTo(monthlyLimit) >= 0;
    }

    /**
     * Calcula o percentual de uso do orçamento.
     * 
     * @return percentual de 0.0 a 1.0+
     */
    public BigDecimal getUsagePercentage() {
        if (monthlyLimit == null || monthlyLimit.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return currentSpent.divide(monthlyLimit, 4, java.math.RoundingMode.HALF_UP);
    }

    /**
     * Calcula quanto ainda pode ser gasto nesta categoria.
     * 
     * @return valor restante do orçamento (pode ser negativo)
     */
    public BigDecimal getRemainingBudget() {
        return monthlyLimit.subtract(currentSpent);
    }
}
