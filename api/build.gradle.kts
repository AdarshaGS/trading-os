plugins {
    id("org.springframework.boot")
}

description = "The composition root: a runnable Spring Boot app wiring every module together, exposing the REST dashboard API, OpenAPI docs, Actuator health/metrics, and Flyway-managed MySQL migrations."

// Spring Boot disables the plain `jar` task by default in favor of the executable bootJar.
// architecture-tests needs the plain jar (just the compiled classes) as a normal project dependency.
tasks.jar {
    enabled = true
}

// Fixed name so the Dockerfile's COPY step doesn't need to know the project version.
tasks.bootJar {
    archiveFileName.set("app.jar")
}

sourceSets {
    create("integrationTest") {
        java.srcDir("src/integrationTest/java")
        resources.srcDir("src/integrationTest/resources")
        compileClasspath += sourceSets.main.get().output + sourceSets.test.get().output
        runtimeClasspath += sourceSets.main.get().output + sourceSets.test.get().output
    }
}

val integrationTestImplementation by configurations.getting {
    extendsFrom(configurations.testImplementation.get())
}
configurations["integrationTestRuntimeOnly"].extendsFrom(configurations.testRuntimeOnly.get())

dependencies {
    implementation(project(":common"))
    implementation(project(":strategy-api"))
    implementation(project(":market-data"))
    implementation(project(":broker-integrations:broker-api"))
    implementation(project(":broker-integrations:paper-trading"))
    implementation(project(":strategy-engine"))
    implementation(project(":strategy-implementations:ema-crossover-strategy"))

    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.micrometer.registry.prometheus)
    implementation(libs.springdoc.openapi)
    implementation(libs.spring.boot.starter.jdbc)
    implementation(libs.flyway.core)
    implementation(libs.flyway.mysql)
    runtimeOnly(libs.mysql.connector)

    integrationTestImplementation(libs.testcontainers.mysql)
    integrationTestImplementation(libs.testcontainers.junit.jupiter)
    integrationTestImplementation(libs.flyway.core)
    integrationTestImplementation(libs.flyway.mysql)
    integrationTestImplementation(libs.mysql.connector)
}

tasks.register<Test>("integrationTest") {
    description = "Testcontainers-backed integration tests (requires a local Docker daemon). Not part of build/test/check."
    group = "verification"
    testClassesDirs = sourceSets["integrationTest"].output.classesDirs
    classpath = sourceSets["integrationTest"].runtimeClasspath
    useJUnitPlatform()
}
