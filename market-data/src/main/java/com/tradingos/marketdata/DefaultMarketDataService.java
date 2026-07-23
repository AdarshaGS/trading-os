package com.tradingos.marketdata;

import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.enums.MarketState;
import com.tradingos.marketdata.cache.CandleCache;
import com.tradingos.marketdata.calendar.TradingCalendar;
import com.tradingos.marketdata.provider.HistoricalDataProvider;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

@Service
public class DefaultMarketDataService implements MarketDataService {

    private final HistoricalDataProvider historicalDataProvider;
    private final CandleCache candleCache;
    private final TradingCalendar tradingCalendar;
    private final Clock clock;

    public DefaultMarketDataService(
            HistoricalDataProvider historicalDataProvider,
            CandleCache candleCache,
            TradingCalendar tradingCalendar,
            Clock clock) {
        this.historicalDataProvider = historicalDataProvider;
        this.candleCache = candleCache;
        this.tradingCalendar = tradingCalendar;
        this.clock = clock;
    }

    @Override
    public Candle latestCandle(Instrument instrument, CandleInterval interval) {
        return candleCache.getLatest(instrument, interval)
                .orElseGet(() -> refreshAndReturnLatest(instrument, interval));
    }

    @Override
    public List<Candle> historicalCandles(Instrument instrument, CandleInterval interval, int lookback) {
        List<Candle> cached = candleCache.getRecent(instrument, interval, lookback);
        if (cached.size() >= lookback) {
            return cached;
        }
        Instant to = clock.instant();
        Instant from = to.minus(interval.duration().multipliedBy(Math.max(lookback, 1) * 3L));
        List<Candle> fetched = historicalDataProvider.fetchCandles(instrument, interval, from, to);
        fetched.forEach(candle -> candleCache.put(instrument, interval, candle));
        return candleCache.getRecent(instrument, interval, lookback);
    }

    @Override
    public MarketState currentMarketState() {
        return tradingCalendar.currentState(clock.instant());
    }

    private Candle refreshAndReturnLatest(Instrument instrument, CandleInterval interval) {
        return historicalCandles(instrument, interval, 1).stream()
                .reduce((first, second) -> second)
                .orElseThrow(() -> new NoSuchElementException(
                        "No candles available for %s @ %s".formatted(instrument, interval)));
    }
}
