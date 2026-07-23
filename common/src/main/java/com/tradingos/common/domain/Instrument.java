package com.tradingos.common.domain;

import com.tradingos.common.enums.Exchange;
import com.tradingos.common.enums.MarketSegment;
import java.util.Objects;

/** A tradeable instrument. Scoped to NSE/BSE cash equities for now. */
public record Instrument(String symbol, Exchange exchange, MarketSegment segment) {

    public Instrument {
        Objects.requireNonNull(symbol, "symbol must not be null");
        Objects.requireNonNull(exchange, "exchange must not be null");
        Objects.requireNonNull(segment, "segment must not be null");
        if (symbol.isBlank()) {
            throw new IllegalArgumentException("symbol must not be blank");
        }
        symbol = symbol.trim().toUpperCase();
    }

    public static Instrument nseEquity(String symbol) {
        return new Instrument(symbol, Exchange.NSE, MarketSegment.EQUITY);
    }

    public static Instrument bseEquity(String symbol) {
        return new Instrument(symbol, Exchange.BSE, MarketSegment.EQUITY);
    }
}
