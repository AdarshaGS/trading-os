package com.tradingos.marketdata.validation;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class CandleValidatorTest {

    private static final Instrument RELIANCE = Instrument.nseEquity("RELIANCE");
    private static final Instrument TCS = Instrument.nseEquity("TCS");
    private final CandleValidator validator = new CandleValidator();

    @Test
    void acceptsAStrictlyChronologicalSameInstrumentSeries() {
        List<Candle> candles = List.of(candle(RELIANCE, 1), candle(RELIANCE, 2), candle(RELIANCE, 3));

        assertThatCode(() -> validator.validateChronological(candles)).doesNotThrowAnyException();
    }

    @Test
    void rejectsDuplicateOrOutOfOrderTimestamps() {
        List<Candle> candles = List.of(candle(RELIANCE, 2), candle(RELIANCE, 1));

        assertThatThrownBy(() -> validator.validateChronological(candles))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("chronological");
    }

    @Test
    void rejectsMixedInstruments() {
        List<Candle> candles = List.of(candle(RELIANCE, 1), candle(TCS, 2));

        assertThatThrownBy(() -> validator.validateChronological(candles))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mixes instruments");
    }

    private static Candle candle(Instrument instrument, long epochSecond) {
        return new Candle(
                instrument, CandleInterval.ONE_DAY, Instant.ofEpochSecond(epochSecond),
                Price.of(100.0), Price.of(105.0), Price.of(99.0), Price.of(102.0), Quantity.of(1000));
    }
}
