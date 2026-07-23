package com.tradingos.marketdata;

import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.enums.MarketState;
import java.util.List;

/**
 * The single facade the rest of the platform (strategy-engine, scanner, dashboard API) depends
 * on for market data — callers never talk to a {@code HistoricalDataProvider} or
 * {@code CandleCache} directly.
 */
public interface MarketDataService {

    Candle latestCandle(Instrument instrument, CandleInterval interval);

    List<Candle> historicalCandles(Instrument instrument, CandleInterval interval, int lookback);

    MarketState currentMarketState();
}
