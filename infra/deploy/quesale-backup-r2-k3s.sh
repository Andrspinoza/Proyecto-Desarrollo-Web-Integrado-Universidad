#!/usr/bin/env bash
set -euo pipefail
. /etc/quesale/r2.env
export KUBECONFIG=/etc/rancher/k3s/k3s.yaml
NS=quesale
DIR=/var/backups/quesale/r2
mkdir -p "$DIR"
name="quesale-$(date -u +%Y%m%dT%H%M%SZ).sql.gz"
file="$DIR/$name"
kubectl -n "$NS" exec mysql-0 -- sh -c 'exec mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" --single-transaction --routines --triggers --databases quesale' 2>/dev/null | gzip > "$file"
gzip -t "$file"
[ "$(stat -c %s "$file")" -gt 10000 ] || { echo "respaldo demasiado chico: $file"; exit 1; }
curl --fail -sS --aws-sigv4 "aws:amz:auto:s3" --user "$R2_ACCESS_KEY:$R2_SECRET_KEY" \
  -H "x-amz-content-sha256: UNSIGNED-PAYLOAD" -T "$file" "$R2_ENDPOINT/$R2_BUCKET/mysql/$name"
find "$DIR" -name 'quesale-*.sql.gz' -mtime +7 -delete
echo "subido mysql/$name ($(stat -c %s "$file") bytes)"
