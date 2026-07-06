# Roadmap de Evolucao - API Inteligente de Orcamento

## Versao Atual: 1.1.0
- Validacao inteligente de orcamento (CheckBudgetUseCase)
- Tool Calling com 6 ferramentas
- STT e TTS integrados
- Alertas de limite de gastos

## Proximas Versoes

### v1.2.0 - Autenticacao e Multi-Usuario
- [ ] JWT Authentication
- [ ] Cadastro de usuarios
- [ ] Cada usuario com seu proprio orcamento
- [ ] Permissoes (admin, usuario)

### v1.3.0 - Relatorios e Analytics
- [ ] Dashboard com graficos (Grafana)
- [ ] Relatorio mensal de gastos
- [ ] Comparativo mes a mes
- [ ] Predicao de gastos com IA

### v1.4.0 - Notificacoes
- [ ] Alertas por email quando orcamento atingir limite
- [ ] Notificacoes push (WebSocket)
- [ ] Lembretes de contas a pagar

### v1.5.0 - Integracoes
- [ ] Importacao de extratos bancarios (CSV, OFX)
- [ ] Integracao com APIs de banco (Open Banking)
- [ ] Exportacao para Excel/PDF

### v2.0.0 - Assistente Avancado
- [ ] Memoria de conversas (contexto entre interacoes)
- [ ] Sugestoes de economia baseadas em padroes
- [ ] Planejamento de metas financeiras
- [ ] Suporte a multi-idioma

## Ideias de Melhorias Tecnica
- [ ] Cache Redis para queries frequentes
- [ ] Rate limiting na API
- [ ] Testes de integracao com Testcontainers
- [ ] CI/CD com GitHub Actions
- [ ] Deploy na AWS/GCP
