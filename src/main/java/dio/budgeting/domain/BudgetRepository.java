package dio.budgeting.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositório de orçamentos por categoria.
 * 
 * Define o contrato para persistência e consulta de orçamentos.
 * 
 * @author DIO - Digital Innovation One
 */
@Repository
public interface BudgetRepository extends JpaRepository<Budget, UUID> {

    /**
     * Busca um orçamento pela categoria.
     * 
     * @param category nome da categoria
     * @return Optional com o orçamento encontrado
     */
    Optional<Budget> findByCategory(String category);

    /**
     * Verifica se existe um orçamento para a categoria.
     * 
     * @param category nome da categoria
     * @return true se existir
     */
    boolean existsByCategory(String category);
}
