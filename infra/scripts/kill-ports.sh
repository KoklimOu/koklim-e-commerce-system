#!/usr/bin/env bash
# Kills whatever is listening on the service ports, regardless of how it was
# started (IntelliJ, mvn, run-services.sh). Pass specific ports as args to
# only kill those; with no args it kills all 7 service ports.
set -uo pipefail

ALL_PORTS=(8550 8551 8552 8553 8554 8555 8585)
PORTS=("${@:-${ALL_PORTS[@]}}")

for port in "${PORTS[@]}"; do
  pid="$(lsof -tiTCP:"$port" -sTCP:LISTEN 2>/dev/null)"
  if [ -n "$pid" ]; then
    echo "Killing pid $pid on port $port"
    kill -9 $pid 2>/dev/null
  else
    echo "Port $port: nothing listening"
  fi
done
