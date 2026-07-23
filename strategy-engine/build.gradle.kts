description = "Loads TradingStrategy plugins as Spring beans, builds their StrategyContext from market-data and the active Broker, and evaluates them on demand or on a schedule. Strategies are never called by anything outside this module, and never place orders themselves."

dependencies {
    api(project(":strategy-api"))
    implementation(project(":market-data"))
    implementation(project(":broker-integrations:broker-api"))
    implementation(libs.spring.boot.starter)
}
