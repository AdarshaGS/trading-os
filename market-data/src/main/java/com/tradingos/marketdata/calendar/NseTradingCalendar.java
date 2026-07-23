package com.tradingos.marketdata.calendar;

import com.tradingos.common.MarketConstants;
import com.tradingos.common.enums.MarketState;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.Set;

/**
 * NSE cash-market calendar: Mon-Fri, 09:15-15:30 IST, minus the configured holiday list.
 *
 * <p>The holiday set is supplied by configuration ({@code trading.calendar.holidays} — see
 * {@code MarketDataConfig}), not hardcoded here, because NSE publishes a new holiday list every
 * year and a stale hardcoded list would silently misclassify trading days.
 */
public class NseTradingCalendar implements TradingCalendar {

    private static final LocalTime PRE_OPEN_START = LocalTime.of(9, 0);
    private static final LocalTime MARKET_OPEN = LocalTime.of(9, 15);
    private static final LocalTime MARKET_CLOSE = LocalTime.of(15, 30);

    private final Set<LocalDate> holidays;

    public NseTradingCalendar(Set<LocalDate> holidays) {
        this.holidays = Set.copyOf(Objects.requireNonNull(holidays, "holidays must not be null"));
    }

    @Override
    public boolean isTradingDay(LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            return false;
        }
        return !holidays.contains(date);
    }

    @Override
    public MarketState currentState(Instant instant) {
        ZonedDateTime ist = instant.atZone(MarketConstants.INDIA_ZONE);
        if (!isTradingDay(ist.toLocalDate())) {
            return MarketState.HOLIDAY;
        }
        LocalTime time = ist.toLocalTime();
        if (time.isBefore(PRE_OPEN_START)) {
            return MarketState.CLOSED;
        }
        if (time.isBefore(MARKET_OPEN)) {
            return MarketState.PRE_OPEN;
        }
        if (!time.isAfter(MARKET_CLOSE)) {
            return MarketState.OPEN;
        }
        return MarketState.CLOSED;
    }
}
