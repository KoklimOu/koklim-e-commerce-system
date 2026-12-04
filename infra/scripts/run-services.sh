#!/usr/bin/env bash
# Starts all 7 Spring Boot services on the host (not in docker) against the
# infra brought up by `docker compose -f infra/docker-compose.yml up -d`.
# Logs go to logs/<service>.log, PIDs to logs/<service>.pid.
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
LOG_DIR="$ROOT_DIR/logs"
mkdir -p "$LOG_DIR"

# Extra safety net: don't hard-fail if a nacos dataId is briefly missing.
EXTRA_OPTS="-Dspring.cloud.nacos.config.import-check.enabled=false"

MODULES=(
  "business-service/business-service-main"
  "customer-service/customer-service-main"
  "payment-service/payment-service-main"
  "user-service/user-main"
  "order-service/order-service-main"
  "notification-service"
  "gateway-service"
)

for module_path in "${MODULES[@]}"; do
  name="$(basename "$module_path")"

  echo "Starting $name (module: $module_path)..."
  (
    cd "$ROOT_DIR/$module_path"
    nohup mvn -q org.springframework.boot:spring-boot-maven-plugin:run \
      -Dspring-boot.run.jvmArguments="$EXTRA_OPTS" \
      > "$LOG_DIR/$name.log" 2>&1 &
    echo $! > "$LOG_DIR/$name.pid"
  )
  sleep 2
done

echo "All services launching in background. Tail logs/*.log to watch startup."
