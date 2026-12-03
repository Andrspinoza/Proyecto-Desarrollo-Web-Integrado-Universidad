#!/usr/bin/env bash
set -euo pipefail
. /etc/quesale/r2.env
k3s etcd-snapshot save --name quesale --s3 --s3-endpoint "${R2_ENDPOINT#https://}" --s3-bucket "$R2_BUCKET" \
  --s3-folder etcd --s3-region auto --s3-access-key "$R2_ACCESS_KEY" --s3-secret-key "$R2_SECRET_KEY" 2>&1 \
  | grep -E 'saved|level=error' | tail -1
k3s etcd-snapshot prune --name quesale --snapshot-retention 12 >/dev/null 2>&1 || true
