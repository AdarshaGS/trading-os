description = "In-memory paper-trading Broker adapter. Simulates fills against the current market-data close price - no real orders ever leave this process."

dependencies {
    api(project(":broker-integrations:broker-api"))
    implementation(project(":market-data"))
    implementation(libs.spring.boot.starter)
}
