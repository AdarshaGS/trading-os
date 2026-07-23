package com.tradingos.api.order;

import com.tradingos.common.enums.OrderSide;
import com.tradingos.common.enums.OrderType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/** {@code limitPrice} is required for LIMIT orders and must be omitted for MARKET orders — enforced by {@code Order}'s own validation. */
public record PaperTradeRequest(
        @NotBlank String symbol,
        @NotNull OrderSide side,
        @NotNull OrderType orderType,
        @NotNull @Positive Long quantity,
        BigDecimal limitPrice) {
}
