description = "Historical/live market data ports, candle aggregation, caching, replay, and the NSE trading-calendar service."

dependencies {
    api(project(":common"))
    implementation(libs.spring.boot.starter)
    implementation(libs.spring.web)
    implementation(libs.jackson.databind)
}
