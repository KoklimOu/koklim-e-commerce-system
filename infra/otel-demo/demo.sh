#!/usr/bin/env bash
# OpenTelemetry demo: send "create customer" requests through the gateway,
# then print where to find each one in Grafana.
#
# Usage:
#   infra/otel-demo/demo.sh            # scenarios 1 and 2
#   infra/otel-demo/demo.sh --load 30  # also scenario 3: 30 extra requests
#
# Needs: gateway (8585), customer-service, user-service, Keycloak and
# grafana-lgtm (33000) running. See infra/otel-demo/README.md for the walkthrough.
#
# Trick: each request carries its own W3C `traceparent` header, so we know the
# trace ID in advance. The gateway continues that trace instead of starting a
# new one, and the script can print the exact trace ID to look up.

set -euo pipefail

GATEWAY=${GATEWAY:-http://localhost:8585}
GRAFANA=${GRAFANA:-http://localhost:33000}
LOAD=0
[[ "${1:-}" == "--load" ]] && LOAD=${2:-20}

TAG=$(date +%s)
RESULTS=()

# ---------- helpers -----------------------------------------------------------

new_trace_id() { openssl rand -hex 16; }
new_span_id()  { openssl rand -hex 8; }

# Grafana Explore link that opens one trace in Tempo.
tempo_link() {
  local panes
  panes=$(jq -cn --arg id "$1" '{a:{datasource:"tempo",queries:[{refId:"A",datasource:{type:"tempo",uid:"tempo"},queryType:"traceql",query:$id}],range:{from:"now-1h",to:"now"}}}')
  printf '%s/explore?schemaVersion=1&orgId=1&panes=%s' "$GRAFANA" "$(jq -rn --arg p "$panes" '$p|@uri')"
}

# Grafana Explore link that opens Loki filtered to one trace ID.
loki_link() {
  local query panes
  query="{service_name=~\".+\"} | trace_id=\"$1\""
  panes=$(jq -cn --arg q "$query" '{a:{datasource:"loki",queries:[{refId:"A",datasource:{type:"loki",uid:"loki"},expr:$q}],range:{from:"now-1h",to:"now"}}}')
  printf '%s/explore?schemaVersion=1&orgId=1&panes=%s' "$GRAFANA" "$(jq -rn --arg p "$panes" '$p|@uri')"
}

# post <trace_id> <path> <json body>  -> prints "<http status> <response body>"
post() {
  local out code body
  out=$(curl -s -m 15 -X POST "$GATEWAY$2" \
    -H 'Content-Type: application/json' \
    -H "traceparent: 00-$1-$(new_span_id)-01" \
    -d "$3" -w $'\n%{http_code}') || true
  code=${out##*$'\n'}
  body=${out%$'\n'*}
  echo "$code ${body//$'\n'/ }"
}

record() { RESULTS+=("$1|$2|$3|$4"); }   # scenario | trace id | status | note

step() { printf '\n\033[1;35m▶ %s\033[0m\n' "$1"; }
ok()   { printf '  \033[32m✓\033[0m %s\n' "$1"; }
warn() { printf '  \033[33m!\033[0m %s\n' "$1"; }

# ---------- preflight ---------------------------------------------------------

step "Preflight"
curl -s -m 5 -o /dev/null "$GRAFANA/api/health" && ok "Grafana is up ($GRAFANA)" || { warn "Grafana is not reachable at $GRAFANA"; exit 1; }
curl -s -m 5 -o /dev/null "$GATEWAY/actuator/health" && ok "Gateway is up ($GATEWAY)" || { warn "Gateway is not reachable at $GATEWAY"; exit 1; }

# ---------- scenario 1: happy path -------------------------------------------

step "Scenario 1 - create a user, then a customer for that user"

T1=$(new_trace_id)
read -r CODE BODY < <(post "$T1" /user-service/api/users "$(jq -cn --arg t "$TAG" '{
  username:("demo"+$t), email:("demo"+$t+"@example.com"),
  familyName:"Sok", givenName:"Dara",
  password:"Passw0rd!", confirmedPassword:"Passw0rd!", roleName:"CUSTOMER"}')")
USER_ID=$(jq -r '.id // empty' <<<"$BODY" 2>/dev/null || true)
if [[ "$CODE" == 201 && -n "$USER_ID" ]]; then
  ok "user created: $USER_ID (HTTP $CODE)"
else
  warn "create user failed (HTTP $CODE): ${BODY:0:200}"; exit 1
fi
record "1a create user" "$T1" "$CODE" "gateway -> user-service -> Keycloak + Postgres"

T2=$(new_trace_id)
read -r CODE BODY < <(post "$T2" /customer-service/api/customers "$(jq -cn --arg t "$TAG" --arg u "$USER_ID" '{
  userId:$u, username:("customer"+$t), familyName:"Sok", givenName:"Dara",
  email:("customer"+$t+"@example.com"), phoneNumber:"+85512345678"}')")
[[ "$CODE" == 201 ]] && ok "customer created (HTTP $CODE)" || warn "create customer returned HTTP $CODE: ${BODY:0:200}"
record "1b create customer" "$T2" "$CODE" "gateway -> customer -> user-service (check user)"

# ---------- scenario 2: failure path -----------------------------------------

step "Scenario 2 - create a customer for a user that does not exist"

T3=$(new_trace_id)
FAKE_USER=$(uuidgen | tr 'A-Z' 'a-z')
read -r CODE BODY < <(post "$T3" /customer-service/api/customers "$(jq -cn --arg t "$TAG" --arg u "$FAKE_USER" '{
  userId:$u, username:("ghost"+$t), familyName:"Ghost", givenName:"No",
  email:("ghost"+$t+"@example.com"), phoneNumber:"+85500000000"}')")
[[ "$CODE" -ge 400 ]] && ok "failed as expected (HTTP $CODE)" || warn "expected an error, got HTTP $CODE"
record "2  unknown user" "$T3" "$CODE" "user-service answers 404 - look for the error span"

# ---------- scenario 3: load (optional) --------------------------------------

if (( LOAD > 0 )); then
  step "Scenario 3 - $LOAD more create-customer requests (feeds the RED dashboard)"
  fails=0
  for i in $(seq 1 "$LOAD"); do
    read -r CODE _ < <(post "$(new_trace_id)" /customer-service/api/customers "$(jq -cn --arg t "$TAG$i" --arg u "$USER_ID" '{
      userId:$u, username:("load"+$t), familyName:"Sok", givenName:"Dara",
      email:("load"+$t+"@example.com"), phoneNumber:"+85512345678"}')")
    [[ "$CODE" == 201 ]] || fails=$((fails+1))
    printf '.'
  done
  echo; ok "$LOAD requests sent, $fails non-201"
fi

# ---------- where to look ----------------------------------------------------

step "Waiting 10s so logs, traces and metrics reach Grafana"
sleep 10

step "Where to look"
for r in "${RESULTS[@]}"; do
  IFS='|' read -r name tid code note <<<"$r"
  printf '\n  \033[1m%s\033[0m  (HTTP %s)  %s\n' "$name" "$code" "$note"
  printf '    trace id : %s\n' "$tid"
  printf '    trace    : %s\n' "$(tempo_link "$tid")"
  printf '    logs     : %s\n' "$(loki_link "$tid")"
done

cat <<EOF

  Dashboards : $GRAFANA/dashboards  ->  "RED Metrics (classic histogram)", service = customer-service
  Walkthrough: infra/otel-demo/README.md
EOF
