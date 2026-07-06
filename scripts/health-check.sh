#!/bin/bash
# ============================================================
# health-check.sh - Verificacao de Saude da Aplicacao
# ============================================================

set -e

APP_URL="http://localhost:8080"
DB_CONTAINER="budgeting-db"
DB_USER="budgeting_user"
DB_NAME="budgeting"

ERRORS=0

check() {
    if [ $1 -eq 0 ]; then
        echo "   OK $2"
    else
        echo "   ERRO $2"
        ERRORS=$((ERRORS + 1))
    fi
}

echo "=== VERIFICACAO DE SAUDE ==="
echo "Data: $(date)"
echo ""

# 1. Container PostgreSQL
echo "1. PostgreSQL:"
docker ps | grep -q $DB_CONTAINER
check $? "Container rodando"

docker exec $DB_CONTAINER pg_isready -U $DB_USER > /dev/null 2>&1
check $? "Servico respondendo"

# 2. Container Aplicacao
echo ""
echo "2. Aplicacao Spring Boot:"
docker ps | grep -q "budgeting-api"
check $? "Container rodando"

# 3. Endpoint REST
echo ""
echo "3. Endpoints REST:"
curl -s -o /dev/null -w "%{http_code}" $APP_URL/api/transactions > /dev/null 2>&1
check $? "GET /api/transactions acessivel"

# 4. Banco de dados
echo ""
echo "4. Banco de Dados:"
TX_COUNT=$(docker exec $DB_CONTAINER psql -U $DB_USER -d $DB_NAME -t -c "SELECT COUNT(*) FROM transactions;" 2>/dev/null | xargs)
if [ -n "$TX_COUNT" ]; then
    echo "   OK Tabela transactions acessivel ($TX_COUNT registros)"
else
    echo "   ERRO Tabela transactions inacessivel"
    ERRORS=$((ERRORS + 1))
fi

BUDGET_COUNT=$(docker exec $DB_CONTAINER psql -U $DB_USER -d $DB_NAME -t -c "SELECT COUNT(*) FROM budgets;" 2>/dev/null | xargs)
if [ -n "$BUDGET_COUNT" ]; then
    echo "   OK Tabela budgets acessivel ($BUDGET_COUNT registros)"
else
    echo "   ERRO Tabela budgets inacessivel"
    ERRORS=$((ERRORS + 1))
fi

# 5. Recursos
echo ""
echo "5. Recursos do Sistema:"
CPU=$(docker stats --no-stream --format "{{.CPUPerc}}" budgeting-api 2>/dev/null | sed 's/%//')
MEM=$(docker stats --no-stream --format "{{.MemPerc}}" budgeting-api 2>/dev/null | sed 's/%//')

if [ -n "$CPU" ]; then
    echo "   INFO CPU: ${CPU}% | Memoria: ${MEM}%"
fi

echo ""
if [ $ERRORS -eq 0 ]; then
    echo "OK TODOS OS CHECKS PASSARAM!"
    exit 0
else
    echo "ERRO $ERRORS FALHA(S) ENCONTRADA(S)"
    exit 1
fi
