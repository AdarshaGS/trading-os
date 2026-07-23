package com.tradingos.marketdata;

import com.tradingos.marketdata.cache.CandleCache;
import com.tradingos.marketdata.cache.InMemoryCandleCache;
import com.tradingos.marketdata.calendar.NseTradingCalendar;
import com.tradingos.marketdata.calendar.TradingCalendar;
import com.tradingos.marketdata.provider.HistoricalDataProvider;
import com.tradingos.marketdata.provider.YahooFinanceHistoricalDataProvider;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(MarketDataConfig.MarketDataProperties.class)
public class MarketDataConfig {

    @Bean
    public TradingCalendar tradingCalendar(MarketDataProperties properties) {
        return new NseTradingCalendar(Set.copyOf(properties.holidays()));
    }

    @Bean
    public CandleCache candleCache(MarketDataProperties properties) {
        return new InMemoryCandleCache(properties.cacheSizePerInstrument());
    }

    @Bean
    public HistoricalDataProvider historicalDataProvider(RestClient.Builder restClientBuilder) {
        return new YahooFinanceHistoricalDataProvider(restClientBuilder);
    }

    /**
     * {@code trading.market-data.holidays} must be kept in sync with NSE's officially published
     * yearly holiday circular — it is intentionally not hardcoded in Java since it changes every
     * year and a stale list would silently misclassify trading days.
     */
    @ConfigurationProperties(prefix = "trading.market-data")
    public record MarketDataProperties(List<LocalDate> holidays, int cacheSizePerInstrument) {

        public MarketDataProperties {
            holidays = holidays == null ? List.of() : List.copyOf(holidays);
            if (cacheSizePerInstrument <= 0) {
                cacheSizePerInstrument = 500;
            }
        }
    }
}
