# OpenTelemetry demo: "create customer", seen in Grafana

A 15-minute walkthrough. One script sends real requests through the gateway,
then you follow each one in Grafana: as a **trace** (Tempo), as **logs**
(Loki) and as **metrics** (Prometheus).

## What you need running

| Thing | Where |
|---|---|
| grafana-lgtm | http://localhost:33000 |
| Gateway | http://localhost:8585 |
| customer-service, user-service | registered in Nacos |
| Keycloak, Postgres, Nacos | the usual `ecommerce-*` containers |

## Run it

```bash
infra/otel-demo/demo.sh            # scenarios 1 and 2
infra/otel-demo/demo.sh --load 30  # plus scenario 3 (traffic for dashboards)
```

The script prints, for every request, its **trace ID**, a **trace link** and
a **logs link**. Click the links (or paste the trace ID into Tempo).

> **How it knows the trace ID:** each request carries a W3C `traceparent`
> header that the script generated. The gateway *continues* that trace
> instead of starting a new one. This is the same header the services pass
> to each other, so you can also use it from Postman or curl.

---

## The request we follow

```
POST /customer-service/api/customers
│
gateway-service  ── routes by Nacos ──►  customer-service
                                          │  Feign: GET /api/users/{id}
                                          ▼
                                        user-service ──► Postgres + Keycloak
```

---

## Scenario 1: the happy path

**What the script does:** creates a user (`1a`), then a customer for that user (`1b`).

### Step 1 · Open the trace (Tempo)

Click the **trace** link for `1b create customer`.

You should see a waterfall like this (real numbers from a test run):

```
gateway-service   http post                     73 ms   201
└ gateway-service   HTTP POST (to customer)     67 ms
  └ customer-service  http post /api/customers  63 ms   201
    └ customer-service  HTTP GET (Feign)        22 ms   200
      └ user-service  http get /api/users/{id}  14 ms   200
```

**What to notice**

- **3 services, 1 trace.** Context propagation works: gateway → customer → user.
- **Where the time goes.** 63 ms in customer-service, but only 22 ms waiting on
  user-service. The rest is customer-service's own work (DB insert, etc.).
- **Click a span** to see its attributes: URL, status code, route ID
  (`lb://customer-service`).
- The extra small spans (`security filterchain`, `hmset`, `expire`) are Spring
  Security and the gateway's Redis session, also traced for free.

### Step 2 · Jump to its logs (trace → logs)

In the trace view, click **Related logs** (top right of the trace).
Or use the script's **logs** link.

You get every log line from **every service** for this one request:

| Service | Line |
|---|---|
| gateway | `Routing request POST …/customer-service/api/customers` |
| customer | `Execute CreateCustomerUseCase : CreateCustomerCommand[userId=…]` |
| user | `Get user by id: …` (DEBUG) |
| customer | `User found: UserResponse[…]` |
| gateway | `Completed request … 201 CREATED in 69 ms` |

**What to notice:** the lines are in order, across 3 processes, with no
grepping through 3 terminals. They're joined by `trace_id`.

### Step 3 · Go the other way (logs → trace)

Explore → **Loki** → query:

```logql
{service_name="customer-service"} |= "User found"
```

Expand a line → find the **`trace_id`** field → click the **Tempo** link next to it.
You land on the same waterfall. This is the usual starting point in real
life: *"I saw this log line — what else happened in that request?"*

---

## Scenario 2: the failure path

**What the script does:** creates a customer for a **random userId that does not exist**.

### Step 1 · Open the trace

Click the **trace** link for `2 unknown user`.

```
gateway-service   http post                     25 ms   500
└ customer-service  http post /api/customers    19 ms   500
  └ customer-service  HTTP GET (Feign)           7 ms   404
    └ user-service  http get /api/users/{id}     5 ms   404
```

**What to notice: the trace pinpoints the source.**

- The client only saw **500 Internal Server Error**.
- The trace shows the real story: **user-service answered 404** ("not found"),
  and **customer-service turned it into a 500**.
- Without a trace you would start debugging the wrong service.

Use the **Errors** filter above the span list to show only failed spans.

### Step 2 · The logs explain why

Open the **logs** link:

| Service | Line |
|---|---|
| customer | `Execute CreateCustomerUseCase : …userId=<random>` |
| user | `Get user by id: <random>` |
| customer | `UserFeignClientFallbackFactory: getById: … -> user not found` |
| gateway | `Completed request … 500 INTERNAL_SERVER_ERROR` |

**What you learned:** the Feign **fallback** caught the 404, and then the
create use case failed with a 500. *Discussion point:* should "user not found"
be a **400/404** to the client instead of a 500?

---

## Scenario 3: metrics (the big picture)

**What the script does:** `--load 30` sends 30 more create-customer requests.

Traces and logs are about **one request**. Metrics are about **all requests
over time**. Wait ~30 s after the run (metrics are pushed every 10 s), then:

### Dashboards → **RED Metrics (classic histogram)**

Pick `customer-service` at the top.

| Panel | Question it answers | What you should see |
|---|---|---|
| **R**ate | How many requests per second? | A bump during the load run |
| **E**rrors | How many failed? | The scenario-2 request(s) |
| **D**uration | How slow (p50/p95/p99)? | Tens of ms; the first request is slower (warm-up) |

### Dashboards → **JVM Overview (OpenTelemetry)**

Heap, GC and threads per service. Run `--load 200` and watch heap rise and GC kick in.

### Try a query yourself

Explore → **Prometheus** → paste:

```promql
sum by (status) (rate(http_server_requests_milliseconds_count{job="customer-service", uri="/api/customers", method="POST"}[1m]))
```

Requests per second, split by HTTP status (201 vs 500).

---

## Cheat sheet

| I want to… | Go to |
|---|---|
| See one request across services | **Tempo** → trace ID, or Search → service name |
| Read what the code logged for it | Trace → **Related logs** |
| Find a request from a log line | **Loki** → line → `trace_id` → Tempo link |
| Find slow requests | Tempo → Search → *Min duration* `100ms` |
| Find failed requests | Tempo → TraceQL `{ status = error }`, or the **Errors** filter |
| See traffic / error rate / latency | Dashboards → **RED Metrics** |
| Check memory / GC | Dashboards → **JVM Overview** |

## Troubleshooting

| Symptom | Likely cause |
|---|---|
| Trace link says "trace not found" | Wait 10–20 s and refresh; traces are sent in batches |
| A service is missing from the trace | It isn't running, or its OTLP endpoint is wrong (Docker needs `grafana-lgtm-ms:4318`) |
| Trace is there but a service has no logs | That code path has no `log.*` call. Spans are automatic; logs are not |
| No `Get user by id` line | user-service runs old code, or its log level is above DEBUG |
| SQL is not in Loki | `spring.jpa.show-sql` prints to stdout, not Logback. Use `logging.level.org.hibernate.SQL: DEBUG` |
| Script fails at "create user" | Keycloak is down, or the user-service admin client secret is missing (`config/application.yaml`) |
