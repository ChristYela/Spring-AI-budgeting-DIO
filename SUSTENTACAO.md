# Guia de Sustentacao - API Inteligente de Orcamento

## Sumario

1. [Visao Geral](#1-visao-geral)
2. [Arquitetura e Componentes](#2-arquitetura-e-componentes)
3. [Monitoramento](#3-monitoramento)
4. [Manutencao Preventiva](#4-manutencao-preventiva)
5. [Resolucao de Problemas](#5-resolucao-de-problemas)
6. [Backup e Recuperacao](#6-backup-e-recuperacao)
7. [Atualizacoes e Patches](#7-atualizacoes-e-patches)
8. [Escalabilidade](#8-escalabilidade)
9. [Checklist Diario/Semanal/Mensal](#9-checklist)
10. [Contatos e Responsabilidades](#10-contatos)

---

## 1. Visao Geral

### 1.1 O que e este projeto?

API REST que integra Inteligencia Artificial (OpenAI) com gestao financeira pessoal. Processa comandos de voz e texto para criar transacoes, consultar saldos e alertar sobre limites de orcamento.

### 1.2 Componentes Principais

| Componente | Tecnologia | Funcao |
|------------|-----------|--------|
| Aplicacao | Spring Boot 3.4 + Java 21 | Logica de negocio e API |
| IA | OpenAI API (GPT-4o, Whisper, TTS) | Processamento de linguagem e audio |
| Banco de Dados | PostgreSQL 16 | Persistencia de transacoes e orcamentos |
| Migracoes | Flyway | Controle de schema do banco |
| Container | Docker + Docker Compose | Empacotamento e orquestracao |

### 1.3 Dependencias Externas Criticas

- **OpenAI API**: Sem ela, a IA nao funciona (STT, chat, TTS)
- **PostgreSQL**: Sem ele, dados nao persistem
- **Rede**: Necessaria para chamadas a OpenAI

---

## 2. Arquitetura e Componentes

### 2.1 Diagrama de Fluxo de Dados

```
Usuario (Voz/Texto)
    |
    v
[TransactionController] --- REST API
    |
    +---> [AssistantService] --- ChatClient + Tool Calling
    |           |
    |           +---> [BudgetTools] (@Tool)
    |           |       |
    |           |       +---> [CreateTransactionUseCase]
    |           |       +---> [ListTransactionsUseCase]
    |           |       +---> [CheckBudgetUseCase]  <-- EVOLUCAO
    |           |
    |           +---> [AudioService]
    |                   |
    |                   +---> OpenAI Whisper (STT)
    |                   +---> OpenAI TTS
    |
    +---> [TransactionRepository] --- JPA
    |           |
    |           +---> PostgreSQL
    |
    +---> [BudgetRepository] --- JPA
                |
                +---> PostgreSQL
```

### 2.2 Camadas da Arquitetura

```
+--------------------------------------------------+
|  CAMADA DE APRESENTACAO (Presentation)            |
|  TransactionController - Endpoints REST            |
+--------------------------------------------------+
                      |
+--------------------------------------------------+
|  CAMADA DE APLICACAO (Application)                |
|  Use Cases: Create, List, CheckBudget             |
|  DTOs: Request, Response, BudgetCheckResult       |
+--------------------------------------------------+
                      |
+--------------------------------------------------+
|  CAMADA DE DOMINIO (Domain)                       |
|  Entidades: Transaction, Budget                   |
|  Repositories: Interfaces                         |
+--------------------------------------------------+
                      |
+--------------------------------------------------+
|  CAMADA DE INFRAESTRUTURA (Infrastructure)        |
|  AI: AssistantService, AudioService, BudgetTools  |
|  Persistence: JPA Repositories (implementacao)    |
|  Web: Controllers, Exception Handlers             |
+--------------------------------------------------+
```

### 2.3 Pontos de Falha Conhecidos

| Componente | Risco | Impacto | Mitigacao |
|------------|-------|---------|-----------|
| OpenAI API | Indisponibilidade | IA offline | Retry + fallback para texto |
| PostgreSQL | Falha de disco | Perda de dados | Backup diario + replica |
| Rede | Latencia alta | Timeouts | Timeout configuravel |
| Memoria | Vazamento | OOM | Monitoramento JVM |

---

## 3. Monitoramento

### 3.1 Logs da Aplicacao

```bash
# Ver logs em tempo real
docker-compose logs -f app

# Ver logs do banco
docker-compose logs -f postgres

# Ver logs com filtro de erro
docker-compose logs app | grep ERROR
```

### 3.2 Metricas Importantes

| Metrica | Comando | Limite de Alerta |
|---------|---------|-----------------|
| CPU | `docker stats` | > 80% por 5 min |
| Memoria | `docker stats` | > 85% por 5 min |
| Disco DB | `docker exec budgeting-db df -h` | > 80% usado |
| Latencia API | Logs Spring | > 2000ms |
| Erros 5xx | Logs Spring | > 5% das requisicoes |

### 3.3 Health Checks

```bash
# Health check da aplicacao
curl http://localhost:8080/actuator/health

# Health check do banco (via container)
docker exec budgeting-db pg_isready -U budgeting_user
```

### 3.4 Adicionar Actuator (recomendado)

No `build.gradle.kts`, adicione:
```kotlin
implementation("org.springframework.boot:spring-boot-starter-actuator")
```

No `application.properties`:
```properties
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=always
```

---

## 4. Manutencao Preventiva

### 4.1 Diaria

- [ ] Verificar logs de erro (`docker-compose logs app | grep ERROR`)
- [ ] Verificar espaco em disco do banco
- [ ] Verificar consumo de API OpenAI (custo)

### 4.2 Semanal

- [ ] Analisar metricas de performance
- [ ] Verificar se ha atualizacoes de seguranca do Spring Boot
- [ ] Revisar logs de acesso (tentativas de uso indevido)

### 4.3 Mensal

- [ ] Backup completo do banco de dados
- [ ] Revisar e arquivar logs antigos
- [ ] Testar restore do backup
- [ ] Revisar custos da OpenAI API
- [ ] Atualizar dependencias (Gradle: `./gradlew dependencyUpdates`)

### 4.4 Scripts de Manutencao

```bash
#!/bin/bash
# maintenance.sh - Script de manutencao diaria

echo "=== Manutencao Diaria - $(date) ==="

# Verificar containers
echo "Status dos containers:"
docker-compose ps

# Verificar espaco em disco
echo "Espaco em disco:"
docker exec budgeting-db df -h /var/lib/postgresql/data

# Verificar logs de erro
echo "Erros nas ultimas 24h:"
docker-compose logs --since 24h app | grep -i error || echo "Nenhum erro encontrado"

# Verificar conexoes ativas no banco
echo "Conexoes ativas no PostgreSQL:"
docker exec budgeting-db psql -U budgeting_user -d budgeting -c "SELECT count(*) FROM pg_stat_activity;"

echo "=== Fim da Manutencao ==="
```

---

## 5. Resolucao de Problemas

### 5.1 Problema: Aplicacao nao inicia

**Sintomas:** Container `budgeting-api` reinicia continuamente

**Diagnostico:**
```bash
docker-compose logs app
```

**Causas comuns:**
1. **Chave OpenAI ausente**
   ```bash
   echo $OPENAI_API_KEY  # Deve retornar a chave
   ```
   **Solucao:** `export OPENAI_API_KEY="sua_chave"`

2. **Banco de dados nao acessivel**
   ```bash
   docker-compose logs postgres
   docker exec budgeting-db pg_isready -U budgeting_user
   ```
   **Solucao:** `docker-compose up -d postgres`

3. **Porta 8080 em uso**
   ```bash
   lsof -i :8080
   ```
   **Solucao:** Matar processo ou mudar porta no `application.properties`

### 5.2 Problema: IA nao responde

**Sintomas:** Endpoint `/api/assistant/chat` retorna erro ou timeout

**Diagnostico:**
```bash
curl -X POST http://localhost:8080/api/assistant/chat   -H "Content-Type: text/plain"   -d "teste"
```

**Causas comuns:**
1. **Quota da OpenAI excedida**
   - Verificar no dashboard da OpenAI
   **Solucao:** Aguardar reset ou atualizar plano

2. **Modelo indisponivel**
   - Verificar status: https://status.openai.com
   **Solucao:** Mudar modelo no `application.properties`

3. **Timeout de rede**
   ```properties
   # Aumentar timeout
   spring.ai.openai.chat.options.timeout=30s
   ```

### 5.3 Problema: Transacoes nao sao salvas

**Sintomas:** IA diz que criou, mas nao aparece no banco

**Diagnostico:**
```bash
# Verificar conexao com banco
docker exec budgeting-db psql -U budgeting_user -d budgeting -c "SELECT COUNT(*) FROM transactions;"

# Verificar logs da aplicacao
docker-compose logs app | grep -i "transacao\|transaction\|jpa\|hibernate"
```

**Causas comuns:**
1. **Flyway falhou**
   ```bash
   docker exec budgeting-db psql -U budgeting_user -d budgeting -c "\dt"
   ```
   **Solucao:** `docker-compose down -v` (apaga dados!) e subir de novo

2. **Transacao rollback**
   - Verificar validacoes no `CreateTransactionRequest`
   **Solucao:** Corrigir dados de entrada

### 5.4 Problema: Audio nao funciona

**Sintomas:** `/api/assistant/audio/*` retorna erro

**Diagnostico:**
```bash
# Testar STT isolado
curl -X POST http://localhost:8080/api/assistant/audio/text   -F "audio=@teste.mp3" -v
```

**Causas comuns:**
1. **Formato de audio nao suportado**
   - Whisper suporta: mp3, mp4, mpeg, mpga, m4a, wav, webm
   **Solucao:** Converter para MP3

2. **Arquivo muito grande**
   - Limite da OpenAI: 25MB
   **Solucao:** Comprimir ou dividir audio

### 5.5 Matriz de Problemas Rapida

| Problema | Comando Rapido | Solucao Rapida |
|----------|---------------|----------------|
| App nao sobe | `docker-compose logs app` | Verificar env vars |
| DB offline | `docker-compose ps` | `docker-compose up -d postgres` |
| IA offline | `curl -v /api/assistant/chat` | Verificar OPENAI_API_KEY |
| Lentidao | `docker stats` | Escalar CPU/Memoria |
| Erro 500 | `docker-compose logs app | tail -50` | Verificar stack trace |

---

## 6. Backup e Recuperacao

### 6.1 Backup do Banco de Dados

```bash
#!/bin/bash
# backup.sh

BACKUP_DIR="/backups/budgeting"
DATE=$(date +%Y%m%d_%H%M%S)
FILENAME="budgeting_backup_$DATE.sql"

# Criar diretorio se nao existir
mkdir -p $BACKUP_DIR

# Backup
docker exec budgeting-db pg_dump -U budgeting_user -d budgeting > $BACKUP_DIR/$FILENAME

# Comprimir
gzip $BACKUP_DIR/$FILENAME

# Manter apenas ultimos 7 dias
find $BACKUP_DIR -name "*.gz" -mtime +7 -delete

echo "Backup completo: $BACKUP_DIR/$FILENAME.gz"
```

### 6.2 Restore do Banco

```bash
#!/bin/bash
# restore.sh

BACKUP_FILE="$1"  # Passar arquivo como argumento

if [ -z "$BACKUP_FILE" ]; then
    echo "Uso: ./restore.sh <arquivo_backup.sql.gz>"
    exit 1
fi

# Parar aplicacao
docker-compose stop app

# Restaurar banco
gunzip -c $BACKUP_FILE | docker exec -i budgeting-db psql -U budgeting_user -d budgeting

# Reiniciar aplicacao
docker-compose start app

echo "Restore completo!"
```

### 6.3 Backup dos Dados da Aplicacao

```bash
# Backup completo (codigo + banco + configs)
tar -czf budgeting_full_backup_$(date +%Y%m%d).tar.gz   spring-ai-budgeting/   /backups/budgeting/
```

---

## 7. Atualizacoes e Patches

### 7.1 Atualizar Spring Boot

```bash
# 1. Alterar versao no build.gradle.kts
# plugins { id("org.springframework.boot") version "NOVA_VERSAO" }

# 2. Testar compatibilidade
./gradlew test

# 3. Verificar deprecacoes
./gradlew build 2>&1 | grep -i "deprecated"

# 4. Build e deploy
./gradlew bootBuildImage
docker-compose up -d --build
```

### 7.2 Atualizar Spring AI

```bash
# 1. Alterar versao no gradle.properties
# spring-ai.version=NOVA_VERSAO

# 2. Verificar breaking changes na documentacao
# https://docs.spring.io/spring-ai/reference/index.html

# 3. Testar integracao com OpenAI
./gradlew test

# 4. Verificar se @Tool annotation mudou
```

### 7.3 Atualizar Modelo da OpenAI

No `application.properties`:
```properties
# De:
spring.ai.openai.chat.options.model=gpt-4o-mini

# Para (mais poderoso, mais caro):
spring.ai.openai.chat.options.model=gpt-4o

# Ou (mais barato):
spring.ai.openai.chat.options.model=gpt-3.5-turbo
```

---

## 8. Escalabilidade

### 8.1 Escalar Verticalmente (mais poder)

```yaml
# docker-compose.yml - aumentar recursos
services:
  app:
    deploy:
      resources:
        limits:
          cpus: '2.0'
          memory: 2G
        reservations:
          cpus: '1.0'
          memory: 1G
```

### 8.2 Escalar Horizontalmente (mais instancias)

```yaml
# docker-compose.yml - multiplas instancias
services:
  app:
    deploy:
      replicas: 3
    # + load balancer (nginx, traefik)
```

### 8.3 Otimizacoes de Performance

```properties
# application.properties
# Pool de conexoes com banco
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5

# Cache de queries JPA
spring.jpa.properties.hibernate.cache.use_second_level_cache=true

# Compressao de respostas
server.compression.enabled=true
```

---

## 9. Checklist

### 9.1 Checklist Diario (5 min)

```
□ Containers rodando: docker-compose ps
□ Sem erros criticos: docker-compose logs app | grep ERROR
□ Banco respondendo: docker exec budgeting-db pg_isready
□ Espaco em disco OK: docker exec budgeting-db df -h
```

### 9.2 Checklist Semanal (15 min)

```
□ Revisar metricas de performance
□ Verificar logs de acesso (tentativas suspeitas)
□ Verificar custo da OpenAI API
□ Limpar logs antigos
□ Verificar alertas de seguranca (dependabot, etc.)
```

### 9.3 Checklist Mensal (1 hora)

```
□ Backup completo e teste de restore
□ Atualizar dependencias (se seguro)
□ Revisar e atualizar documentacao
□ Analisar custos totais (infra + OpenAI)
□ Revisar plano de orcamento (categorias, limites)
□ Testar cenario de disaster recovery
```

---

## 10. Contatos e Responsabilidades

| Papel | Responsabilidade | Conhecimento Necessario |
|-------|-----------------|------------------------|
| **DevOps** | Infra, deploy, monitoramento | Docker, Linux, Redes |
| **Backend** | Codigo, bugs, features | Java, Spring, SQL |
| **IA/ML** | Prompts, modelos, custos | OpenAI API, NLP |
| **DBA** | Banco de dados, backups | PostgreSQL, SQL |
| **PO** | Requisitos, prioridades | Negocio, UX |

### 10.1 Comandos de Emergencia

```bash
# Reiniciar tudo
docker-compose down && docker-compose up -d

# Reiniciar apenas app
docker-compose restart app

# Ver ultimos erros
docker-compose logs --tail=100 app

# Acessar banco manualmente
docker exec -it budgeting-db psql -U budgeting_user -d budgeting

# Verificar uso de recursos
docker stats --no-stream
```

---

## Apendice A: Variaveis de Ambiente

| Variavel | Obrigatoria | Padrao | Descricao |
|----------|-------------|--------|-----------|
| `OPENAI_API_KEY` | Sim | - | Chave da API OpenAI |
| `SPRING_DATASOURCE_URL` | Nao | jdbc:postgresql://localhost:5432/budgeting | URL do banco |
| `SPRING_DATASOURCE_USERNAME` | Nao | budgeting_user | Usuario do banco |
| `SPRING_DATASOURCE_PASSWORD` | Nao | budgeting_pass | Senha do banco |
| `SPRING_AI_OPENAI_API_KEY` | Nao | $OPENAI_API_KEY | Chave OpenAI (fallback) |
| `SERVER_PORT` | Nao | 8080 | Porta da aplicacao |

## Apendice B: Endpoints de Saude

```bash
# Health check basico
curl http://localhost:8080/actuator/health

# Info da aplicacao
curl http://localhost:8080/actuator/info

# Metricas JVM
curl http://localhost:8080/actuator/metrics/jvm.memory.used
```

## Apendice C: Comandos Uteis do Gradle

```bash
# Build
./gradlew build

# Testes
./gradlew test

# Executar
./gradlew bootRun

# Build de imagem Docker
./gradlew bootBuildImage

# Ver dependencias
./gradlew dependencies

# Ver atualizacoes disponiveis
./gradlew dependencyUpdates
```
