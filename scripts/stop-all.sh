#!/usr/bin/env bash
# 停止由 start-all.sh 启动的服务
set -e
cd "$(dirname "$0")/.."
for pid in logs/*.pid; do
  [[ -f "$pid" ]] || continue
  kill "$(cat "$pid")" 2>/dev/null && echo "已停止 $(basename "$pid" .pid)" || true
  rm -f "$pid"
done
