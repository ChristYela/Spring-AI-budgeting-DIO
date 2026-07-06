package dio.budgeting.infrastructure.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracao do ChatClient do Spring AI.
 * 
 * @author DIO - Digital Innovation One
 */
@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("Voce e um assistente financeiro inteligente.")
                .build();
    }
}