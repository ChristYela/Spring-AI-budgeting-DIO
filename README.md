# API Inteligente de Orcamento com Spring AI

Projeto desenvolvido para o desafio da DIO (Digital Innovation One)
que integra Spring Boot com Inteligencia Artificial Generativa
para criar uma API de controle financeiro por comandos de voz.

## O que o projeto faz

A API "OrcaMente" permite gerenciar financas pessoais atraves de
comandos de voz ou texto, utilizando IA para interpretar intencoes
e executar acoes reais no sistema.

### Funcionalidades principais:

| Funcionalidade | Descricao |
|----------------|-----------|
| STT (Speech-to-Text) | Converte audio do usuario em texto |
| Processamento com IA | Interpreta comandos usando GPT-4o mini |
| Tool Calling | Executa funcoes reais (criar transacao, consultar saldo) |
| TTS (Text-to-Speech) | Converte respostas em audio |
| Validacao de Orcamento | Alerta quando gastos se aproximam do limite |

## Arquitetura

```
Camada de Apresentacao (TransactionController - REST)
         |
Camada de Infraestrutura
  |-- AI (AssistantService, AudioService, BudgetTools)
  |-- Config (ChatClientConfig)
  |-- Web (Controllers, ExceptionHandler)
  |-- Persistence (JPA Repositories)
         |
Camada de Aplicacao (Use Cases)
  |-- CreateTransactionUseCase
  |-- ListTransactionsUseCase
  |-- CheckBudgetUseCase (EVOLUCAO)
         |
Camada de Dominio (Entidades, Repositories)
  |-- Transaction, Budget
  |-- TransactionRepository, BudgetRepository
```

## Tecnologias Utilizadas

| Tecnologia | Versao | Proposito |
|------------|--------|-----------|
| Java | 21 | Linguagem principal |
| Spring Boot | 3.4.0 | Framework web |
| Spring AI | 1.0.0-SNAPSHOT | Integracao com IA |
| Spring Data JPA | 3.4.0 | Persistencia |
| PostgreSQL | 16 | Banco de dados |
| Flyway | 10.x | Migracoes de banco |
| OpenAI API | - | GPT-4o, Whisper, TTS |
| Docker | - | Containerizacao |
| Lombok | 1.18.x | Reducao de boilerplate |

## Como Executar

### Pre-requisitos

- Java 21 instalado
- Docker e Docker Compose
- Chave de API da OpenAI

### Passo a passo

1. **Clone o repositorio:**
```bash
git clone https://github.com/seu-usuario/spring-ai-budgeting.git
cd spring-ai-budgeting
```

2. **Configure a chave da OpenAI:**
```bash
# Linux/Mac
export OPENAI_API_KEY="sua_chave_aqui"

# Windows (PowerShell)
$env:OPENAI_API_KEY="sua_chave_aqui"
```

3. **Inicie o banco de dados:**
```bash
docker-compose up -d postgres
```

4. **Execute a aplicacao:**
```bash
./gradlew bootRun
```

Ou com Docker Compose completo:
```bash
docker-compose up --build
```

A API estara disponivel em: `http://localhost:8080`

## Como Testar

### 1. Comando de texto (Chat)

```bash
curl -X POST http://localhost:8080/api/assistant/chat   -H "Content-Type: text/plain"   -d "Gastei 50 reais no mercado hoje"
```

Resposta esperada:
```
Despesa de R$ 50,00 em 'mercado' registrada com sucesso!
ID: 550e8400-e29b-41d4-a716-446655440000
```

### 2. Comando de voz (Audio -> Texto)

```bash
curl -X POST http://localhost:8080/api/assistant/audio/text   -F "audio=@comando.mp3"
```

### 3. Comando de voz com resposta em audio (Completo)

```bash
curl -X POST http://localhost:8080/api/assistant/audio/voice   -F "audio=@comando.mp3"   --output resposta.mp3
```

### 4. Endpoints REST tradicionais

```bash
# Listar transacoes
GET /api/transactions

# Criar transacao
POST /api/transactions
{
  "description": "Salario",
  "amount": 5000.00,
  "category": "OUTROS",
  "type": "INCOME",
  "transactionDate": "2024-06-17"
}

# Consultar saldo
GET /api/transactions/balance

# Consultar orcamento
GET /api/budgets/ALIMENTACAO
```

## Melhoria Implementada: Validacao Inteligente de Orcamento

A principal evolucao deste projeto e a **validacao de orcamento antes de criar despesas**.

### Como funciona:

1. Quando o usuario tenta registrar uma despesa, a IA automaticamente
   chama a ferramenta `checkBudget` antes de criar a transacao.

2. O sistema verifica:
   - Se existe orcamento para a categoria
   - Quanto ja foi gasto no mes
   - Se a nova despesa ultrapassa o limite

3. A IA responde de forma contextual:
   - **Dentro do orcamento**: "Orcamento OK! Ainda resta R$ 450,00"
   - **Proximo do limite**: "ATENCAO! Voce esta com 85% do orcamento"
   - **Ultrapassou**: "ALERTA! Limite ultrapassado em R$ 120,00"

### Exemplo de interacao:

```
Usuario: "Gastei 200 reais em transporte hoje"

IA: ATENCAO! Voce esta proximo do limite de orcamento.
    Categoria: TRANSPORTE
    Limite mensal: R$ 800,00
    Ja gasto: R$ 650,00 (81,2%)
    Nova despesa: R$ 200,00
    Total apos despesa: R$ 850,00 (106,2%)
    Voce ULTRAPASSARA o limite em R$ 50,00!
    Deseja prosseguir mesmo assim?
```

## O que aprendi

Durante este desafio, aprendi:

1. **Spring AI**: Como integrar modelos de linguagem em aplicacoes Java
   de forma nativa, sem depender de SDKs externos.

2. **Tool Calling**: Como expor funcoes Java como ferramentas para a IA,
   permitindo que o modelo execute acoes reais no sistema.

3. **Arquitetura Limpa**: A importancia de manter regras de negocio na
   camada de aplicacao, independente da tecnologia de IA.

4. **STT e TTS**: Como processar audio em tempo real, criando interfaces
   de voz naturais para aplicacoes.

5. **Prompt Engineering**: Como instruir o modelo para responder de forma
   consistente e util, definindo personalidade e regras claras.

## Licenca

Projeto educacional desenvolvido para a DIO.


## Sustentacao e Operacao

Para manter a API funcionando em producao, consulte:

- **SUSTENTACAO.md** - Guia completo de monitoramento, troubleshooting, backup e manutencao
- **scripts/** - Scripts automatizados:
  - `maintenance.sh` - Manutencao diaria
  - `backup.sh` - Backup do banco
  - `restore.sh` - Restore do banco
  - `health-check.sh` - Verificacao de saude
- **docker-compose.monitoring.yml** - Stack de monitoramento (Prometheus + Grafana)

### Comandos Rapidos de Operacao

```bash
# Verificar saude
./scripts/health-check.sh

# Backup manual
./scripts/backup.sh

# Manutencao diaria
./scripts/maintenance.sh

# Monitoramento (Prometheus + Grafana)
docker-compose -f docker-compose.yml -f docker-compose.monitoring.yml up -d
```

## Roadmap

Veja **ROADMAP.md** para conhecer as proximas evolucoes planejadas.
