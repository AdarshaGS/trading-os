package com.tradingos.marketdata.cache;

import com.tradingos.common.domain.Instrument;
import com.tradingos.common.enums.CandleInterval;

record CacheKey(Instrument instrument, CandleInterval interval) {
}
