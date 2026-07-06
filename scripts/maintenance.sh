#!/bin/bash
# ============================================================
# maintenance.sh - Script de Manutencao Diaria
# API Inteligente de Orcamento - Spring AI
# ============================================================

set -e

APP_NAME="budgeting-api"
DB_NAME="budgeting-db"
LOG_FILE="/var/log/budgeting/maintenance-$(date +%Y%m%d).log"
BACKUP_DIR="/backups/budgeting"

mkdir -p $(dirname $LOG_FILE)
mkdir -p $BACKUP_DIR

log() {
    echo "[$(date '+%Y-%m-%d %H:%M:%S')] $1" | tee -a $LOG_FILE
}

log "=== INICIO DA MANUTENCAO ==="

# 1. Verificar status dos containers
log "1. Verificando status dos containers..."
if docker-compose ps | grep -q "Up"; then
    log "   OK Containers rodando"
else
    log "   ALERTA: Containers nao estao rodando!"
    docker-compose up -d
    log "   OK Containers reiniciados"
fi

# 2. Verificar espaco em disco
log "2. Verificando espaco em disco..."
DISK_USAGE=$(docker exec $DB_NAME df -h /var/lib/postgresql/data | awk 'NR==2 {print $5}' | sed 's/%//')
if [ "$DISK_USAGE" -gt 80 ]; then
    log "   ALERTA: Uso de disco em ${DISK_USAGE}%!"
else
    log "   OK Uso de disco: ${DISK_USAGE}%"
fi

# 3. Verificar erros nas ultimas 24h
log "3. Verificando erros nas ultimas 24h..."
ERROR_COUNT=$(docker-compose logs --since 24h $APP_NAME 2>/dev/null | grep -c "ERROR" || echo "0")
if [ "$ERROR_COUNT" -gt 0 ]; then
    log "   ATENCAO: $ERROR_COUNT erros encontrados"
else
    log "   OK Nenhum erro nas ultimas 24h"
fi

# 4. Verificar conexoes ativas no banco
log "4. Verificando conexoes ativas no PostgreSQL..."
CONN_COUNT=$(docker exec $DB_NAME psql -U budgeting_user -d budgeting -t -c "SELECT count(*) FROM pg_stat_activity WHERE state = 'active';" | xargs)
log "   INFO Conexoes ativas: $CONN_COUNT"

# 5. Verificar tamanho do banco
log "5. Verificando tamanho do banco..."
DB_SIZE=$(docker exec $DB_NAME psql -U budgeting_user -d budgeting -t -c "SELECT pg_size_pretty(pg_database_size('budgeting'));" | xargs)
log "   INFO Tamanho do banco: $DB_SIZE"

# 6. Verificar uso de memoria
log "6. Verificando uso de memoria..."
MEMORY_USAGE=$(docker stats --no-stream --format "table {{.MemPerc}}" $APP_NAME | tail -1 | sed 's/%//')
if [ "${MEMORY_USAGE%.*}" -gt 85 ]; then
    log "   ALERTA: Uso de memoria em ${MEMORY_USAGE}%!"
else
    log "   OK Uso de memoria: ${MEMORY_USAGE}"
fi

log "=== FIM DA MANUTENCAO ==="
