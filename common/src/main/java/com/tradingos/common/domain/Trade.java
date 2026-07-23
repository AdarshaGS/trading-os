package com.tradingos.common.domain;

import com.tradingos.common.enums.OrderSide;
import com.tradingos.common.value.Money;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import java.time.Instant;
import java.util.Objects;

/** A single execution (fill) against an order. An order may accumulate several trades. */
public record Trade(
        String tradeId,
        String clientOrderId,
        Instrument instrument,
        OrderSide side,
        Quantity quantity,
        Price price,
        Instant executedAt) {

    public Trade {
        Objects.requireNonNull(tradeId, "tradeId must not be null");
        Objects.requireNonNull(clientOrderId, "clientOrderId must not be null");
        Objects.requireNonNull(instrument, "instrument must not be null");
        Objects.requireNonNull(side, "side must not be null");
        Objects.requireNonNull(quantity, "quantity must not be null");
        Objects.requireNonNull(price, "price must not be null");
        Objects.requireNonNull(executedAt, "executedAt must not be null");
        if (quantity.isZero()) {
            throw new IllegalArgumentException("quantity must be greater than zero");
        }
    }

    public Money notional() {
        return price.multiply(quantity);
    }
}
