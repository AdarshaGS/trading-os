package com.tradingos.marketdata.provider;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class YahooFinanceHistoricalDataProviderTest {

    private static final Instrument RELIANCE = Instrument.nseEquity("RELIANCE");
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void parsesValidQuoteArraysIntoCandles() throws Exception {
        JsonNode root = MAPPER.readTree("""
                {
                  "chart": {
                    "result": [{
                      "timestamp": [1700000000, 1700086400],
                      "indicators": {
                        "quote": [{
                          "open": [100.0, 102.0],
                          "high": [105.0, 106.0],
                          "low": [99.0, 101.0],
                          "close": [102.0, 104.0],
                          "volume": [1000, 1200]
                        }]
                      }
                    }],
                    "error": null
                  }
                }
                """);

        List<Candle> candles = YahooFinanceHistoricalDataProvider.parseCandles(
                root, RELIANCE, CandleInterval.ONE_DAY, Instant.EPOCH, Instant.now());

        assertThat(candles).hasSize(2);
        assertThat(candles.get(0).open()).isEqualTo(Price.of(100.0));
        assertThat(candles.get(0).high()).isEqualTo(Price.of(105.0));
        assertThat(candles.get(0).low()).isEqualTo(Price.of(99.0));
        assertThat(candles.get(0).close()).isEqualTo(Price.of(102.0));
        assertThat(candles.get(0).volume()).isEqualTo(Quantity.of(1000));
        assertThat(candles.get(0).instrument()).isEqualTo(RELIANCE);
    }

    @Test
    void skipsEntriesWithNullOhlcGaps() throws Exception {
        JsonNode root = MAPPER.readTree("""
                {
                  "chart": {
                    "result": [{
                      "timestamp": [1700000000, 1700086400],
                      "indicators": {
                        "quote": [{
                          "open": [100.0, null],
                          "high": [105.0, null],
                          "low": [99.0, null],
                          "close": [102.0, null],
                          "volume": [1000, null]
                        }]
                      }
                    }],
                    "error": null
                  }
                }
                """);

        List<Candle> candles = YahooFinanceHistoricalDataProvider.parseCandles(
                root, RELIANCE, CandleInterval.ONE_DAY, Instant.EPOCH, Instant.now());

        assertThat(candles).hasSize(1);
    }

    @Test
    void filtersCandlesOutsideTheRequestedRange() throws Exception {
        JsonNode root = MAPPER.readTree("""
                {
                  "chart": {
                    "result": [{
                      "timestamp": [1700000000, 1700086400],
                      "indicators": {
                        "quote": [{
                          "open": [100.0, 102.0],
                          "high": [105.0, 106.0],
                          "low": [99.0, 101.0],
                          "close": [102.0, 104.0],
                          "volume": [1000, 1200]
                        }]
                      }
                    }],
                    "error": null
                  }
                }
                """);

        List<Candle> candles = YahooFinanceHistoricalDataProvider.parseCandles(
                root, RELIANCE, CandleInterval.ONE_DAY, Instant.ofEpochSecond(1700086400), Instant.now());

        assertThat(candles).hasSize(1);
        assertThat(candles.get(0).openTime()).isEqualTo(Instant.ofEpochSecond(1700086400));
    }

    @Test
    void missingResultNodeReturnsEmptyList() throws Exception {
        JsonNode root = MAPPER.readTree("""
                { "chart": { "result": [], "error": { "code": "Not Found" } } }
                """);

        List<Candle> candles = YahooFinanceHistoricalDataProvider.parseCandles(
                root, RELIANCE, CandleInterval.ONE_DAY, Instant.EPOCH, Instant.now());

        assertThat(candles).isEmpty();
    }
}
