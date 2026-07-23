package com.tradingos.marketdata.calendar;

import static org.assertj.core.api.Assertions.assertThat;

import com.tradingos.common.MarketConstants;
import com.tradingos.common.enums.MarketState;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Set;
import org.junit.jupiter.api.Test;

class NseTradingCalendarTest {

    // 2026-07-20 is a Monday, 2026-07-25 is a Saturday.
    private final NseTradingCalendar calendar =
            new NseTradingCalendar(Set.of(LocalDate.of(2026, 7, 21)));

    @Test
    void weekendsAreNotTradingDays() {
        assertThat(calendar.isTradingDay(LocalDate.of(2026, 7, 25))).isFalse();
        assertThat(calendar.isTradingDay(LocalDate.of(2026, 7, 26))).isFalse();
    }

    @Test
    void configuredHolidayIsNotATradingDay() {
        assertThat(calendar.isTradingDay(LocalDate.of(2026, 7, 21))).isFalse();
    }

    @Test
    void ordinaryWeekdayIsATradingDay() {
        assertThat(calendar.isTradingDay(LocalDate.of(2026, 7, 20))).isTrue();
    }

    @Test
    void stateDuringMarketHoursIsOpen() {
        var instant = ZonedDateTime.of(2026, 7, 20, 10, 0, 0, 0, MarketConstants.INDIA_ZONE).toInstant();
        assertThat(calendar.currentState(instant)).isEqualTo(MarketState.OPEN);
    }

    @Test
    void stateBeforePreOpenIsClosed() {
        var instant = ZonedDateTime.of(2026, 7, 20, 6, 0, 0, 0, MarketConstants.INDIA_ZONE).toInstant();
        assertThat(calendar.currentState(instant)).isEqualTo(MarketState.CLOSED);
    }

    @Test
    void stateBetweenPreOpenAndOpenIsPreOpen() {
        var instant = ZonedDateTime.of(2026, 7, 20, 9, 10, 0, 0, MarketConstants.INDIA_ZONE).toInstant();
        assertThat(calendar.currentState(instant)).isEqualTo(MarketState.PRE_OPEN);
    }

    @Test
    void stateAfterCloseIsClosed() {
        var instant = ZonedDateTime.of(2026, 7, 20, 16, 0, 0, 0, MarketConstants.INDIA_ZONE).toInstant();
        assertThat(calendar.currentState(instant)).isEqualTo(MarketState.CLOSED);
    }

    @Test
    void stateOnHolidayIsHoliday() {
        var instant = ZonedDateTime.of(2026, 7, 21, 10, 0, 0, 0, MarketConstants.INDIA_ZONE).toInstant();
        assertThat(calendar.currentState(instant)).isEqualTo(MarketState.HOLIDAY);
    }

}
