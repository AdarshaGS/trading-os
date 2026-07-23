package com.tradingos.common.domain;

import com.tradingos.common.enums.ProductType;
import com.tradingos.common.value.Money;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import java.time.Instant;
import java.util.Objects;

/** An open (or historically closed) holding in one instrument, always CNC/delivery. */
public record Position(
        Instrument instrument,
        ProductType productType,
        Quantity quantity,
        Price averagePrice,
        Instant openedAt) {

    public Position {
        Objects.requireNonNull(instrument, "instrument must not be null");
        Objects.requireNonNull(productType, "productType must not be null");
        Objects.requireNonNull(quantity, "quantity must not be null");
        Objects.requireNonNull(averagePrice, "averagePrice must not be null");
        Objects.requireNonNull(openedAt, "openedAt must not be null");
    }

    public Money marketValue(Price currentPrice) {
        return currentPrice.multiply(quantity);
    }

    public Money unrealizedPnl(Price currentPrice) {
        Money currentValue = currentPrice.multiply(quantity);
        Money costBasis = averagePrice.multiply(quantity);
        return currentValue.minus(costBasis);
    }

    public boolean isFlat() {
        return quantity.isZero();
    }
}
