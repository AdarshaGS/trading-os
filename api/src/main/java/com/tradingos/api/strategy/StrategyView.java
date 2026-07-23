package com.tradingos.api.strategy;

import com.tradingos.strategyapi.StrategyMetadata;

/** A strategy's static identity plus whether the registry currently has it active. */
public record StrategyView(StrategyMetadata metadata, boolean active) {
}
