# Running the stack locally

## One-time setup

```bash
docker compose -f infra/docker-compose.yml up -d
bash infra/scripts/setup-nacos.sh      # creates the "dev" Nacos namespace + seed configs
mvn -q install -DskipTests             # installs all reactor modules into ~/.m2 so each
                                        # service can resolve its sibling module jars
```

## Every time after that

```bash
docker compose -f infra/docker-compose.yml up -d   # idempotent, reuses existing volumes
bash infra/scripts/run-services.sh                  # starts all 7 Spring Boot services
```

Logs: `logs/<module>.log`. Stop everything with `bash infra/scripts/stop-services.sh`.
Stop infra with `docker compose -f infra/docker-compose.yml down` (add `-v` to wipe the
Postgres volume too).

## Ports

| Service              | Port |
|----------------------|------|
| order-service        | 8550 |
| customer-service     | 8551 |
| business-service     | 8552 |
| payment-service      | 8553 |
| user-service         | 8554 |
| notification-service | 8555 |
| gateway-service      | 8585 |
| Postgres             | 8432 |
| Redis                | 6379 |
| Nacos console/API    | 8848 |
| RocketMQ nameserver   | 9876 |
| RocketMQ dashboard    | 8180 |
| Keycloak             | 8888 |

## Keycloak

Realm `ecommerce` is auto-imported from `infra/keycloak/ecommerce-realm.json` on first
container start. It defines:

- `ecommerce-admin-client` — confidential, service-account client used by
  `user-service`'s `KeycloakAdminClientConfig`. Secret matches what's hardcoded there.
  Service account has `realm-management` roles (`manage-users`, `view-users`,
  `query-users`).
- `ecommerce-postman` — public client used by `gateway-service`'s OAuth2 login
  (authorization_code), redirect URI `http://localhost:8585/login/oauth2/code/ecommerce-postman`.
- Realm roles `CUSTOMER`, `ADMIN` (user-service lets callers assign arbitrary role
  names at user-creation time; these two are just pre-created conveniences).
- A test user: `testuser` / `Passw0rd!` (role `CUSTOMER`) for trying the login flow
  end-to-end via `http://localhost:8585/oauth2/authorization/ecommerce-postman`.
- Keycloak admin console: `admin` / `admin` at `http://localhost:8888`.

To edit the realm after the first import, either use the Keycloak admin console
directly (changes persist in its own container volume... there currently isn't one
configured, so a `docker compose down` will reset Keycloak — add a volume on
`/opt/keycloak/data` if you need the console edits to survive), or edit
`ecommerce-realm.json` and recreate the container.

## Known harmless noise

Every service logs a repeating `ERROR ... HttpLoginProcessor : login failed: User nacos
not found` every few seconds. This is cosmetic: Nacos auth is disabled in
`docker-compose.yml` (`NACOS_AUTH_ENABLE: "false"`) for simplicity, but each service's
`application.yml`/`yaml` still configures a `nacos`/`qwer` username/password, which the
client dutifully tries and fails to use. Registration, discovery, and config import all
work over the unauthenticated path regardless. Ignore it, or stop configuring
`spring.cloud.nacos.*.username/password` if the noise bothers you.

## What's NOT wired up

- Sentinel dashboard (`localhost:8081`) isn't started — several services try to report
  to it and fail silently in the background. Non-fatal.
- `business-service` and `payment-service` have no REST controllers (no `-restapi`
  module) — they're only reachable via other services / messaging, not directly over
  HTTP.
- Nacos holds only empty placeholder configs per service (seeded by
  `setup-nacos.sh`) — nothing is actually centralized there yet; each service still
  runs on its local `application.yml`/`yaml`.
