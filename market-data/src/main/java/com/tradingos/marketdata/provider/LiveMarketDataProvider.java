package com.tradingos.marketdata.provider;

import com.tradingos.common.domain.Instrument;

/**
 * Port for a live tick feed. The real Zerodha WebSocket adapter is Phase 4 (Live Brokers); no
 * live provider is required for paper trading, so no default implementation ships in Phase 1.
 */
public interface LiveMarketDataProvider {

    void subscribe(Instrument instrument, TickListener listener);

    void unsubscribe(Instrument instrument);
}
