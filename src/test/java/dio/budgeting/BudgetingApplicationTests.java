package dio.budgeting;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Teste de contexto da aplicacao.
 * 
 * Verifica se o contexto Spring carrega corretamente.
 */
@SpringBootTest
@ActiveProfiles("test")
class BudgetingApplicationTests {

    @Test
    void contextLoads() {
        // Verifica se o contexto Spring inicializa corretamente
    }
}