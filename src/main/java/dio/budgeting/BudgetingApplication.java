package dio.budgeting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Aplicacao Spring Boot - API Inteligente de Orcamento.
 * 
 * Ponto de entrada da aplicacao que integra:
 * - Spring Boot (web, data)
 * - Spring AI (ChatClient, Tool Calling, STT, TTS)
 * - PostgreSQL (persistencia)
 * - Flyway (migracoes)
 * 
 * @author DIO - Digital Innovation One
 */
@SpringBootApplication
public class BudgetingApplication {

    public static void main(String[] args) {
        SpringApplication.run(BudgetingApplication.class, args);
    }
}