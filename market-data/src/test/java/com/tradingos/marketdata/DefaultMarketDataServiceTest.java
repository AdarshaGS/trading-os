package com.tradingos.marketdata;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.enums.MarketState;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import com.tradingos.marketdata.cache.CandleCache;
import com.tradingos.marketdata.calendar.TradingCalendar;
import com.tradingos.marketdata.provider.HistoricalDataProvider;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultMarketDataServiceTest {

    private static final Instrument RELIANCE = Instrument.nseEquity("RELIANCE");
    private static final Instant NOW = Instant.parse("2026-07-21T10:00:00Z");

    @Mock
    private HistoricalDataProvider historicalDataProvider;
    @Mock
    private CandleCache candleCache;
    @Mock
    private TradingCalendar tradingCalendar;

    private DefaultMarketDataService service;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(NOW, ZoneOffset.UTC);
        service = new DefaultMarketDataService(historicalDataProvider, candleCache, tradingCalendar, fixedClock);
    }

    @Test
    void returnsCachedLatestCandleWithoutHittingTheProvider() {
        Candle cached = candle(NOW.minusSeconds(60));
        when(candleCache.getLatest(RELIANCE, CandleInterval.ONE_DAY)).thenReturn(Optional.of(cached));

        Candle result = service.latestCandle(RELIANCE, CandleInterval.ONE_DAY);

        assertThat(result).isEqualTo(cached);
    }

    @Test
    void fallsBackToProviderAndPopulatesCacheWhenNothingCached() {
        Candle fetched = candle(NOW.minusSeconds(30));
        when(candleCache.getLatest(RELIANCE, CandleInterval.ONE_DAY)).thenReturn(Optional.empty());
        when(candleCache.getRecent(eq(RELIANCE), eq(CandleInterval.ONE_DAY), anyInt()))
                .thenReturn(List.of(), List.of(fetched));
        when(historicalDataProvider.fetchCandles(eq(RELIANCE), eq(CandleInterval.ONE_DAY), any(), any()))
                .thenReturn(List.of(fetched));

        Candle result = service.latestCandle(RELIANCE, CandleInterval.ONE_DAY);

        assertThat(result).isEqualTo(fetched);
    }

    @Test
    void currentMarketStateDelegatesToTradingCalendarAtTheClockInstant() {
        when(tradingCalendar.currentState(NOW)).thenReturn(MarketState.OPEN);

        assertThat(service.currentMarketState()).isEqualTo(MarketState.OPEN);
    }

    private static Candle candle(Instant openTime) {
        return new Candle(
                RELIANCE, CandleInterval.ONE_DAY, openTime, Price.of(100.0), Price.of(105.0),
                Price.of(99.0), Price.of(102.0), Quantity.of(1000));
    }
}
