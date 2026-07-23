package com.tradingos.common.value;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** A per-share price in INR, normalized to 2 decimal places. Never negative. */
public record Price(BigDecimal value) implements Comparable<Price> {

    public static final int SCALE = 2;

    public Price {
        Objects.requireNonNull(value, "value must not be null");
        if (value.signum() < 0) {
            throw new IllegalArgumentException("Price must not be negative, got: " + value);
        }
        value = value.setScale(SCALE, RoundingMode.HALF_UP);
    }

    public static Price of(double value) {
        return new Price(BigDecimal.valueOf(value));
    }

    public static Price of(String value) {
        return new Price(new BigDecimal(value));
    }

    public Money multiply(Quantity quantity) {
        return new Money(this.value.multiply(quantity.value()));
    }

    @Override
    public int compareTo(Price other) {
        return this.value.compareTo(other.value);
    }
}
