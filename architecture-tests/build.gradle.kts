description = "ArchUnit rules that enforce the module dependency graph as a build failure, not a code-review hope: strategies must never see broker-api, common/strategy-api must stay framework-agnostic, and every module may only depend inward per the hexagonal layering."

dependencies {
    testImplementation(project(":common"))
    testImplementation(project(":strategy-api"))
    testImplementation(project(":market-data"))
    testImplementation(project(":broker-integrations:broker-api"))
    testImplementation(project(":broker-integrations:paper-trading"))
    testImplementation(project(":strategy-engine"))
    testImplementation(project(":strategy-implementations:ema-crossover-strategy"))
    testImplementation(project(":api"))
}
