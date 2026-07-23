package com.tradingos.strategyengine;

import com.tradingos.common.domain.Instrument;
import com.tradingos.common.domain.StrategySignal;
import com.tradingos.common.event.SignalGenerated;
import com.tradingos.strategyapi.StrategyContext;
import com.tradingos.strategyapi.TradingStrategy;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/**
 * Runs every active strategy against every watch-listed instrument, once per evaluation cycle.
 * Strategies only ever see the {@link StrategyContext} built for them; they are never given a
 * way to place an order, so every signal is published for whichever module (execution engine,
 * Phase 2) chooses to act on it.
 */
@Service
public class StrategyEvaluationService {

    private final StrategyRegistry registry;
    private final StrategyContextFactory contextFactory;
    private final StrategyEngineProperties properties;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    public StrategyEvaluationService(
            StrategyRegistry registry,
            StrategyContextFactory contextFactory,
            StrategyEngineProperties properties,
            ApplicationEventPublisher eventPublisher,
            Clock clock) {
        this.registry = registry;
        this.contextFactory = contextFactory;
        this.properties = properties;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    public List<StrategySignal> evaluateAll() {
        List<StrategySignal> signals = new ArrayList<>();
        List<Instrument> watchlist = properties.watchlist().stream().map(Instrument::nseEquity).toList();

        for (TradingStrategy strategy : registry.activeStrategies()) {
            for (Instrument instrument : watchlist) {
                StrategyContext context = contextFactory.build(instrument, properties.interval(), properties.historyLookback());
                StrategySignal signal = strategy.evaluate(context);
                eventPublisher.publishEvent(new SignalGenerated(signal, clock.instant()));
                signals.add(signal);
            }
        }
        return signals;
    }
}
