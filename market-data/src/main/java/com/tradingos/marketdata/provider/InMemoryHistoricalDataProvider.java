package com.tradingos.marketdata.provider;

import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.enums.CandleInterval;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Phase 1 default {@link HistoricalDataProvider}: an in-memory store you seed with candles
 * (loaded from a CSV, a test fixture, or manually) rather than a real broker API. Swap in a
 * Zerodha-backed implementation in Phase 4 without changing any caller of this port.
 */
public class InMemoryHistoricalDataProvider implements HistoricalDataProvider {

    private final Map<Instrument, List<Candle>> candlesByInstrument = new ConcurrentHashMap<>();

    public void seed(Instrument instrument, List<Candle> candles) {
        List<Candle> sorted = new ArrayList<>(candles);
        sorted.sort(Comparator.comparing(Candle::openTime));
        candlesByInstrument.put(instrument, List.copyOf(sorted));
    }

    @Override
    public List<Candle> fetchCandles(Instrument instrument, CandleInterval interval, Instant from, Instant to) {
        return candlesByInstrument.getOrDefault(instrument, List.of()).stream()
                .filter(candle -> candle.interval() == interval)
                .filter(candle -> !candle.openTime().isBefore(from) && !candle.openTime().isAfter(to))
                .toList();
    }
}
