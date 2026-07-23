package com.tradingos.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** No local MySQL is required to run the test suite: DataSource/Flyway auto-configuration is excluded here and proven separately by the Testcontainers-backed integrationTest source set. */
@SpringBootTest(properties = {
        "spring.autoconfigure.exclude="
                + "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration"
})
class TradingOsApplicationTests {

    @Test
    void contextLoads() {
    }
}
