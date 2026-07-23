package com.tradingos.strategyengine;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Disabled by default ({@code trading.strategy-engine.scheduler-enabled=false}) so a fresh
 * checkout never starts evaluating strategies against unseeded market data. Enable it once the
 * historical data provider is actually populated.
 */
@Component
public class StrategyEngineScheduler {

    private final StrategyEvaluationService evaluationService;
    private final StrategyEngineProperties properties;

    public StrategyEngineScheduler(StrategyEvaluationService evaluationService, StrategyEngineProperties properties) {
        this.evaluationService = evaluationService;
        this.properties = properties;
    }

    @Scheduled(cron = "${trading.strategy-engine.evaluation-cron:0 45 15 * * MON-FRI}")
    public void evaluateOnSchedule() {
        if (!properties.schedulerEnabled()) {
            return;
        }
        evaluationService.evaluateAll();
    }
}
