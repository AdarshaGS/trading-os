package com.tradingos.marketdata.aggregation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tradingos.common.domain.Instrument;
import com.tradingos.common.domain.Tick;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class CandleAggregatorTest {

    private static final Instrument RELIANCE = Instrument.nseEquity("RELIANCE");
    private static final Instant OPEN_TIME = Instant.parse("2026-07-21T03:45:00Z");
    private final CandleAggregator aggregator = new CandleAggregator();

    @Test
    void aggregatesOpenHighLowCloseVolumeFromTicks() {
        List<Tick> ticks = List.of(
                tick(100.0, 10),
                tick(105.0, 5),
                tick(98.0, 20),
                tick(102.0, 15));

        var candle = aggregator.aggregate(RELIANCE, CandleInterval.FIVE_MINUTE, OPEN_TIME, ticks);

        assertThat(candle.open()).isEqualTo(Price.of(100.0));
        assertThat(candle.high()).isEqualTo(Price.of(105.0));
        assertThat(candle.low()).isEqualTo(Price.of(98.0));
        assertThat(candle.close()).isEqualTo(Price.of(102.0));
        assertThat(candle.volume()).isEqualTo(Quantity.of(50));
    }

    @Test
    void rejectsEmptyTickList() {
        assertThatThrownBy(() -> aggregator.aggregate(RELIANCE, CandleInterval.FIVE_MINUTE, OPEN_TIME, List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static Tick tick(double price, long quantity) {
        return new Tick(RELIANCE, OPEN_TIME, Price.of(price), Quantity.of(quantity));
    }
}
