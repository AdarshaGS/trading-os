package com.tradingos.marketdata.provider;

import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.enums.CandleInterval;
import java.time.Instant;
import java.util.List;

/**
 * Port for fetching historical candles. Implementations plug in per data source (Zerodha's
 * historical API is a Phase 4 concern); {@code InMemoryHistoricalDataProvider} is the Phase 1
 * default so paper trading and strategy development work without live broker credentials.
 */
public interface HistoricalDataProvider {

    List<Candle> fetchCandles(Instrument instrument, CandleInterval interval, Instant from, Instant to);
}
