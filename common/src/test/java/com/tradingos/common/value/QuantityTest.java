package com.tradingos.common.value;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class QuantityTest {

    @Test
    void rejectsFractionalShares() {
        assertThatThrownBy(() -> new Quantity(new BigDecimal("10.5")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("whole number");
    }

    @Test
    void rejectsNegativeQuantity() {
        assertThatThrownBy(() -> Quantity.of(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");
    }

    @Test
    void addsAndSubtractsWholeShares() {
        Quantity a = Quantity.of(100);
        Quantity b = Quantity.of(40);

        assertThat(a.plus(b)).isEqualTo(Quantity.of(140));
        assertThat(a.minus(b)).isEqualTo(Quantity.of(60));
    }

    @Test
    void zeroIsRecognized() {
        assertThat(Quantity.ZERO.isZero()).isTrue();
        assertThat(Quantity.of(1).isZero()).isFalse();
    }
}
