package dio.budgeting.application;

import dio.budgeting.domain.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Caso de uso para criação de transações financeiras.
 * 
 * Responsável por:
 * - Validar os dados de entrada
 * - Converter o tipo de transação (string para enum)
 * - Persistir a transação no banco de dados
 * - Retornar a transação criada como DTO
 * 
 * Este caso de uso é utilizado tanto pelo controller REST
 * quanto pelo Tool Calling da IA.
 * 
 * @author DIO - Digital Innovation One
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreateTransactionUseCase {

    private final TransactionRepository transactionRepository;

    /**
     * Executa o caso de uso de criação de transação.
     * 
     * @param request dados da transação a ser criada
     * @return transação persistida
     * @throws IllegalArgumentException se o tipo for inválido
     */
    @Transactional
    public TransactionResponse execute(CreateTransactionRequest request) {
        log.info("Criando transação: {} - R$ {}", request.getDescription(), request.getAmount());

        TransactionType type = parseTransactionType(request.getType());

        // Para despesas, o valor deve ser negativo
        BigDecimal finalAmount = type == TransactionType.EXPENSE
                ? request.getAmount().negate()
                : request.getAmount();

        Transaction transaction = Transaction.builder()
                .description(request.getDescription())
                .amount(finalAmount)
                .category(request.getCategory().toUpperCase())
                .type(type)
                .transactionDate(request.getTransactionDate())
                .build();

        Transaction saved = transactionRepository.save(transaction);
        log.info("Transação criada com sucesso: ID={}", saved.getId());

        return TransactionResponse.fromEntity(saved);
    }

    /**
     * Versão simplificada para uso pela IA (Tool Calling).
     * Aceita parâmetros diretamente em vez de DTO.
     * 
     * @param description descrição da transação
     * @param amount valor (positivo para receitas, negativo para despesas)
     * @param category categoria
     * @param typeStr tipo como string
     * @param transactionDate data da transação
     * @return mensagem de confirmação
     */
    @Transactional
    public String executeForAI(String description, BigDecimal amount, String category, 
                               String typeStr, String transactionDate) {
        try {
            TransactionType type = parseTransactionType(typeStr);

            // Para despesas, garante que o valor seja negativo
            BigDecimal finalAmount = type == TransactionType.EXPENSE && amount.compareTo(BigDecimal.ZERO) > 0
                    ? amount.negate()
                    : amount;

            Transaction transaction = Transaction.builder()
                    .description(description)
                    .amount(finalAmount)
                    .category(category.toUpperCase())
                    .type(type)
                    .transactionDate(java.time.LocalDate.parse(transactionDate))
                    .build();

            Transaction saved = transactionRepository.save(transaction);

            String typeName = type == TransactionType.EXPENSE ? "despesa" : "receita";
            return String.format("%s de R$ %.2f em '%s' registrada com sucesso! ID: %s",
                    typeName.substring(0, 1).toUpperCase() + typeName.substring(1),
                    finalAmount.abs(),
                    description,
                    saved.getId());

        } catch (Exception e) {
            log.error("Erro ao criar transação via IA: {}", e.getMessage());
            return "Erro ao registrar transação: " + e.getMessage();
        }
    }

    private TransactionType parseTransactionType(String type) {
        try {
            return TransactionType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Tipo de transação inválido: '" + type + "'. Use INCOME ou EXPENSE.");
        }
    }
}
