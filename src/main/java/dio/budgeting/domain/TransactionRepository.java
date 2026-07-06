package dio.budgeting.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Repositório de transações financeiras.
 * 
 * Define o contrato para persistência e consulta de transações.
 * Segue o padrão Repository do DDD, abstraindo a tecnologia de persistência.
 * 
 * @author DIO - Digital Innovation One
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    /**
     * Busca todas as transações de uma categoria específica.
     * 
     * @param category nome da categoria
     * @return lista de transações da categoria
     */
    List<Transaction> findByCategoryOrderByTransactionDateDesc(String category);

    /**
     * Busca todas as transações de um tipo específico.
     * 
     * @param type tipo da transação (INCOME ou EXPENSE)
     * @return lista de transações do tipo
     */
    List<Transaction> findByTypeOrderByTransactionDateDesc(TransactionType type);

    /**
     * Busca transações dentro de um período.
     * 
     * @param startDate data inicial
     * @param endDate data final
     * @return lista de transações no período
     */
    List<Transaction> findByTransactionDateBetweenOrderByTransactionDateDesc(
            LocalDate startDate, LocalDate endDate);

    /**
     * Calcula o total gasto em uma categoria no mês atual.
     * 
     * @param category nome da categoria
     * @param startDate primeiro dia do mês
     * @param endDate último dia do mês
     * @return total gasto na categoria
     */
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.category = :category AND t.type = 'EXPENSE' " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate")
    BigDecimal sumExpensesByCategoryAndMonth(
            @Param("category") String category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Calcula o saldo total (receitas - despesas).
     * 
     * @return saldo total
     */
    @Query("SELECT COALESCE(SUM(CASE WHEN t.type = 'INCOME' THEN t.amount ELSE -t.amount END), 0) " +
           "FROM Transaction t")
    BigDecimal calculateTotalBalance();
}
