#!/usr/bin/env bash
# Creates the "dev" namespace in Nacos (profiles active=dev -> namespace=dev)
# and seeds an empty config for every service that uses
# `spring.config.import: nacos:...` so startup doesn't fail even though we
# aren't actually centralizing any config in Nacos yet.
set -euo pipefail

NACOS_URL="http://localhost:8848"

echo "Waiting for Nacos to be ready..."
until curl -sf "$NACOS_URL/nacos/v1/console/health/readiness" >/dev/null; do
  sleep 2
done

echo "Creating 'dev' namespace (ignore error if it already exists)..."
curl -s -X POST "$NACOS_URL/nacos/v1/console/namespaces" \
  --data-urlencode "customNamespaceId=dev" \
  --data-urlencode "namespaceName=dev" \
  --data-urlencode "namespaceDesc=local dev environment" || true
echo

SERVICES=(business-service customer-service gateway-service order-service payment-service user-service)

for svc in "${SERVICES[@]}"; do
  echo "Seeding empty config for $svc.yaml in namespace dev..."
  curl -s -X POST "$NACOS_URL/nacos/v1/cs/configs" \
    --data-urlencode "dataId=${svc}.yaml" \
    --data-urlencode "group=DEFAULT_GROUP" \
    --data-urlencode "tenant=dev" \
    --data-urlencode "type=yaml" \
    --data-urlencode "content=# no shared overrides yet, local application.yml/yaml wins" \
    > /dev/null
  echo "  done"
done

echo "Nacos setup complete."
