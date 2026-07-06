package dio.budgeting.application;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) para criação de uma transação.
 * 
 * Contém as informações necessárias para o caso de uso de criação.
 * Inclui validações para garantir dados consistentes.
 * 
 * @author DIO - Digital Innovation One
 */
@Data
@Builder
public class CreateTransactionRequest {

    @NotBlank(message = "A descrição é obrigatória")
    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    private String description;

    @NotNull(message = "O valor é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
    @Digits(integer = 13, fraction = 2, message = "Formato de valor inválido")
    private BigDecimal amount;

    @NotBlank(message = "A categoria é obrigatória")
    @Size(max = 100, message = "A categoria deve ter no máximo 100 caracteres")
    private String category;

    @NotNull(message = "O tipo é obrigatório")
    private String type; // "INCOME" ou "EXPENSE"

    @NotNull(message = "A data da transação é obrigatória")
    private LocalDate transactionDate;
}
