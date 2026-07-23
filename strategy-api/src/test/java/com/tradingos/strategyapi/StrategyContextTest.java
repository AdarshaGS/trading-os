package com.tradingos.strategyapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.enums.MarketState;
import com.tradingos.common.value.Money;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class StrategyContextTest {

    private static final Instrument RELIANCE = Instrument.nseEquity("RELIANCE");
    private static final Instant NOW = Instant.parse("2026-07-21T05:00:00Z");

    @Test
    void defensivelyCopiesMutableListsSoCallerMutationDoesNotLeak() {
        List<Candle> historical = new ArrayList<>();
        historical.add(candle());

        StrategyContext context = new StrategyContext(
                RELIANCE, candle(), historical, List.of(), List.of(), List.of(),
                new AccountSnapshot(Money.ZERO, Money.ZERO, NOW),
                new RiskSnapshot(Money.ZERO, Money.ZERO, 0),
                MarketState.OPEN,
                NOW);

        historical.add(candle());

        assertThat(context.historicalCandles()).hasSize(1);
        assertThatThrownBy(() -> context.historicalCandles().add(candle()))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    private static Candle candle() {
        return new Candle(
                RELIANCE, CandleInterval.ONE_DAY, NOW, Price.of(100.0), Price.of(105.0), Price.of(99.0),
                Price.of(102.0), Quantity.of(10_000));
    }
}
