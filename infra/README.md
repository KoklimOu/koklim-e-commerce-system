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
bash infra/scripts/run-rocketmq-dashboard.sh         # starts the RocketMQ dashboard (not docker, see below)
```

Logs: `logs/<module>.log`. Stop a hung service by port with
`bash infra/scripts/kill-ports.sh [port...]` (no args = kills all 7 service ports) — this
works regardless of whether a service was started by IntelliJ, `mvn`, or `run-services.sh`,
unlike `stop-services.sh` which only knows about PIDs it itself recorded.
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
| RocketMQ dashboard    | 8180 (native host process, not docker — see below) |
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

## RocketMQ Dashboard runs natively, not in Docker

`infra/rocketmq/broker.conf` sets `brokerIP1 = 127.0.0.1` — the address the broker
advertises to every client for actual message traffic (not just the nameserver lookup).
That's correct for `order-service`/`payment-service`/etc., which run on the host, but it
means a *containerized* dashboard can't use it (`127.0.0.1` inside a container means
itself, not the broker) — direct broker calls like topic stats or message browsing would
fail, even though nameserver-level info might still work. `host.docker.internal` was
tried as a fix but doesn't work either: host-run services can't resolve it without a
system-level `/etc/hosts` change (no sudo on this machine), and RocketMQ's Netty
transport ignores the JVM-level `-Djdk.net.hosts.file` workaround.

The actual fix: run the dashboard as a plain host process too, via
`infra/scripts/run-rocketmq-dashboard.sh`, using the jar at
`infra/rocketmq-dashboard/rocketmq-dashboard.jar` (gitignored — it's ~128MB, over
GitHub's 100MB file limit — extracted once from the `apacherocketmq/rocketmq-dashboard`
image, which is no longer in `docker-compose.yml`; `run-rocketmq-dashboard.sh` prints the
`docker run` + `docker cp` commands to re-extract it if the jar is ever missing).
Running on the host, it resolves `127.0.0.1` the same way every other service does, so
it gets full broker connectivity. One remaining limitation is unrelated to networking:
the dashboard image targets RocketMQ 5.x and our broker is 4.9.4, so a handful of newer
admin APIs (e.g. `topic/stats.query`) respond with `request type ... not supported` —
that's a protocol version mismatch, not a config problem.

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
