package com.tradingos.strategyengine;

import com.tradingos.common.enums.CandleInterval;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * There is no scanner-service yet (Phase 2), so the watchlist a strategy is evaluated against is
 * a static, configured list of NSE symbols rather than a dynamically ranked candidate set.
 */
@ConfigurationProperties(prefix = "trading.strategy-engine")
public record StrategyEngineProperties(
        List<String> watchlist, CandleInterval interval, int historyLookback, boolean schedulerEnabled, String evaluationCron) {

    public StrategyEngineProperties {
        watchlist = watchlist == null ? List.of() : List.copyOf(watchlist);
        if (interval == null) {
            interval = CandleInterval.ONE_DAY;
        }
        if (historyLookback <= 0) {
            historyLookback = 50;
        }
        if (evaluationCron == null || evaluationCron.isBlank()) {
            evaluationCron = "0 45 15 * * MON-FRI";
        }
    }
}
