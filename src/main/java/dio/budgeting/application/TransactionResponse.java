package dio.budgeting.application;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO de resposta para transações.
 * 
 * Representa os dados de uma transação já persistida,
 * formatados para retorno ao cliente.
 * 
 * @author DIO - Digital Innovation One
 */
@Data
@Builder
public class TransactionResponse {

    private UUID id;
    private String description;
    private BigDecimal amount;
    private String category;
    private TransactionType type;
    private String typeDisplay;
    private LocalDate transactionDate;
    private LocalDateTime createdAt;

    /**
     * Converte uma entidade Transaction para TransactionResponse.
     * 
     * @param transaction entidade de domínio
     * @return DTO de resposta
     */
    public static TransactionResponse fromEntity(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .description(transaction.getDescription())
                .amount(transaction.getAmount())
                .category(transaction.getCategory())
                .type(transaction.getType())
                .typeDisplay(transaction.getType().getDisplayName())
                .transactionDate(transaction.getTransactionDate())
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}
