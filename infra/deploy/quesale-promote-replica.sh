#!/usr/bin/env bash
set -euo pipefail
export KUBECONFIG=${KUBECONFIG:-/etc/rancher/k3s/k3s.yaml}
NS=quesale
[ "${1:-}" = "--confirmar" ] || { echo "uso: quesale-promote-replica --confirmar  (convierte mysql-replica en la base principal)"; exit 2; }
kubectl -n "$NS" exec mysql-replica-0 -- sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" -e "STOP REPLICA; RESET REPLICA ALL; SET PERSIST super_read_only=OFF; SET PERSIST read_only=OFF;"' 2>/dev/null
kubectl -n "$NS" patch service mysql -p '{"spec":{"selector":{"app":"mysql-replica"}}}'
kubectl -n "$NS" rollout restart deployment/api
kubectl -n "$NS" rollout status deployment/api --timeout=600s
echo "mysql-replica es ahora la base principal"
