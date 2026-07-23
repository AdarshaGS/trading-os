package com.tradingos.brokerintegrations.papertrading;

import com.tradingos.common.value.Money;
import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "trading.paper-trading")
public record PaperTradingProperties(BigDecimal startingCashAmount) {

    private static final BigDecimal DEFAULT_STARTING_CASH = BigDecimal.valueOf(1_000_000);

    public PaperTradingProperties {
        if (startingCashAmount == null) {
            startingCashAmount = DEFAULT_STARTING_CASH;
        }
    }

    public Money startingCash() {
        return new Money(startingCashAmount);
    }
}
