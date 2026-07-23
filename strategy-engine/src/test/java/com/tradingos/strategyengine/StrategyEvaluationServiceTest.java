package com.tradingos.strategyengine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.tradingos.common.domain.Instrument;
import com.tradingos.common.domain.StrategySignal;
import com.tradingos.common.enums.CandleInterval;
import com.tradingos.common.event.SignalGenerated;
import com.tradingos.strategyapi.StrategyContext;
import com.tradingos.strategyapi.StrategyMetadata;
import com.tradingos.strategyapi.TradingStrategy;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class StrategyEvaluationServiceTest {

    private static final Instant NOW = Instant.parse("2026-07-21T10:00:00Z");

    @Mock
    private StrategyRegistry registry;
    @Mock
    private StrategyContextFactory contextFactory;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @Mock
    private StrategyContext dummyContext;
    @Mock
    private TradingStrategy strategy;

    private StrategyEvaluationService service;

    @BeforeEach
    void setUp() {
        StrategyEngineProperties properties = new StrategyEngineProperties(
                List.of("RELIANCE", "TCS"), CandleInterval.ONE_DAY, 50, false, null);
        service = new StrategyEvaluationService(
                registry, contextFactory, properties, eventPublisher, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void evaluatesEveryActiveStrategyAgainstEveryWatchlistedInstrumentAndPublishesSignals() {
        when(registry.activeStrategies()).thenReturn(List.of(strategy));
        when(contextFactory.build(any(Instrument.class), any(), anyInt())).thenReturn(dummyContext);
        when(strategy.evaluate(dummyContext)).thenReturn(
                StrategySignal.hold("s1", Instrument.nseEquity("RELIANCE"), "no setup", NOW));

        List<StrategySignal> signals = service.evaluateAll();

        assertThat(signals).hasSize(2);
        verify(eventPublisher, org.mockito.Mockito.times(2)).publishEvent(any(SignalGenerated.class));
    }

    @Test
    void noActiveStrategiesProducesNoSignals() {
        when(registry.activeStrategies()).thenReturn(List.of());

        assertThat(service.evaluateAll()).isEmpty();
    }
}
