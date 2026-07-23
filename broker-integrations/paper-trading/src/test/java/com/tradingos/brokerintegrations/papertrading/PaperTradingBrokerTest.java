package com.tradingos.brokerintegrations.papertrading;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.tradingos.brokerapi.Broker;
import com.tradingos.brokerapi.BrokerException;
import com.tradingos.brokerapi.OrderNotFoundException;
import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.domain.Order;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.enums.OrderSide;
import com.tradingos.common.enums.OrderStatus;
import com.tradingos.common.enums.OrderType;
import com.tradingos.common.enums.ProductType;
import com.tradingos.common.value.Money;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import com.tradingos.marketdata.MarketDataService;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class PaperTradingBrokerTest {

    private static final Instrument RELIANCE = Instrument.nseEquity("RELIANCE");
    private static final Instant NOW = Instant.parse("2026-07-21T10:00:00Z");

    @Mock
    private MarketDataService marketDataService;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    private Broker broker;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(NOW, ZoneOffset.UTC);
        broker = new PaperTradingBroker(
                marketDataService, fixedClock, eventPublisher, new PaperTradingProperties(BigDecimal.valueOf(100_000)));
    }

    @Test
    void marketBuyFillsImmediatelyAtLatestCloseAndDeductsCash() {
        when(marketDataService.latestCandle(RELIANCE, CandleInterval.ONE_DAY)).thenReturn(closeAt(100.0));

        Order result = broker.placeOrder(newMarketBuy("client-1", Quantity.of(10)));

        assertThat(result.status()).isEqualTo(OrderStatus.FILLED);
        assertThat(broker.getBalance()).isEqualTo(Money.of(99_000.0));
        assertThat(broker.getPositions()).hasSize(1);
        assertThat(broker.getPositions().get(0).quantity()).isEqualTo(Quantity.of(10));
        assertThat(broker.getPositions().get(0).averagePrice()).isEqualTo(Price.of(100.0));
    }

    @Test
    void placingTheSameClientOrderIdTwiceIsIdempotent() {
        when(marketDataService.latestCandle(RELIANCE, CandleInterval.ONE_DAY)).thenReturn(closeAt(100.0));

        Order first = broker.placeOrder(newMarketBuy("client-2", Quantity.of(10)));
        Order second = broker.placeOrder(newMarketBuy("client-2", Quantity.of(10)));

        assertThat(second).isEqualTo(first);
        assertThat(broker.getBalance()).isEqualTo(Money.of(99_000.0));
    }

    @Test
    void buyIsRejectedWhenItWouldExceedAvailableCash() {
        when(marketDataService.latestCandle(RELIANCE, CandleInterval.ONE_DAY)).thenReturn(closeAt(100.0));

        Order result = broker.placeOrder(newMarketBuy("client-3", Quantity.of(10_000)));

        assertThat(result.status()).isEqualTo(OrderStatus.REJECTED);
        assertThat(broker.getBalance()).isEqualTo(Money.of(100_000.0));
    }

    @Test
    void sellIsRejectedWithoutAnExistingPosition() {
        when(marketDataService.latestCandle(RELIANCE, CandleInterval.ONE_DAY)).thenReturn(closeAt(100.0));

        Order order = Order.newOrder(
                "client-4", RELIANCE, OrderSide.SELL, OrderType.MARKET, ProductType.CNC, Quantity.of(5), null, NOW);
        Order result = broker.placeOrder(order);

        assertThat(result.status()).isEqualTo(OrderStatus.REJECTED);
        assertThat(broker.getPositions()).isEmpty();
    }

    @Test
    void limitOrderThatDoesNotCrossStaysPending() {
        when(marketDataService.latestCandle(RELIANCE, CandleInterval.ONE_DAY)).thenReturn(closeAt(100.0));

        Order order = Order.newOrder(
                "client-5", RELIANCE, OrderSide.BUY, OrderType.LIMIT, ProductType.CNC, Quantity.of(5),
                Price.of(90.0), NOW);
        Order result = broker.placeOrder(order);

        assertThat(result.status()).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    void averagePriceIsWeightedAcrossTwoBuys() {
        when(marketDataService.latestCandle(RELIANCE, CandleInterval.ONE_DAY))
                .thenReturn(closeAt(100.0), closeAt(120.0));

        broker.placeOrder(newMarketBuy("client-6a", Quantity.of(10)));
        broker.placeOrder(newMarketBuy("client-6b", Quantity.of(10)));

        assertThat(broker.getPositions()).hasSize(1);
        assertThat(broker.getPositions().get(0).averagePrice()).isEqualTo(Price.of(110.0));
        assertThat(broker.getPositions().get(0).quantity()).isEqualTo(Quantity.of(20));
    }

    @Test
    void cancelOrderMovesUnfilledOrderToCancelled() {
        when(marketDataService.latestCandle(RELIANCE, CandleInterval.ONE_DAY)).thenReturn(closeAt(100.0));
        Order order = Order.newOrder(
                "client-7", RELIANCE, OrderSide.BUY, OrderType.LIMIT, ProductType.CNC, Quantity.of(5),
                Price.of(90.0), NOW);
        broker.placeOrder(order);

        Order cancelled = broker.cancelOrder("client-7");

        assertThat(cancelled.status()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void cancellingAnUnknownOrderThrows() {
        assertThatThrownBy(() -> broker.cancelOrder("does-not-exist"))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void placingAnAlreadyAcknowledgedOrderThrows() {
        Order alreadyAcknowledged = Order.newOrder(
                        "client-8", RELIANCE, OrderSide.BUY, OrderType.MARKET, ProductType.CNC, Quantity.of(1), null, NOW)
                .acknowledgedBy("SOME-ID", NOW);

        assertThatThrownBy(() -> broker.placeOrder(alreadyAcknowledged))
                .isInstanceOf(BrokerException.class);
    }

    private static Order newMarketBuy(String clientOrderId, Quantity quantity) {
        return Order.newOrder(clientOrderId, RELIANCE, OrderSide.BUY, OrderType.MARKET, ProductType.CNC, quantity, null, NOW);
    }

    private static Candle closeAt(double price) {
        return new Candle(
                RELIANCE, CandleInterval.ONE_DAY, NOW, Price.of(price), Price.of(price), Price.of(price),
                Price.of(price), Quantity.of(1000));
    }
}
