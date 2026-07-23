package com.tradingos.marketdata.calendar;

import com.tradingos.common.enums.MarketState;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Whether NSE/BSE is open for trading. The scheduler and scanner both depend on this so that
 * end-of-day jobs correctly skip weekends and exchange holidays.
 */
public interface TradingCalendar {

    boolean isTradingDay(LocalDate date);

    MarketState currentState(Instant instant);
}
