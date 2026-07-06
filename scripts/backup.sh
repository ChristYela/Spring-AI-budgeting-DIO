#!/bin/bash
# ============================================================
# backup.sh - Script de Backup do Banco de Dados
# API Inteligente de Orcamento - Spring AI
# ============================================================

set -e

BACKUP_DIR="/backups/budgeting"
DB_CONTAINER="budgeting-db"
DB_USER="budgeting_user"
DB_NAME="budgeting"
RETENTION_DAYS=7

DATE=$(date +%Y%m%d_%H%M%S)
FILENAME="budgeting_backup_${DATE}.sql"

mkdir -p $BACKUP_DIR

echo "[$(date '+%Y-%m-%d %H:%M:%S')] Iniciando backup..."

if ! docker ps | grep -q $DB_CONTAINER; then
    echo "ERRO: Container $DB_CONTAINER nao esta rodando!"
    exit 1
fi

docker exec $DB_CONTAINER pg_dump -U $DB_USER -d $DB_NAME > $BACKUP_DIR/$FILENAME
gzip $BACKUP_DIR/$FILENAME

SIZE=$(du -h $BACKUP_DIR/${FILENAME}.gz | cut -f1)
echo "OK Backup completo: $BACKUP_DIR/${FILENAME}.gz ($SIZE)"

DELETED=$(find $BACKUP_DIR -name "*.gz" -mtime +$RETENTION_DAYS | wc -l)
find $BACKUP_DIR -name "*.gz" -mtime +$RETENTION_DAYS -delete

if [ "$DELETED" -gt 0 ]; then
    echo "OK $DELETED backup(s) antigo(s) removido(s)"
fi

echo "Backups disponiveis:"
ls -lh $BACKUP_DIR/*.gz 2>/dev/null || echo "   Nenhum backup encontrado"
