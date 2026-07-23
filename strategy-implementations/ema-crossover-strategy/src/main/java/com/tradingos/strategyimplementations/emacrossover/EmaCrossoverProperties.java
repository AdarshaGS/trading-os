package com.tradingos.strategyimplementations.emacrossover;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "trading.strategy.ema-crossover")
public record EmaCrossoverProperties(int shortPeriod, int longPeriod, double stopLossPercent, double targetPercent) {

    public EmaCrossoverProperties {
        if (shortPeriod <= 0) {
            shortPeriod = 9;
        }
        if (longPeriod <= 0) {
            longPeriod = 21;
        }
        if (shortPeriod >= longPeriod) {
            throw new IllegalArgumentException(
                    "shortPeriod (%d) must be less than longPeriod (%d)".formatted(shortPeriod, longPeriod));
        }
        if (stopLossPercent <= 0) {
            stopLossPercent = 3.0;
        }
        if (targetPercent <= 0) {
            targetPercent = 6.0;
        }
    }
}
