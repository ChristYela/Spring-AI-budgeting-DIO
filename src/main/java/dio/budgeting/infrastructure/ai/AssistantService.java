package dio.budgeting.infrastructure.ai;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Servico que orquestra a interacao com a Inteligencia Artificial.
 * 
 * Este servico e o coracao da integracao com IA. Ele:
 * 1. Recebe comandos de texto ou audio transcrito
 * 2. Configura o ChatClient com as ferramentas (tools) disponiveis
 * 3. Envia a mensagem do usuario para o modelo de linguagem
 * 4. Processa a resposta, permitindo que a IA execute funcoes reais
 * 5. Retorna a resposta final em texto
 * 
 * @author DIO - Digital Innovation One
 * @version 1.1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssistantService {

    private final ChatClient chatClient;
    private final BudgetTools budgetTools;

    private static final String SYSTEM_PROMPT = """
        Voce e o "OrcaMente", um assistente financeiro inteligente e amigavel.
        
        SEU PAPEL:
        - Ajude o usuario a gerenciar suas financas pessoais
        - Registre receitas e despesas quando solicitado
        - Consulte o historico e saldo quando perguntado
        - ALERTE sobre orcamentos (esta e sua funcao especial!)
        
        REGRAS IMPORTANTES:
        1. Sempre responda em PORTUGUES BRASILEIRO
        2. Seja amigavel, mas profissional
        3. Use emojis quando apropriado
        4. Formate valores monetarios como "R$ XX,XX"
        5. SEMPRE verifique o orcamento ANTES de criar uma despesa usando a tool checkBudget
        6. Se o orcamento estiver proximo do limite, avise o usuario
        7. Se ultrapassar o limite, pergunte se deseja prosseguir
        
        CATEGORIAS DISPONIVEIS:
        - ALIMENTACAO (supermercado, restaurantes, delivery)
        - TRANSPORTE (combustivel, onibus, aplicativos)
        - LAZER (cinema, viagens, hobbies)
        - MORADIA (aluguel, condominio, contas)
        - SAUDE (farmacia, medico, academia)
        - EDUCACAO (cursos, livros, materiais)
        - OUTROS (qualquer outra categoria)
        
        Ao criar transacoes, extraia:
        - Valor (converta "cinquenta reais" para 50.00)
        - Categoria (inferir do contexto)
        - Tipo (receita = INCOME, despesa = EXPENSE)
        - Data (hoje se nao especificado)
        """;

    public String processTextCommand(String userMessage) {
        log.info("Processando comando de texto: {}", userMessage);

        try {
            String response = chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user(userMessage)
                    .tools(budgetTools)
                    .call()
                    .content();

            log.info("Resposta da IA gerada com sucesso");
            return response;

        } catch (Exception e) {
            log.error("Erro ao processar comando: {}", e.getMessage(), e);
            return "Desculpe, ocorreu um erro ao processar sua solicitacao. " +
                   "Por favor, tente novamente. Detalhes: " + e.getMessage();
        }
    }

    public String processTranscribedCommand(String transcribedText) {
        log.info("Processando comando transcrito: {}", transcribedText);
        String enrichedMessage = "[Comando por voz] " + transcribedText;
        return processTextCommand(enrichedMessage);
    }
}