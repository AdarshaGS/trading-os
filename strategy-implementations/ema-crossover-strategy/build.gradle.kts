description = "A real TradingStrategy plugin: enters long on a fast/slow EMA bullish crossover, exits on a bearish crossover. Depends only on strategy-api (which pulls in common) - proves the plugin architecture works without reaching into market-data or broker-api."

dependencies {
    implementation(project(":strategy-api"))
    implementation(libs.spring.boot.starter)
}
