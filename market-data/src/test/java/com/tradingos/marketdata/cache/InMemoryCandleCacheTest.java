package com.tradingos.marketdata.cache;

import static org.assertj.core.api.Assertions.assertThat;

import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class InMemoryCandleCacheTest {

    private static final Instrument RELIANCE = Instrument.nseEquity("RELIANCE");

    @Test
    void evictsOldestCandleOnceCapacityIsExceeded() {
        InMemoryCandleCache cache = new InMemoryCandleCache(2);

        cache.put(RELIANCE, CandleInterval.ONE_DAY, candle(1));
        cache.put(RELIANCE, CandleInterval.ONE_DAY, candle(2));
        cache.put(RELIANCE, CandleInterval.ONE_DAY, candle(3));

        assertThat(cache.getRecent(RELIANCE, CandleInterval.ONE_DAY, 10))
                .extracting(Candle::openTime)
                .containsExactly(Instant.ofEpochSecond(2), Instant.ofEpochSecond(3));
    }

    @Test
    void getLatestReturnsTheMostRecentlyPutCandle() {
        InMemoryCandleCache cache = new InMemoryCandleCache(5);
        cache.put(RELIANCE, CandleInterval.ONE_DAY, candle(1));
        cache.put(RELIANCE, CandleInterval.ONE_DAY, candle(2));

        assertThat(cache.getLatest(RELIANCE, CandleInterval.ONE_DAY))
                .contains(candle(2));
    }

    @Test
    void getLatestIsEmptyWhenNothingCached() {
        InMemoryCandleCache cache = new InMemoryCandleCache(5);

        assertThat(cache.getLatest(RELIANCE, CandleInterval.ONE_DAY)).isEmpty();
    }

    private static Candle candle(long epochSecond) {
        return new Candle(
                RELIANCE, CandleInterval.ONE_DAY, Instant.ofEpochSecond(epochSecond),
                Price.of(100.0), Price.of(105.0), Price.of(99.0), Price.of(102.0), Quantity.of(1000));
    }
}
