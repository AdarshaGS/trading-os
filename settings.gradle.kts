rootProject.name = "trading-os"

include(
    "common",
    "architecture-tests",
    "strategy-api",
    "market-data",
    "broker-integrations:broker-api",
    "broker-integrations:paper-trading",
    "strategy-engine",
    "strategy-implementations:ema-crossover-strategy",
    "api",
)
