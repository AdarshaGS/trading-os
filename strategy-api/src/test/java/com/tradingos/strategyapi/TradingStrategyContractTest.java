package com.tradingos.strategyapi;

import static org.assertj.core.api.Assertions.assertThat;

import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.domain.StrategySignal;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.enums.MarketState;
import com.tradingos.common.value.Money;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Verifies a minimal plugin can implement TradingStrategy using only strategy-api + common. */
class TradingStrategyContractTest {

    private static final Instrument RELIANCE = Instrument.nseEquity("RELIANCE");
    private static final Instant NOW = Instant.parse("2026-07-21T05:00:00Z");

    @Test
    void aPluginCanImplementTheFullLifecycle() {
        TradingStrategy strategy = new AlwaysHoldStrategy();

        strategy.initialize();
        StrategySignal signal = strategy.evaluate(context());
        strategy.shutdown();

        assertThat(signal.action().name()).isEqualTo("HOLD");
        assertThat(strategy.getMetadata().id()).isEqualTo("always-hold");
    }

    private StrategyContext context() {
        Candle candle = new Candle(
                RELIANCE, CandleInterval.ONE_DAY, NOW, Price.of(100.0), Price.of(105.0), Price.of(99.0),
                Price.of(102.0), Quantity.of(10_000));
        return new StrategyContext(
                RELIANCE, candle, List.of(candle), List.of(), List.of(), List.of(),
                new AccountSnapshot(Money.of(100_000.0), Money.of(100_000.0), NOW),
                new RiskSnapshot(Money.ZERO, Money.ZERO, 0),
                MarketState.OPEN,
                NOW);
    }

    private static final class AlwaysHoldStrategy implements TradingStrategy {

        @Override
        public void initialize() {
        }

        @Override
        public StrategySignal evaluate(StrategyContext context) {
            return StrategySignal.hold(
                    getMetadata().id(), context.instrument(), "test double always holds", context.asOf());
        }

        @Override
        public void shutdown() {
        }

        @Override
        public StrategyMetadata getMetadata() {
            return new StrategyMetadata("always-hold", "Always Hold", "0.1.0", "Test double that never trades");
        }
    }
}
