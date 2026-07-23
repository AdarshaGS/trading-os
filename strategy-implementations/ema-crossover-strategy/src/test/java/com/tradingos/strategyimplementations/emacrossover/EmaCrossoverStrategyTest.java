package com.tradingos.strategyimplementations.emacrossover;

import static org.assertj.core.api.Assertions.assertThat;

import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.domain.Position;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.enums.MarketState;
import com.tradingos.common.enums.ProductType;
import com.tradingos.common.enums.SignalAction;
import com.tradingos.common.value.Money;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import com.tradingos.strategyapi.AccountSnapshot;
import com.tradingos.strategyapi.RiskSnapshot;
import com.tradingos.strategyapi.StrategyContext;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class EmaCrossoverStrategyTest {

    private static final Instrument RELIANCE = Instrument.nseEquity("RELIANCE");
    private static final Instant NOW = Instant.parse("2026-07-22T10:00:00Z");
    private static final EmaCrossoverProperties PROPERTIES = new EmaCrossoverProperties(3, 5, 3.0, 6.0);

    private final EmaCrossoverStrategy strategy = new EmaCrossoverStrategy(PROPERTIES);

    @Test
    void holdsWhenNotEnoughHistory() {
        StrategyContext context = context(List.of(100.0, 101.0), List.of());

        var signal = strategy.evaluate(context);

        assertThat(signal.action()).isEqualTo(SignalAction.HOLD);
        assertThat(signal.reason()).contains("need");
    }

    @Test
    void entersLongOnABullishCrossoverWithNoExistingPosition() {
        // A decline (fast EMA tracks below slow EMA) then a sharp final spike flips fast above slow.
        List<Double> closes = List.of(100.0, 95.0, 90.0, 85.0, 80.0, 75.0, 70.0, 65.0, 60.0, 58.0, 150.0);
        StrategyContext context = context(closes, List.of());

        var signal = strategy.evaluate(context);

        assertThat(signal.action()).isEqualTo(SignalAction.ENTER_LONG);
        assertThat(signal.instrument()).isEqualTo(RELIANCE);
        assertThat(signal.suggestedStopLoss()).isNotNull();
        assertThat(signal.suggestedTarget()).isNotNull();
        assertThat(signal.suggestedStopLoss().compareTo(signal.suggestedTarget())).isLessThan(0);
    }

    @Test
    void doesNotEnterAgainOnABullishCrossoverWhenAlreadyHolding() {
        List<Double> closes = List.of(100.0, 95.0, 90.0, 85.0, 80.0, 75.0, 70.0, 65.0, 60.0, 58.0, 150.0);
        Position existing = new Position(RELIANCE, ProductType.CNC, Quantity.of(10), Price.of(90.0), NOW);
        StrategyContext context = context(closes, List.of(existing));

        var signal = strategy.evaluate(context);

        assertThat(signal.action()).isEqualTo(SignalAction.HOLD);
    }

    @Test
    void exitsLongOnABearishCrossoverWhileHolding() {
        // A rise (fast EMA tracks above slow EMA) then a sharp final crash flips fast below slow.
        List<Double> closes = List.of(50.0, 55.0, 60.0, 65.0, 70.0, 75.0, 80.0, 85.0, 90.0, 92.0, 10.0);
        Position existing = new Position(RELIANCE, ProductType.CNC, Quantity.of(10), Price.of(70.0), NOW);
        StrategyContext context = context(closes, List.of(existing));

        var signal = strategy.evaluate(context);

        assertThat(signal.action()).isEqualTo(SignalAction.EXIT_LONG);
    }

    @Test
    void holdsWhenThereIsNoCrossover() {
        List<Double> closes = List.of(100.0, 101.0, 102.0, 103.0, 104.0, 105.0, 106.0, 107.0, 108.0, 109.0, 110.0);
        StrategyContext context = context(closes, List.of());

        var signal = strategy.evaluate(context);

        assertThat(signal.action()).isEqualTo(SignalAction.HOLD);
    }

    private static StrategyContext context(List<Double> closes, List<Position> positions) {
        List<Candle> historical = new java.util.ArrayList<>();
        for (int i = 0; i < closes.size() - 1; i++) {
            historical.add(candle(closes.get(i), NOW.minusSeconds((long) (closes.size() - i) * 86_400)));
        }
        Candle latest = candle(closes.get(closes.size() - 1), NOW);

        return new StrategyContext(
                RELIANCE,
                latest,
                historical,
                List.of(),
                positions,
                List.of(),
                new AccountSnapshot(Money.of(100_000.0), Money.of(100_000.0), NOW),
                new RiskSnapshot(Money.ZERO, Money.ZERO, positions.size()),
                MarketState.OPEN,
                NOW);
    }

    private static Candle candle(double close, Instant openTime) {
        Price price = Price.of(close);
        return new Candle(RELIANCE, CandleInterval.ONE_DAY, openTime, price, price, price, price, Quantity.of(1000));
    }
}
