package com.tradingos.brokerintegrations.papertrading;

import com.tradingos.brokerapi.Broker;
import com.tradingos.brokerapi.BrokerException;
import com.tradingos.brokerapi.OrderNotFoundException;
import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.domain.Order;
import com.tradingos.common.domain.Position;
import com.tradingos.common.domain.Trade;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.enums.OrderSide;
import com.tradingos.common.enums.OrderStatus;
import com.tradingos.common.enums.OrderType;
import com.tradingos.common.enums.ProductType;
import com.tradingos.common.event.OrderFilled;
import com.tradingos.common.event.OrderPlaced;
import com.tradingos.common.value.Money;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import com.tradingos.marketdata.MarketDataService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/**
 * Simulates order execution entirely in memory: no real orders ever leave this process. Fills
 * happen synchronously against {@link MarketDataService}'s latest daily close, which is the
 * appropriate granularity for swing/delivery trading (there is no intraday matching engine here).
 *
 * <p>No short-selling: a SELL is only accepted up to the currently held quantity, matching CNC
 * delivery trading rules.
 */
@Service
public class PaperTradingBroker implements Broker {

    private final MarketDataService marketDataService;
    private final Clock clock;
    private final ApplicationEventPublisher eventPublisher;
    private final Map<String, Order> ordersByClientOrderId = new LinkedHashMap<>();
    private final Map<Instrument, Position> positionsByInstrument = new LinkedHashMap<>();
    private Money cash;

    public PaperTradingBroker(
            MarketDataService marketDataService,
            Clock clock,
            ApplicationEventPublisher eventPublisher,
            PaperTradingProperties properties) {
        this.marketDataService = marketDataService;
        this.clock = clock;
        this.eventPublisher = eventPublisher;
        this.cash = properties.startingCash();
    }

    @Override
    public synchronized Order placeOrder(Order order) {
        if (order.status() != OrderStatus.NEW) {
            throw new BrokerException("placeOrder requires an order in NEW status, got " + order.status());
        }
        Order existing = ordersByClientOrderId.get(order.clientOrderId());
        if (existing != null) {
            return existing;
        }

        Instant now = clock.instant();
        Order acknowledged = order.acknowledgedBy("PAPER-" + UUID.randomUUID(), now);
        ordersByClientOrderId.put(order.clientOrderId(), acknowledged);
        eventPublisher.publishEvent(new OrderPlaced(acknowledged, now));

        Order settled = attemptFill(acknowledged, now);
        ordersByClientOrderId.put(order.clientOrderId(), settled);
        return settled;
    }

    @Override
    public synchronized Order modifyOrder(String clientOrderId, Quantity newQuantity, Price newLimitPrice) {
        Order order = requireOrder(clientOrderId);
        Order modified = order.withModification(newQuantity, newLimitPrice, clock.instant());
        ordersByClientOrderId.put(clientOrderId, modified);
        return modified;
    }

    @Override
    public synchronized Order cancelOrder(String clientOrderId) {
        Order order = requireOrder(clientOrderId);
        Order cancelled = order.transitionTo(OrderStatus.CANCELLED, clock.instant());
        ordersByClientOrderId.put(clientOrderId, cancelled);
        return cancelled;
    }

    @Override
    public synchronized List<Order> getOrders() {
        return List.copyOf(ordersByClientOrderId.values());
    }

    @Override
    public synchronized List<Position> getPositions() {
        return List.copyOf(positionsByInstrument.values());
    }

    @Override
    public synchronized Money getBalance() {
        return cash;
    }

    private Order requireOrder(String clientOrderId) {
        Order order = ordersByClientOrderId.get(clientOrderId);
        if (order == null) {
            throw new OrderNotFoundException(clientOrderId);
        }
        return order;
    }

    private Order attemptFill(Order order, Instant now) {
        Candle latest;
        try {
            latest = marketDataService.latestCandle(order.instrument(), CandleInterval.ONE_DAY);
        } catch (NoSuchElementException e) {
            return order.transitionTo(OrderStatus.REJECTED, now);
        }
        Price referencePrice = latest.close();

        if (order.orderType() == OrderType.LIMIT) {
            boolean crosses = order.side() == OrderSide.BUY
                    ? order.limitPrice().compareTo(referencePrice) >= 0
                    : order.limitPrice().compareTo(referencePrice) <= 0;
            if (!crosses) {
                return order;
            }
        }

        Price fillPrice = order.orderType() == OrderType.LIMIT ? order.limitPrice() : referencePrice;
        return fill(order, fillPrice, now);
    }

    private Order fill(Order order, Price fillPrice, Instant now) {
        Quantity quantity = order.quantity();
        Money notional = fillPrice.multiply(quantity);
        Position existing = positionsByInstrument.get(order.instrument());

        if (order.side() == OrderSide.BUY) {
            if (notional.compareTo(cash) > 0) {
                return order.transitionTo(OrderStatus.REJECTED, now);
            }
            cash = cash.minus(notional);
            positionsByInstrument.put(order.instrument(), applyBuy(existing, order.instrument(), quantity, fillPrice, now));
        } else {
            if (existing == null || quantity.compareTo(existing.quantity()) > 0) {
                return order.transitionTo(OrderStatus.REJECTED, now);
            }
            cash = cash.plus(notional);
            Quantity remaining = existing.quantity().minus(quantity);
            if (remaining.isZero()) {
                positionsByInstrument.remove(order.instrument());
            } else {
                positionsByInstrument.put(
                        order.instrument(),
                        new Position(order.instrument(), ProductType.CNC, remaining, existing.averagePrice(), existing.openedAt()));
            }
        }

        Order settled = order.withFill(quantity, now);
        Trade trade = new Trade(UUID.randomUUID().toString(), order.clientOrderId(), order.instrument(), order.side(), quantity, fillPrice, now);
        eventPublisher.publishEvent(new OrderFilled(settled, trade, now));
        return settled;
    }

    private static Position applyBuy(Position existing, Instrument instrument, Quantity quantity, Price price, Instant now) {
        if (existing == null) {
            return new Position(instrument, ProductType.CNC, quantity, price, now);
        }
        Quantity newQuantity = existing.quantity().plus(quantity);
        BigDecimal existingCost = existing.averagePrice().value().multiply(existing.quantity().value());
        BigDecimal addedCost = price.value().multiply(quantity.value());
        BigDecimal newAveragePrice = existingCost.add(addedCost).divide(newQuantity.value(), 2, RoundingMode.HALF_UP);
        return new Position(instrument, ProductType.CNC, newQuantity, new Price(newAveragePrice), existing.openedAt());
    }
}
