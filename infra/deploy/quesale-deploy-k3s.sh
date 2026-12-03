#!/usr/bin/env bash
set -euo pipefail

NS=quesale
BACKUPS=/var/backups/quesale
KEEP=10
export KUBECONFIG=/etc/rancher/k3s/k3s.yaml

read -r command sha extra <<<"${SSH_ORIGINAL_COMMAND:-}"
if [[ ! "${command:-}" =~ ^deploy-(api|web)$ || ! "${sha:-}" =~ ^[0-9a-f]{40}$ || -n "${extra:-}" ]]; then
  echo "Uso: deploy-api <sha-del-commit> | deploy-web <sha-del-commit>" >&2
  exit 2
fi
target="${command#deploy-}"

exec 9>/var/lock/quesale-deploy-$target.lock
flock -n 9 || { echo "Hay otro despliegue de $target en curso" >&2; exit 3; }

if [ "$target" = api ]; then
  image="ghcr.io/andrspinoza/quesale-api:sha-$sha"
  mkdir -p "$BACKUPS"
  kubectl -n "$NS" exec mysql-0 -- sh -c 'exec mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" --single-transaction --routines --triggers --databases quesale' 2>/dev/null | gzip > "$BACKUPS/pre-$sha.sql.gz"
  gzip -t "$BACKUPS/pre-$sha.sql.gz"
  ls -1t "$BACKUPS"/pre-*.sql.gz | tail -n +$((KEEP + 1)) | xargs -r rm -f
else
  image="ghcr.io/andrspinoza/quesale-web:sha-$sha"
fi

previous="$(kubectl -n "$NS" get deploy "$target" -o jsonpath='{.spec.template.spec.containers[0].image}')"
if [ "$previous" = "$image" ]; then
  echo "$target ya corre $sha"
  exit 0
fi

kubectl -n "$NS" set image "deploy/$target" "$target=$image" >/dev/null
if kubectl -n "$NS" rollout status "deploy/$target" --timeout=600s; then
  echo "Desplegado $target $sha"
  exit 0
fi

kubectl -n "$NS" logs "deploy/$target" --tail=40 >&2 || true
kubectl -n "$NS" rollout undo "deploy/$target" >/dev/null
kubectl -n "$NS" rollout status "deploy/$target" --timeout=600s >&2 && echo "Revertido a $previous" >&2
exit 1
