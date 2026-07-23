package com.tradingos.common.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tradingos.common.enums.OrderSide;
import com.tradingos.common.enums.OrderStatus;
import com.tradingos.common.enums.OrderType;
import com.tradingos.common.enums.ProductType;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class OrderTest {

    private static final Instrument RELIANCE = Instrument.nseEquity("RELIANCE");
    private static final Instant NOW = Instant.parse("2026-07-21T05:00:00Z");

    @Test
    void newOrderStartsInNewStatusWithNoBrokerId() {
        Order order = Order.newOrder(
                "client-1", RELIANCE, OrderSide.BUY, OrderType.MARKET, ProductType.CNC, Quantity.of(10), null, NOW);

        assertThat(order.status()).isEqualTo(OrderStatus.NEW);
        assertThat(order.brokerOrderId()).isNull();
        assertThat(order.filledQuantity()).isEqualTo(Quantity.ZERO);
    }

    @Test
    void marketOrderMustNotCarryALimitPrice() {
        assertThatThrownBy(() -> Order.newOrder(
                        "client-2", RELIANCE, OrderSide.BUY, OrderType.MARKET, ProductType.CNC,
                        Quantity.of(10), Price.of(100.0), NOW))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void limitOrderRequiresALimitPrice() {
        assertThatThrownBy(() -> Order.newOrder(
                        "client-3", RELIANCE, OrderSide.BUY, OrderType.LIMIT, ProductType.CNC,
                        Quantity.of(10), null, NOW))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void acknowledgementMovesOrderToPendingAndAttachesBrokerId() {
        Order order = Order.newOrder(
                "client-4", RELIANCE, OrderSide.BUY, OrderType.MARKET, ProductType.CNC, Quantity.of(10), null, NOW);

        Order acknowledged = order.acknowledgedBy("KITE-123", NOW.plusSeconds(1));

        assertThat(acknowledged.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(acknowledged.brokerOrderId()).isEqualTo("KITE-123");
    }

    @Test
    void partialFillMovesToPartiallyFilledThenFullFillMovesToFilled() {
        Order order = Order.newOrder(
                        "client-5", RELIANCE, OrderSide.BUY, OrderType.MARKET, ProductType.CNC,
                        Quantity.of(10), null, NOW)
                .acknowledgedBy("KITE-124", NOW.plusSeconds(1));

        Order partiallyFilled = order.withFill(Quantity.of(4), NOW.plusSeconds(2));
        assertThat(partiallyFilled.status()).isEqualTo(OrderStatus.PARTIALLY_FILLED);
        assertThat(partiallyFilled.filledQuantity()).isEqualTo(Quantity.of(4));

        Order filled = partiallyFilled.withFill(Quantity.of(6), NOW.plusSeconds(3));
        assertThat(filled.status()).isEqualTo(OrderStatus.FILLED);
        assertThat(filled.filledQuantity()).isEqualTo(Quantity.of(10));
        assertThat(filled.isComplete()).isTrue();
    }

    @Test
    void terminalOrdersRejectFurtherTransitions() {
        Order filled = Order.newOrder(
                        "client-6", RELIANCE, OrderSide.BUY, OrderType.MARKET, ProductType.CNC,
                        Quantity.of(5), null, NOW)
                .acknowledgedBy("KITE-125", NOW.plusSeconds(1))
                .withFill(Quantity.of(5), NOW.plusSeconds(2));

        assertThatThrownBy(() -> filled.transitionTo(OrderStatus.CANCELLED, NOW.plusSeconds(3)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Illegal order transition");
    }

    @Test
    void duplicateBrokerCallbackCannotMoveOrderBackwards() {
        Order pending = Order.newOrder(
                        "client-7", RELIANCE, OrderSide.BUY, OrderType.MARKET, ProductType.CNC,
                        Quantity.of(5), null, NOW)
                .acknowledgedBy("KITE-126", NOW.plusSeconds(1));

        assertThatThrownBy(() -> pending.transitionTo(OrderStatus.NEW, NOW.plusSeconds(2)))
                .isInstanceOf(IllegalStateException.class);
    }
}
