package com.tradingos.strategyengine;

import com.tradingos.strategyapi.StrategyMetadata;
import com.tradingos.strategyapi.TradingStrategy;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Every {@link TradingStrategy} bean the Spring context discovers is registered here by its
 * {@link StrategyMetadata#id()}. New strategies are added by dropping a new
 * {@code TradingStrategy} implementation into the classpath (a new strategy-implementations
 * module) — this registry never changes to accommodate them.
 */
@Component
public class StrategyRegistry {

    private final Map<String, TradingStrategy> strategiesById;
    private final Set<String> activeIds = ConcurrentHashMap.newKeySet();

    public StrategyRegistry(List<TradingStrategy> strategies) {
        Map<String, TradingStrategy> byId = new LinkedHashMap<>();
        for (TradingStrategy strategy : strategies) {
            String id = strategy.getMetadata().id();
            if (byId.containsKey(id)) {
                throw new StrategyLifecycleException("Duplicate strategy id registered: " + id);
            }
            byId.put(id, strategy);
        }
        this.strategiesById = Map.copyOf(byId);
    }

    public List<StrategyMetadata> listAll() {
        return strategiesById.values().stream().map(TradingStrategy::getMetadata).toList();
    }

    public synchronized void start(String strategyId) {
        TradingStrategy strategy = require(strategyId);
        if (activeIds.contains(strategyId)) {
            return;
        }
        strategy.initialize();
        activeIds.add(strategyId);
    }

    public synchronized void stop(String strategyId) {
        TradingStrategy strategy = require(strategyId);
        if (!activeIds.remove(strategyId)) {
            return;
        }
        strategy.shutdown();
    }

    public boolean isActive(String strategyId) {
        return activeIds.contains(strategyId);
    }

    public List<TradingStrategy> activeStrategies() {
        return strategiesById.entrySet().stream()
                .filter(entry -> activeIds.contains(entry.getKey()))
                .map(Map.Entry::getValue)
                .toList();
    }

    private TradingStrategy require(String strategyId) {
        TradingStrategy strategy = strategiesById.get(strategyId);
        if (strategy == null) {
            throw new StrategyLifecycleException("Unknown strategy id: " + strategyId);
        }
        return strategy;
    }
}
