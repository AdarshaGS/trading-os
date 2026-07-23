package com.tradingos.common.value;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void allowsNegativeAmounts() {
        Money loss = Money.of(-500.0);

        assertThat(loss.isNegative()).isTrue();
    }

    @Test
    void addsAndSubtracts() {
        Money a = Money.of(1000.0);
        Money b = Money.of(250.5);

        assertThat(a.plus(b).amount()).isEqualByComparingTo("1250.50");
        assertThat(a.minus(b).amount()).isEqualByComparingTo("749.50");
    }

    @Test
    void zeroConstantIsZero() {
        assertThat(Money.ZERO.amount()).isEqualByComparingTo("0.00");
    }
}
