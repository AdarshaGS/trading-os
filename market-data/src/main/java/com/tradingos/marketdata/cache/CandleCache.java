package com.tradingos.marketdata.cache;

import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.enums.CandleInterval;
import java.util.List;
import java.util.Optional;

/**
 * Recent-candle cache, keyed by instrument+interval. In-memory for a single local instance
 * (Phase 1); a Redis-backed implementation is a drop-in replacement if this ever runs as more
 * than one process.
 */
public interface CandleCache {

    void put(Instrument instrument, CandleInterval interval, Candle candle);

    Optional<Candle> getLatest(Instrument instrument, CandleInterval interval);

    List<Candle> getRecent(Instrument instrument, CandleInterval interval, int count);
}
