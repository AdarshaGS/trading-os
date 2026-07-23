package com.tradingos.common.value;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PriceTest {

    @Test
    void normalizesToTwoDecimalPlaces() {
        Price price = Price.of("101.5");

        assertThat(price.value()).isEqualByComparingTo("101.50");
    }

    @Test
    void rejectsNegativePrice() {
        assertThatThrownBy(() -> Price.of(-1.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");
    }

    @Test
    void multipliesByQuantityToProduceMoney() {
        Price price = Price.of("150.25");
        Quantity quantity = Quantity.of(10);

        Money notional = price.multiply(quantity);

        assertThat(notional.amount()).isEqualByComparingTo(new BigDecimal("1502.50"));
    }
}
