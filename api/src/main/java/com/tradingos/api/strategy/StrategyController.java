package com.tradingos.api.strategy;

import com.tradingos.common.domain.StrategySignal;
import com.tradingos.strategyengine.StrategyEvaluationService;
import com.tradingos.strategyengine.StrategyRegistry;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StrategyController {

    private final StrategyRegistry registry;
    private final StrategyEvaluationService evaluationService;

    public StrategyController(StrategyRegistry registry, StrategyEvaluationService evaluationService) {
        this.registry = registry;
        this.evaluationService = evaluationService;
    }

    @GetMapping("/strategies")
    public List<StrategyView> listStrategies() {
        return registry.listAll().stream()
                .map(metadata -> new StrategyView(metadata, registry.isActive(metadata.id())))
                .toList();
    }

    @PostMapping("/strategies/{id}/start")
    public void start(@PathVariable String id) {
        registry.start(id);
    }

    @PostMapping("/strategies/{id}/stop")
    public void stop(@PathVariable String id) {
        registry.stop(id);
    }

    /**
     * Manually triggers one evaluation cycle for every active strategy against the configured
     * watchlist and returns the resulting decisions directly — the only way to see the engine
     * produce a signal in Phase 1, since the scheduler is disabled by default and there is no
     * execution engine yet to act on a signal automatically.
     */
    @PostMapping("/strategies/evaluate")
    public List<StrategySignal> evaluateNow() {
        return evaluationService.evaluateAll();
    }
}
