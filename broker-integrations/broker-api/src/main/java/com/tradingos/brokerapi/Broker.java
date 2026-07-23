package com.tradingos.brokerapi;

import com.tradingos.common.domain.Order;
import com.tradingos.common.domain.Position;
import com.tradingos.common.value.Money;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import java.util.List;

/**
 * The port every broker adapter implements: paper trading now, Zerodha in Phase 4. Strategy
 * modules never depend on this interface, let alone a concrete broker SDK — only the execution
 * engine (Phase 2) and the dashboard API do.
 *
 * <p>{@code placeOrder} is idempotent on {@link Order#clientOrderId()}: calling it twice with an
 * order carrying the same clientOrderId returns the original result rather than placing a second
 * order, so a retry after a timeout can never double-fill.
 */
public interface Broker {

    /** {@code order} must be freshly built via {@link Order#newOrder}, i.e. in NEW status. */
    Order placeOrder(Order order);

    Order modifyOrder(String clientOrderId, Quantity newQuantity, Price newLimitPrice);

    Order cancelOrder(String clientOrderId);

    List<Order> getOrders();

    List<Position> getPositions();

    Money getBalance();
}
