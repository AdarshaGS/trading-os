package com.tradingos.strategyengine;

import com.tradingos.brokerapi.Broker;
import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.domain.Order;
import com.tradingos.common.domain.Position;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.value.Money;
import com.tradingos.marketdata.MarketDataService;
import com.tradingos.strategyapi.AccountSnapshot;
import com.tradingos.strategyapi.RiskSnapshot;
import com.tradingos.strategyapi.StrategyContext;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Assembles the {@link StrategyContext} a strategy is allowed to see, from market-data and the
 * active {@link Broker} — the only two ports the engine itself is allowed to depend on.
 *
 * <p>{@code account.totalEquity} is scoped to cash only (not cash + mark-to-market across every
 * open position across every instrument): computing true portfolio equity needs a current price
 * for every open position, which is the portfolio-service's job (Phase 2), not this factory's.
 * {@code risk.unrealizedPnl} is scoped to the position in the instrument being evaluated, which is
 * exactly what a strategy deciding on that instrument needs.
 */
@Component
public class StrategyContextFactory {

    private final MarketDataService marketDataService;
    private final Broker broker;
    private final Clock clock;

    public StrategyContextFactory(MarketDataService marketDataService, Broker broker, Clock clock) {
        this.marketDataService = marketDataService;
        this.broker = broker;
        this.clock = clock;
    }

    public StrategyContext build(Instrument instrument, CandleInterval interval, int historyLookback) {
        Instant now = clock.instant();
        Candle latest = marketDataService.latestCandle(instrument, interval);
        List<Candle> historical = marketDataService.historicalCandles(instrument, interval, historyLookback);

        List<Position> positionsForInstrument = broker.getPositions().stream()
                .filter(position -> position.instrument().equals(instrument))
                .toList();
        List<Order> openOrdersForInstrument = broker.getOrders().stream()
                .filter(order -> order.instrument().equals(instrument) && !order.isComplete())
                .toList();

        Money cash = broker.getBalance();
        Money unrealizedPnl = positionsForInstrument.stream()
                .map(position -> position.unrealizedPnl(latest.close()))
                .reduce(Money.ZERO, Money::plus);

        return new StrategyContext(
                instrument,
                latest,
                historical,
                List.of(),
                positionsForInstrument,
                openOrdersForInstrument,
                new AccountSnapshot(cash, cash, now),
                new RiskSnapshot(Money.ZERO, unrealizedPnl, broker.getPositions().size()),
                marketDataService.currentMarketState(),
                now);
    }
}
