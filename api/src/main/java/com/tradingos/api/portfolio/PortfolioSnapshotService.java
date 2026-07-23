package com.tradingos.api.portfolio;

import com.tradingos.brokerapi.Broker;
import com.tradingos.common.domain.Portfolio;
import com.tradingos.common.domain.Position;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.value.Money;
import com.tradingos.marketdata.MarketDataService;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Builds a point-in-time {@link Portfolio} snapshot from the active {@link Broker} and current
 * market prices. {@code realizedPnlToday} is not tracked yet in Phase 1 (no journal/trade-history
 * persistence exists), so it is reported as zero until the portfolio-service module (Phase 2)
 * takes over this responsibility with real trade history.
 */
@Service
public class PortfolioSnapshotService {

    private final Broker broker;
    private final MarketDataService marketDataService;
    private final Clock clock;

    public PortfolioSnapshotService(Broker broker, MarketDataService marketDataService, Clock clock) {
        this.broker = broker;
        this.marketDataService = marketDataService;
        this.clock = clock;
    }

    public Portfolio snapshot() {
        List<Position> positions = broker.getPositions();
        Money unrealizedPnl = positions.stream()
                .map(position -> position.unrealizedPnl(
                        marketDataService.latestCandle(position.instrument(), CandleInterval.ONE_DAY).close()))
                .reduce(Money.ZERO, Money::plus);

        return new Portfolio(broker.getBalance(), positions, Money.ZERO, unrealizedPnl, clock.instant());
    }
}
