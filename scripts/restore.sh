#!/bin/bash
# ============================================================
# restore.sh - Script de Restore do Banco de Dados
# Uso: ./restore.sh <arquivo_backup.sql.gz>
# ============================================================

set -e

BACKUP_FILE="$1"
DB_CONTAINER="budgeting-db"
DB_USER="budgeting_user"
DB_NAME="budgeting"
APP_CONTAINER="budgeting-api"

if [ -z "$BACKUP_FILE" ]; then
    echo "ERRO: Arquivo de backup nao especificado"
    echo "Uso: $0 <arquivo_backup.sql.gz>"
    echo ""
    echo "Backups disponiveis:"
    ls -1 /backups/budgeting/*.gz 2>/dev/null || echo "   Nenhum backup encontrado"
    exit 1
fi

if [ ! -f "$BACKUP_FILE" ]; then
    echo "ERRO: Arquivo '$BACKUP_FILE' nao encontrado!"
    exit 1
fi

echo "ATENCAO: Este processo ira substituir todos os dados atuais!"
read -p "Deseja continuar? (sim/N): " CONFIRM

if [ "$CONFIRM" != "sim" ]; then
    echo "Restore cancelado."
    exit 0
fi

echo "[$(date '+%Y-%m-%d %H:%M:%S')] Iniciando restore..."

echo "Parando aplicacao..."
docker-compose stop $APP_CONTAINER

echo "Preparando banco..."
docker exec $DB_CONTAINER psql -U $DB_USER -d postgres -c "DROP DATABASE IF EXISTS $DB_NAME;"
docker exec $DB_CONTAINER psql -U $DB_USER -d postgres -c "CREATE DATABASE $DB_NAME;"

echo "Restaurando backup..."
if [[ "$BACKUP_FILE" == *.gz ]]; then
    gunzip -c "$BACKUP_FILE" | docker exec -i $DB_CONTAINER psql -U $DB_USER -d $DB_NAME
else
    cat "$BACKUP_FILE" | docker exec -i $DB_CONTAINER psql -U $DB_USER -d $DB_NAME
fi

echo "Reiniciando aplicacao..."
docker-compose start $APP_CONTAINER

echo "OK Restore completo!"
echo "Verificando dados..."
docker exec $DB_CONTAINER psql -U $DB_USER -d $DB_NAME -c "SELECT COUNT(*) as total_transacoes FROM transactions;"
