package com.tradingos.marketdata.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Fetches real NSE/BSE daily candles from Yahoo Finance's unofficial chart API. This is a
 * stopgap: Yahoo's API is free and undocumented, not a broker relationship and not guaranteed
 * stable — it exists so paper trading has real prices to fill against before Zerodha's historical
 * data API is wired in (Phase 4). Any network or parsing failure degrades to an empty result
 * rather than throwing, so a flaky/blocked request shows up as "no data for this instrument"
 * (which {@code PaperTradingBroker} already handles by cleanly rejecting the order) instead of a
 * 500 in the API.
 */
public class YahooFinanceHistoricalDataProvider implements HistoricalDataProvider {

    private static final Logger LOG = LoggerFactory.getLogger(YahooFinanceHistoricalDataProvider.class);

    private final RestClient restClient;

    public YahooFinanceHistoricalDataProvider(RestClient.Builder restClientBuilder) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(5_000);
        requestFactory.setReadTimeout(10_000);
        this.restClient = restClientBuilder
                .baseUrl("https://query1.finance.yahoo.com")
                .requestFactory(requestFactory)
                .build();
    }

    @Override
    public List<Candle> fetchCandles(Instrument instrument, CandleInterval interval, Instant from, Instant to) {
        try {
            JsonNode root = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/v8/finance/chart/{symbol}")
                            .queryParam("range", toYahooRange(interval))
                            .queryParam("interval", toYahooInterval(interval))
                            .build(toYahooSymbol(instrument)))
                    .header(HttpHeaders.USER_AGENT, "Mozilla/5.0 (compatible; trading-os/0.1)")
                    .retrieve()
                    .body(JsonNode.class);
            return parseCandles(root, instrument, interval, from, to);
        } catch (RuntimeException e) {
            LOG.warn("Failed to fetch candles for {} @ {} from Yahoo Finance: {}", instrument, interval, e.getMessage());
            return List.of();
        }
    }

    static List<Candle> parseCandles(JsonNode root, Instrument instrument, CandleInterval interval, Instant from, Instant to) {
        if (root == null) {
            return List.of();
        }
        JsonNode result = root.path("chart").path("result").path(0);
        if (result.isMissingNode()) {
            return List.of();
        }
        JsonNode timestamps = result.path("timestamp");
        JsonNode quote = result.path("indicators").path("quote").path(0);
        JsonNode opens = quote.path("open");
        JsonNode highs = quote.path("high");
        JsonNode lows = quote.path("low");
        JsonNode closes = quote.path("close");
        JsonNode volumes = quote.path("volume");

        List<Candle> candles = new ArrayList<>();
        for (int i = 0; i < timestamps.size(); i++) {
            if (isNullAt(opens, i) || isNullAt(highs, i) || isNullAt(lows, i) || isNullAt(closes, i)) {
                continue;
            }
            Instant openTime = Instant.ofEpochSecond(timestamps.get(i).asLong());
            if (openTime.isBefore(from) || openTime.isAfter(to)) {
                continue;
            }
            candles.add(new Candle(
                    instrument,
                    interval,
                    openTime,
                    Price.of(opens.get(i).asDouble()),
                    Price.of(highs.get(i).asDouble()),
                    Price.of(lows.get(i).asDouble()),
                    Price.of(closes.get(i).asDouble()),
                    Quantity.of(isNullAt(volumes, i) ? 0L : volumes.get(i).asLong())));
        }
        return candles;
    }

    private static boolean isNullAt(JsonNode array, int index) {
        return index >= array.size() || array.get(index).isNull();
    }

    private static String toYahooSymbol(Instrument instrument) {
        String suffix = switch (instrument.exchange()) {
            case NSE -> ".NS";
            case BSE -> ".BO";
        };
        return instrument.symbol() + suffix;
    }

    private static String toYahooInterval(CandleInterval interval) {
        return switch (interval) {
            case FIVE_MINUTE -> "5m";
            case FIFTEEN_MINUTE -> "15m";
            case ONE_HOUR -> "60m";
            case ONE_DAY -> "1d";
        };
    }

    private static String toYahooRange(CandleInterval interval) {
        return interval == CandleInterval.ONE_DAY ? "1y" : "60d";
    }
}
