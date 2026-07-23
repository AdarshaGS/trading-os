package com.tradingos.strategyengine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.tradingos.brokerapi.Broker;
import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.domain.Order;
import com.tradingos.common.domain.Position;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.enums.MarketState;
import com.tradingos.common.enums.OrderSide;
import com.tradingos.common.enums.OrderType;
import com.tradingos.common.enums.ProductType;
import com.tradingos.common.value.Money;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import com.tradingos.marketdata.MarketDataService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StrategyContextFactoryTest {

    private static final Instrument RELIANCE = Instrument.nseEquity("RELIANCE");
    private static final Instrument TCS = Instrument.nseEquity("TCS");
    private static final Instant NOW = Instant.parse("2026-07-21T10:00:00Z");

    @Mock
    private MarketDataService marketDataService;
    @Mock
    private Broker broker;

    private StrategyContextFactory factory;

    @BeforeEach
    void setUp() {
        factory = new StrategyContextFactory(marketDataService, broker, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void scopesPositionsAndOpenOrdersToTheRequestedInstrumentOnly() {
        Candle latest = candle(RELIANCE, 102.0);
        when(marketDataService.latestCandle(RELIANCE, CandleInterval.ONE_DAY)).thenReturn(latest);
        when(marketDataService.historicalCandles(RELIANCE, CandleInterval.ONE_DAY, 10)).thenReturn(List.of(latest));
        when(marketDataService.currentMarketState()).thenReturn(MarketState.OPEN);

        Position reliancePosition = new Position(RELIANCE, ProductType.CNC, Quantity.of(10), Price.of(100.0), NOW);
        Position tcsPosition = new Position(TCS, ProductType.CNC, Quantity.of(5), Price.of(3000.0), NOW);
        when(broker.getPositions()).thenReturn(List.of(reliancePosition, tcsPosition));

        Order relianceOrder = Order.newOrder(
                "co-1", RELIANCE, OrderSide.BUY, OrderType.LIMIT, ProductType.CNC, Quantity.of(1), Price.of(95.0), NOW);
        Order tcsOrder = Order.newOrder(
                "co-2", TCS, OrderSide.BUY, OrderType.LIMIT, ProductType.CNC, Quantity.of(1), Price.of(2900.0), NOW);
        when(broker.getOrders()).thenReturn(List.of(relianceOrder, tcsOrder));
        when(broker.getBalance()).thenReturn(Money.of(50_000.0));

        var context = factory.build(RELIANCE, CandleInterval.ONE_DAY, 10);

        assertThat(context.currentPositions()).containsExactly(reliancePosition);
        assertThat(context.openOrders()).containsExactly(relianceOrder);
        assertThat(context.risk().openPositionCount()).isEqualTo(2);
        assertThat(context.risk().unrealizedPnl()).isEqualTo(Price.of(102.0).multiply(Quantity.of(10)).minus(Price.of(100.0).multiply(Quantity.of(10))));
        assertThat(context.account().cash()).isEqualTo(Money.of(50_000.0));
        assertThat(context.marketState()).isEqualTo(MarketState.OPEN);
    }

    private static Candle candle(Instrument instrument, double close) {
        return new Candle(
                instrument, CandleInterval.ONE_DAY, NOW, Price.of(close), Price.of(close), Price.of(close),
                Price.of(close), Quantity.of(1000));
    }
}
