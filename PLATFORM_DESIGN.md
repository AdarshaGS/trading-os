# Trading Platform — Design Reference

This document is the persistent reference spec for this project. It combines the original
product/architecture prompt with an architect's review and a set of clarified scope decisions.
It exists so future work sessions don't need the original prompt re-pasted — read this file first.

---

## 1. Overview

A local, single-user, no-auth Java/Spring Boot trading platform for **Indian equities (NSE/BSE)
via Zerodha only**, focused on **swing trading and delivery (CNC) trading — no F&O, no intraday**.
Built as a Gradle multi-module modular monolith following Clean/Hexagonal architecture, so new
strategies can be plugged in without touching the core system. All prices, quantities, and PnL use
`BigDecimal` with explicit per-instrument scale. Runs entirely on the user's own machine via
docker-compose (MySQL, Redis, Kafka, Prometheus, Grafana) — nothing here is designed as a hosted,
multi-tenant, or internet-facing service.

---

## 2. Original Specification

> The section below is the original product prompt, preserved as the long-term architectural
> vision. **Per the Decisions Log (Section 4), the following parts of it are currently
> out of scope and not being built:** the entire Security section (JWT Authentication, Role
> Based Access, API Keys, Secrets Management — this app has no auth at all), the Binance and
> Interactive Brokers broker integrations, and anything F&O/intraday-related (Options Engine,
> Futures Engine are listed under Future Extensibility and stay purely aspirational). Everything
> else below still applies, scoped down to Zerodha/NSE and swing/delivery trading.

### Prompt: Design and Build a Production-Grade Java Trading Platform

You are a Senior Software Architect with expertise in Java, Spring Boot, distributed systems, quantitative trading platforms, and clean architecture.

Your task is to design and implement a production-grade algorithmic trading platform using modern software engineering principles.

This is NOT a demo project.

The objective is to build a scalable platform that can run multiple trading strategies, integrate with multiple brokers, perform backtesting, paper trading, live trading, risk management, analytics, and monitoring.

The project should be designed so that new strategies, brokers, and market data providers can be added without changing the core system.

#### Technology Stack

Use the following stack:

* Java 17
* Spring Boot 3.x
* Gradle Multi-Module Project
* Mysql
* Redis
* Kafka (preferred) or RabbitMQ
* Spring Data JPA
* Hibernate
* Flyway
* Spring Scheduler / Quartz
* Micrometer
* Prometheus
* Grafana
* Logback
* OpenAPI (Swagger)
* Docker
* Testcontainers
* JUnit 5
* Mockito

The architecture should be cloud-ready and container-friendly.

#### Architecture

Build this as a Gradle Multi-Module Modular Monolith.

The modules should be independent and loosely coupled.

Each module should expose interfaces instead of directly depending on implementations.

Follow:

* Clean Architecture
* SOLID Principles
* Domain Driven Design where appropriate
* Hexagonal Architecture (Ports & Adapters)
* Event Driven Architecture where useful
* Dependency Injection
* Interface-based programming
* Immutable DTOs
* Constructor Injection
* Proper package separation

Avoid tight coupling.

#### Project Structure

Design the project similar to:

trading-platform/

* common
* strategy-api
* strategy-engine
* strategy-implementations
    * ema-strategy
    * breakout-strategy
    * vwap-strategy
    * price-action-strategy
* market-data
* broker-integrations
    * paper-trading
    * zerodha
    * binance
    * interactive-brokers
* execution-engine
* risk-engine
* portfolio-service
* analytics-service
* journal-service
* scanner-service
* notification-service
* scheduler
* api
* dashboard

#### Common Module

Contains reusable objects only.

Examples:

* Candle
* Tick
* Trade
* Order
* Position
* Portfolio
* Indicator
* StrategySignal
* StrategyDecision
* Enums
* Constants
* Utilities
* DTOs

Business logic should not exist inside the common module.

#### Strategy API

Create a common interface that every strategy must implement.

Example:

TradingStrategy

Methods:

* evaluate()
* initialize()
* shutdown()
* getMetadata()

Every strategy must be a plug-in.

The strategy engine should never know the concrete implementation.

#### Strategy Engine

Responsibilities:

* Load active strategies
* Execute strategies
* Receive market events
* Pass StrategyContext
* Collect trading signals
* Publish events

Strategies should never place orders directly.

They only return decisions.

#### Strategy Context

Design a StrategyContext object containing:

* Latest Candle
* Historical Candles
* Indicators
* Current Positions
* Open Orders
* Risk Information
* Account Information
* Market State
* Session Information

Strategies receive only this context.

#### Market Data Module

Responsibilities:

* Historical candles
* Live WebSocket data
* Tick aggregation
* OHLC generation
* Data validation
* Cache
* Replay support
* Historical download

Support multiple providers.

Create interfaces for providers.

#### Scanner Module

Responsible for:

* Watchlist scanning
* Indicator calculation
* Pattern detection
* Candidate generation
* Ranking opportunities

Scanner should not execute trades.

#### Broker Integration

Create a Broker interface.

Implement:

Paper Trading

Zerodha

Binance

Interactive Brokers

Methods:

* placeOrder()
* modifyOrder()
* cancelOrder()
* getOrders()
* getPositions()
* getBalance()

Strategy modules should never depend on broker SDKs.

#### Execution Engine

Responsibilities:

Receive strategy signal

↓

Validate signal

↓

Check Risk Engine

↓

Position sizing

↓

Broker Adapter

↓

Order confirmation

↓

Journal

↓

Notification

Execution Engine is responsible only for execution.

#### Risk Engine

Implement:

Daily loss limit

Weekly loss

Maximum drawdown

Position sizing

Maximum exposure

Maximum trades

Maximum concurrent positions

Risk per trade

Risk Reward validation

Circuit breaker

Kill switch

Reject invalid trades.

#### Portfolio Module

Track:

Cash

Open positions

Closed positions

PnL

Daily PnL

Realized PnL

Unrealized PnL

Portfolio allocation

Exposure

#### Journal Module

Automatically record:

Trade

Reason

Strategy

Risk

Exit

PnL

Screenshots (future support)

Notes

Emotion tag

#### Analytics Module

Compute:

Win Rate

Loss Rate

Average Win

Average Loss

Profit Factor

Expectancy

Maximum Drawdown

Sharpe Ratio

Sortino Ratio

Average Holding Time

Strategy Performance

Monthly Reports

Daily Reports

Heat Maps

#### Notification Module

Support:

Telegram

Discord

Slack

Email

Webhook

SMS (future)

Notifications should be event-driven.

#### Scheduler

Use Spring Scheduler or Quartz.

Jobs:

Market Data Download

Scanner

Strategy Evaluation

Daily Reports

Cleanup

Health Checks

Backup

#### Event Driven Design

Create domain events.

Examples:

MarketDataReceived

SignalGenerated

OrderPlaced

OrderFilled

PositionClosed

TradeCompleted

RiskViolation

NotificationRequested

Avoid synchronous coupling where possible.

#### Database Design

Use MYSQL.

Create proper entities for:

Orders

Trades

Positions

Strategies

Portfolio

Accounts

Market Data Metadata

Journal

Backtests

Risk Logs

Audit Logs

Use Flyway for migrations.

#### API Layer

Expose REST APIs.

Examples:

GET /strategies

POST /strategies/start

POST /strategies/stop

GET /orders

GET /positions

GET /portfolio

GET /analytics

POST /backtest

POST /papertrade

GET /scanner/results

#### Dashboard

Prepare backend APIs for a future web dashboard.

Dashboard should display:

Portfolio

Open Positions

Orders

PnL

Analytics

Risk

Strategies

Market Status

Scanner Results

Notifications

#### Logging

Implement structured logging.

Include:

Correlation IDs

Request IDs

Trade IDs

Strategy IDs

Avoid excessive logging.

Support log aggregation.

#### Monitoring

Integrate:

Micrometer

Prometheus

Grafana

Expose health endpoints.

Expose JVM metrics.

Expose strategy metrics.

#### Security

Implement:

JWT Authentication

Role Based Access

Admin

Trader

Read Only

API Keys

Secure Secrets Management

#### Testing

Write:

Unit Tests

Integration Tests

Repository Tests

Service Tests

API Tests

Use:

JUnit 5

Mockito

Testcontainers

Target at least 80% test coverage for core modules.

#### Future Extensibility

Design the architecture so future modules can be added without modifying existing modules.

Future modules:

Machine Learning Signals

AI Assistant

Market Sentiment

News Analysis

Options Engine

Futures Engine

Crypto Engine

Multi-Exchange Arbitrage

Copy Trading

Strategy Marketplace

#### Development Phases

Phase 1

Project Setup

Common Module

Market Data

Paper Trading

Strategy API

Basic Dashboard APIs

Phase 2

Execution Engine

Risk Engine

Portfolio

Journal

Scanner

Analytics

Phase 3

Backtesting

Optimization

Historical Replay

Walk Forward Testing

Phase 4

Live Brokers

Notifications

Monitoring

Production Deployment

High Availability

#### Coding Standards

Use:

Meaningful package names

Java Records where appropriate

Builder Pattern where useful

Factory Pattern

Strategy Pattern

Observer Pattern

Adapter Pattern

Dependency Injection

Avoid God Classes

Avoid Static State

Avoid Circular Dependencies

Keep modules highly cohesive and loosely coupled.

#### Deliverables

Generate the project incrementally.

For each module provide:

1. Folder structure
2. Package structure
3. Class diagram
4. Entity diagram
5. Interfaces
6. Implementations
7. Configuration
8. Unit Tests
9. Integration Tests
10. Sample APIs
11. Database schema
12. Gradle configuration
13. Docker configuration
14. README documentation

Do not skip architecture.

Always explain why a design decision is made before writing code.

Generate production-quality code with proper documentation, comments where appropriate, error handling, validation, logging, testing, and extensibility.

The output should resemble a real enterprise trading platform used in professional environments rather than a tutorial or proof of concept.

---

## 3. Architect's Additions

Beyond what the original spec already covers, these are the gaps worth closing for a system that's
actually going to place real orders with real money — even at swing/delivery pace, not intraday:

1. **Order state machine, not a status enum.** *(execution-engine, Phase 2)*
   Explicit states (`NEW → PENDING → PARTIALLY_FILLED → FILLED / CANCELLED / REJECTED / EXPIRED`)
   with legal-transition enforcement, so a stray broker callback can't silently corrupt order state.

2. **Idempotent order placement.** *(execution-engine, broker-integrations, Phase 2)*
   Every order gets a client-generated idempotency key before it reaches the Zerodha adapter, so a
   retry after a timeout/network drop can't double-fill. This is the single most common way real
   trading systems lose money.

3. **Reconciliation service.** *(portfolio-service, broker-integrations, Phase 2)*
   A scheduled job that diffs Zerodha's actual positions/orders/balance against internal DB state
   and raises a `RiskViolation`/notification on drift. Non-negotiable once real capital is involved —
   internal and broker state *will* diverge (missed partial fills, manual intervention in the
   Zerodha app/Kite web console, corporate actions, etc).

4. **Transactional outbox for Kafka publishing.** *(common/execution-engine, Phase 2)*
   Since state changes are written to MySQL *and* published as events, a naive "save then publish"
   has a dual-write problem (crash between the two loses the event). Write the event row in the
   same DB transaction as the state change; a relay process publishes to Kafka from that table.

5. **Kill switch must survive restarts.** *(risk-engine, Phase 2)*
   Store kill-switch/circuit-breaker state in Redis or MySQL, not just an in-memory flag — a crash
   and restart shouldn't silently re-enable trading that was killed for a reason.

6. **BigDecimal + explicit scale per instrument, wrapped in value objects.** *(common, Phase 1)*
   Small immutable types (`Price`, `Quantity`, `Money`) rather than raw `BigDecimal` passed around,
   so the "2 decimal places for INR equities" rule is enforced at the type level, not by convention.

7. **Market/trading-calendar service.** *(market-data, Phase 1)*
   NSE holidays, session windows (pre-open, normal, closing), and "is the market open right now"
   logic belongs in one place — the scheduler and scanner both depend on it, and swing-trading EOD
   jobs need to skip holidays correctly.

8. **ArchUnit tests to enforce module boundaries.** *(new `architecture-tests` module, Phase 1)*
   The spec repeatedly says "strategies must never call broker SDKs directly" — that's a rule that
   rots without enforcement. A handful of ArchUnit tests make violations a build failure, not a
   code-review hope.

9. **Broker contract tests via WireMock.** *(broker-integrations/zerodha, Phase 2)*
   A test suite that stubs Zerodha's actual HTTP/WebSocket contract, so API changes on their side
   are caught in CI without hitting live endpoints or spending API quota.

10. **Distributed tracing (OpenTelemetry), on top of Micrometer/Prometheus.** *(cross-cutting, Phase 4)*
    Micrometer covers metrics; a signal's journey from `SignalGenerated` → risk check → order → fill
    is a trace, and that's what actually helps debug why a particular order didn't fire.

11. **Strategy versioning tied to backtest reproducibility.** *(strategy-engine, journal-service, Phase 3)*
    Every strategy run (backtest or live) records the exact strategy code version + parameter set
    used, so a backtest result is reproducible months later and live/backtest divergence can be
    attributed to a specific change.

12. **Local dev stack via docker-compose.** *(project root, Phase 1)*
    MySQL + Redis + Kafka + Prometheus + Grafana + seed data as one `docker-compose.yml` — this is
    the actual "definition of done" for Phase 1, since the whole platform runs locally with no
    cloud dependency at all.

13. **Resilience4j circuit breakers on all broker/market-data calls.** *(broker-integrations, market-data, Phase 2)*
    Zerodha's REST API and WebSocket feed go down or rate-limit; explicit circuit-breaker +
    retry/backoff policies belong on every outbound call, not bare try/catch.

14. **Corporate action handling for delivery holdings.** *(portfolio-service, Phase 2)*
    Since positions are held for days/weeks (not closed same-day), stock splits, bonus issues, and
    dividends will land on open positions and must adjust quantity/average price correctly. This is
    a non-issue for intraday trading but a real correctness gap for swing/delivery, and easy to miss
    if it isn't designed in from the start.

---

## 4. Decisions Log

| # | Decision | Reasoning |
|---|----------|-----------|
| 1 | **No authentication.** No JWT, no login, no RBAC, no API keys. | Runs locally, single user, own machine — not a hosted service. The original spec's Security section is out of scope entirely; broker credentials live in local config (`application.yml`/`.env`), not a secrets manager. |
| 2 | **Zerodha / NSE-BSE only.** No Binance, no Interactive Brokers, no generic multi-broker abstraction built ahead of need. | Only one broker and one market are actually being used. Building generic interfaces for hypothetical future brokers now would be speculative complexity; the `Broker` interface still exists (per the original spec) but is designed to fit Zerodha well, not to anticipate others. |
| 3 | **Swing trading and delivery (CNC) only. No F&O, no intraday.** | Positions held for days/weeks, not closed same-day. No options/futures engine, no MIS/intraday order types, no per-second latency budget. Market data needs are daily/hourly candles and EOD scans, not a tick-level feed on the critical path. Options/Futures/Crypto engines stay listed under Future Extensibility but are not being designed for now. |
| 4 | **BigDecimal everywhere**, with per-instrument scale, for all prices/quantities/PnL. | Financial correctness — `double` rounding errors are unacceptable in a system placing real orders. Not raw fixed-point longs either, to keep the code readable at swing-trading (not HFT) latency requirements. |

---

## 5. Status

**Phase 1 implemented** (project setup, common module, market data, paper trading, strategy API,
strategy engine, basic dashboard APIs, ArchUnit boundary enforcement, docker-compose local stack).
See [README.md](README.md) for how to run it and what's covered. Phase 2 (execution engine, risk
engine, portfolio-service, journal, scanner, analytics) has not been started.
