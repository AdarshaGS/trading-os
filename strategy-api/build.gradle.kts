description = "The TradingStrategy port every strategy plugin implements, and the StrategyContext it receives. Framework-agnostic: no Spring dependency, so a strategy implementation depends on nothing but this module and common."

dependencies {
    api(project(":common"))
}
