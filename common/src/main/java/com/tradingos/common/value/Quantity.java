package com.tradingos.common.value;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * A whole number of shares. Backed by {@link BigDecimal} (per platform convention that all
 * prices/quantities/PnL use BigDecimal, never {@code double}) but constrained to scale 0 because
 * NSE delivery trades only in whole shares — there is no fractional-share market here.
 */
public record Quantity(BigDecimal value) implements Comparable<Quantity> {

    public static final Quantity ZERO = Quantity.of(0);

    public Quantity {
        Objects.requireNonNull(value, "value must not be null");
        if (value.stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException("Quantity must be a whole number of shares, got: " + value);
        }
        if (value.signum() < 0) {
            throw new IllegalArgumentException("Quantity must not be negative, got: " + value);
        }
        value = value.setScale(0, RoundingMode.UNNECESSARY);
    }

    public static Quantity of(long shares) {
        return new Quantity(BigDecimal.valueOf(shares));
    }

    public Quantity plus(Quantity other) {
        return new Quantity(this.value.add(other.value));
    }

    public Quantity minus(Quantity other) {
        return new Quantity(this.value.subtract(other.value));
    }

    public boolean isZero() {
        return value.signum() == 0;
    }

    public long toLong() {
        return value.longValueExact();
    }

    @Override
    public int compareTo(Quantity other) {
        return this.value.compareTo(other.value);
    }
}
