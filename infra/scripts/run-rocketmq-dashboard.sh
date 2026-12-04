#!/usr/bin/env bash
# Runs RocketMQ Dashboard as a plain host process (not Docker) so it resolves
# 127.0.0.1 the same way the other host-run services do, giving it real
# connectivity to the broker (brokerIP1 = 127.0.0.1 in infra/rocketmq/broker.conf).
# Running it in Docker instead only gets nameserver-level info; direct broker
# calls (topic stats, message browsing) fail since 127.0.0.1 means a different
# thing inside a container.
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
JAR="$ROOT_DIR/infra/rocketmq-dashboard/rocketmq-dashboard.jar"
LOG_DIR="$ROOT_DIR/logs"
mkdir -p "$LOG_DIR"

if [ ! -f "$JAR" ]; then
  echo "Missing $JAR" >&2
  echo "Extract it once from the (now-removed) docker image, e.g.:" >&2
  echo "  docker run -d --name tmp-rmq apacherocketmq/rocketmq-dashboard:latest" >&2
  echo "  docker cp tmp-rmq:/rocketmq-dashboard.jar \"$JAR\"" >&2
  echo "  docker rm -f tmp-rmq" >&2
  exit 1
fi

nohup java -Drocketmq.config.namesrvAddr=127.0.0.1:9876 -Dserver.port=8180 \
  -jar "$JAR" \
  > "$LOG_DIR/rocketmq-dashboard.log" 2>&1 &
echo $! > "$LOG_DIR/rocketmq-dashboard.pid"
echo "RocketMQ Dashboard starting (pid $!), logs at $LOG_DIR/rocketmq-dashboard.log"
echo "http://localhost:8180"
