package com.tradingos.strategyengine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tradingos.common.domain.StrategySignal;
import com.tradingos.strategyapi.StrategyContext;
import com.tradingos.strategyapi.StrategyMetadata;
import com.tradingos.strategyapi.TradingStrategy;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class StrategyRegistryTest {

    @Test
    void newlyRegisteredStrategiesStartInactive() {
        StrategyRegistry registry = new StrategyRegistry(List.of(new RecordingStrategy("s1")));

        assertThat(registry.isActive("s1")).isFalse();
        assertThat(registry.activeStrategies()).isEmpty();
        assertThat(registry.listAll()).extracting(StrategyMetadata::id).containsExactly("s1");
    }

    @Test
    void startCallsInitializeExactlyOnceEvenIfCalledTwice() {
        RecordingStrategy strategy = new RecordingStrategy("s2");
        StrategyRegistry registry = new StrategyRegistry(List.of(strategy));

        registry.start("s2");
        registry.start("s2");

        assertThat(registry.isActive("s2")).isTrue();
        assertThat(strategy.initializeCalls.get()).isEqualTo(1);
    }

    @Test
    void stopCallsShutdownAndDeactivates() {
        RecordingStrategy strategy = new RecordingStrategy("s3");
        StrategyRegistry registry = new StrategyRegistry(List.of(strategy));
        registry.start("s3");

        registry.stop("s3");

        assertThat(registry.isActive("s3")).isFalse();
        assertThat(strategy.shutdownCalls.get()).isEqualTo(1);
    }

    @Test
    void startingAnUnknownStrategyThrows() {
        StrategyRegistry registry = new StrategyRegistry(List.of());

        assertThatThrownBy(() -> registry.start("does-not-exist"))
                .isInstanceOf(StrategyLifecycleException.class);
    }

    @Test
    void duplicateStrategyIdsAreRejectedAtConstruction() {
        assertThatThrownBy(() -> new StrategyRegistry(List.of(new RecordingStrategy("dup"), new RecordingStrategy("dup"))))
                .isInstanceOf(StrategyLifecycleException.class);
    }

    private static final class RecordingStrategy implements TradingStrategy {
        private final String id;
        private final AtomicInteger initializeCalls = new AtomicInteger();
        private final AtomicInteger shutdownCalls = new AtomicInteger();

        private RecordingStrategy(String id) {
            this.id = id;
        }

        @Override
        public void initialize() {
            initializeCalls.incrementAndGet();
        }

        @Override
        public StrategySignal evaluate(StrategyContext context) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void shutdown() {
            shutdownCalls.incrementAndGet();
        }

        @Override
        public StrategyMetadata getMetadata() {
            return new StrategyMetadata(id, id, "0.1.0", "test double");
        }
    }
}
