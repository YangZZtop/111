#!/usr/bin/env bash
# 本地直接以 jar 方式启动 5 个微服务（基础设施需先用 docker compose 起好）。
# 用法：
#   1) cd deploy && docker compose up -d          # 启动 MySQL/Nacos/Seata/SkyWalking/MinIO
#   2) mvn -DskipTests package                     # 打包
#   3) bash scripts/start-all.sh                   # 启动全部服务
# 可选：设置 SW_AGENT=/path/to/skywalking-agent.jar 开启链路追踪
set -e
cd "$(dirname "$0")/.."

LOG_DIR=logs
mkdir -p "$LOG_DIR"

JAVA_AGENT=""
if [[ -n "$SW_AGENT" && -f "$SW_AGENT" ]]; then
  echo "启用 SkyWalking 探针: $SW_AGENT"
  JAVA_AGENT="-javaagent:$SW_AGENT -Dskywalking.collector.backend_service=${SW_OAP:-127.0.0.1:11800}"
fi

start() {
  local name=$1
  local sw="$JAVA_AGENT"
  if [[ -n "$sw" ]]; then sw="$sw -Dskywalking.agent.service_name=$name"; fi
  echo "启动 $name ..."
  nohup java $sw -jar "$name/target/$name.jar" > "$LOG_DIR/$name.log" 2>&1 &
  echo $! > "$LOG_DIR/$name.pid"
}

# 先起被依赖的服务
start library-user
start library-book
start library-file
sleep 5
start library-borrow
start library-gateway

echo "全部启动完成，日志见 $LOG_DIR/，统一入口: http://localhost:8080"
