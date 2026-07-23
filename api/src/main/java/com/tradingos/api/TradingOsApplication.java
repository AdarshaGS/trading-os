package com.tradingos.api;

import com.tradingos.common.MarketConstants;
import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * The composition root. Every other module ({@code common}, {@code strategy-api},
 * {@code market-data}, {@code broker-integrations}, {@code strategy-engine}) is a plain library
 * with no {@code main} of its own; this is the only module that assembles them into a running
 * application.
 *
 * <p>{@code scanBasePackages} widens the component scan to cover every sibling module package
 * (they live under {@code com.tradingos.*}, not nested under this class's own
 * {@code com.tradingos.api} package). Using this attribute instead of a separate
 * {@code @ComponentScan} avoids stacking two component-scan declarations on one class, which
 * confuses {@code @WebMvcTest}'s controller-filtering (it stops restricting the slice to just the
 * requested controller and eagerly instantiates every other controller in the scan instead).
 */
@SpringBootApplication(scanBasePackages = "com.tradingos")
public class TradingOsApplication {

    public static void main(String[] args) {
        SpringApplication.run(TradingOsApplication.class, args);
    }

    /**
     * The single {@link Clock} bean for the whole application, fixed to IST since every
     * trading-calendar and candle-timestamp computation is relative to NSE's timezone. Every
     * module depends on this bean rather than calling {@code Instant.now()} directly, so tests
     * can inject a fixed clock instead.
     */
    @Bean
    public Clock clock() {
        return Clock.system(MarketConstants.INDIA_ZONE);
    }
}
