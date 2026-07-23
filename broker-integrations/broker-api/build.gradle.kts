description = "The Broker port every broker adapter (paper trading, and Zerodha in Phase 4) implements. Strategy modules never depend on this directly; only the execution engine and dashboard API do."

dependencies {
    api(project(":common"))
}
