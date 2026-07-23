package com.tradingos.common.enums;

/** Current state of the NSE/BSE trading session, as computed by the market-data calendar service. */
public enum MarketState {
    PRE_OPEN,
    OPEN,
    CLOSED,
    HOLIDAY
}
