# trading-os

A local, single-user algorithmic trading platform for Indian equities (NSE/BSE) via Zerodha,
focused on swing trading and delivery (CNC) — no F&O, no intraday. Built as a Gradle multi-module
modular monolith following hexagonal architecture, so new strategies can be added without
touching the core system.

See [PLATFORM_DESIGN.md](PLATFORM_DESIGN.md) for the full design spec, architectural decisions,
and phase roadmap. This README covers what's built (Phase 1) and how to run it.

## What's implemented (Phase 1)

| Module | Responsibility |
|---|---|
| `common` | Framework-agnostic domain model: `Candle`, `Order`, `Position`, `Portfolio`, `Trade`, value objects (`Money`/`Price`/`Quantity`), enums, domain events. Zero Spring dependency. |
| `strategy-api` | The `TradingStrategy` port and `StrategyContext` every strategy plugin receives. Zero Spring dependency. |
| `market-data` | Historical/live data provider ports, candle aggregation, in-memory cache, the NSE trading-calendar service, replay support. |
| `broker-integrations/broker-api` | The `Broker` port (`placeOrder`/`modifyOrder`/`cancelOrder`/`getOrders`/`getPositions`/`getBalance`). |
| `broker-integrations/paper-trading` | In-memory paper-trading `Broker` implementation. Fills simulated against the latest daily close; no short-selling. |
| `strategy-engine` | Loads `TradingStrategy` beans, starts/stops them, builds their `StrategyContext`, evaluates them (on demand or on a schedule) and publishes `SignalGenerated` events. Strategies never place orders. |
| `api` | The composition root: REST dashboard API, OpenAPI/Swagger, Actuator health + Prometheus metrics, Flyway-managed MySQL migrations. |
| `architecture-tests` | ArchUnit rules that enforce the module dependency graph as a build failure. |

Deliberately **not** in Phase 1 (see [PLATFORM_DESIGN.md](PLATFORM_DESIGN.md) for the full roadmap):
execution engine, risk engine, portfolio-service, journal/analytics/scanner/notification services,
authentication (none — this runs locally for one person), any broker besides Zerodha, and anything
F&O/intraday.

## Running it

### Option A — infra in Docker, app on the host (recommended for development)

```bash
docker compose up -d mysql redis kafka prometheus grafana
./gradlew :api:bootRun
```

The app reads `DB_HOST`/`DB_PORT`/`DB_NAME`/`DB_USERNAME`/`DB_PASSWORD` env vars (defaults match
the docker-compose MySQL service). Redis and Kafka are provisioned but not yet consumed by any
Phase 1 code — they're ready for Phase 2 (caching, the transactional outbox).

### Option B — everything in Docker

```bash
docker compose up --build
```

Once running:
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- Actuator health: http://localhost:8080/actuator/health
- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000 (admin/admin, Prometheus datasource pre-provisioned)

> The docker-compose stack and `api/Dockerfile` were authored but could not be executed in this
> environment (no local Docker daemon) — verify with `docker compose up` before relying on them.

## REST API (Phase 1)

| Method | Path | Notes |
|---|---|---|
| GET | `/strategies` | List registered strategies and whether each is active |
| POST | `/strategies/{id}/start` | Activate a strategy (calls `initialize()`) |
| POST | `/strategies/{id}/stop` | Deactivate a strategy (calls `shutdown()`) |
| GET | `/orders` | All orders known to the active broker |
| POST | `/papertrade` | Place a paper order: `{"symbol","side","orderType","quantity","limitPrice"}` |
| GET | `/positions` | Open positions |
| GET | `/portfolio` | Cash, positions, unrealized PnL snapshot |

`GET /analytics`, `POST /backtest`, `GET /scanner/results` from the original spec are not exposed
yet — their backing modules (analytics-service, backtesting, scanner-service) are Phase 2/3.

## Configuration

Key `application.yml` settings (see the file for the full list):

- `trading.market-data.holidays` — NSE holiday list. **Empty by default** — populate it from NSE's
  official yearly holiday circular; it's deliberately not hardcoded in Java since it changes every
  year.
- `trading.paper-trading.starting-cash-amount` — paper account starting balance (default 1,000,000).
- `trading.strategy-engine.watchlist` — static list of NSE symbols to evaluate (no scanner-service
  yet). `scheduler-enabled` defaults to `false` so a fresh checkout never evaluates strategies
  against unseeded market data.

## Testing

```bash
./gradlew build                 # unit tests + ArchUnit rules across every module
./gradlew :api:integrationTest  # Testcontainers: Flyway migration against a real MySQL - requires Docker
```

69 unit/architecture tests currently pass across all modules. The `integrationTest` source set
(Testcontainers + MySQL) is separate from `test`/`build`/`check` on purpose, since it needs a local
Docker daemon that isn't guaranteed to be available — it was authored but not executed in this
environment; run it yourself to confirm.

## Adding a new strategy

Implement `com.tradingos.strategyapi.TradingStrategy` in a new Gradle module that depends only on
`strategy-api` (which pulls in `common`), register it as a Spring `@Component`, and add it to the
`api` module's dependencies. `architecture-tests` will fail the build if the new module reaches
into `broker-api` or anything else it shouldn't.
