package com.tradingos.common;

import java.time.ZoneId;

/** Shared constants for the NSE/BSE market this platform trades on. */
public final class MarketConstants {

    public static final ZoneId INDIA_ZONE = ZoneId.of("Asia/Kolkata");

    private MarketConstants() {
    }
}
