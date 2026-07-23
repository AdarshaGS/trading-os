package com.tradingos.common.domain;

import com.tradingos.common.enums.SignalAction;
import com.tradingos.common.value.Price;
import java.time.Instant;
import java.util.Objects;

/**
 * The decision a {@code TradingStrategy} hands back to the strategy engine on each evaluation.
 * This is a decision, not an order — strategies never place orders directly; the execution engine
 * (Phase 2) turns an ENTER_LONG/EXIT_LONG signal into a risk-checked, sized order.
 */
public record StrategySignal(
        String strategyId,
        Instrument instrument,
        SignalAction action,
        Price suggestedStopLoss,
        Price suggestedTarget,
        String reason,
        Instant generatedAt) {

    public StrategySignal {
        Objects.requireNonNull(strategyId, "strategyId must not be null");
        Objects.requireNonNull(instrument, "instrument must not be null");
        Objects.requireNonNull(action, "action must not be null");
        Objects.requireNonNull(reason, "reason must not be null");
        Objects.requireNonNull(generatedAt, "generatedAt must not be null");
    }

    public static StrategySignal hold(String strategyId, Instrument instrument, String reason, Instant generatedAt) {
        return new StrategySignal(strategyId, instrument, SignalAction.HOLD, null, null, reason, generatedAt);
    }

    public static StrategySignal enterLong(
            String strategyId,
            Instrument instrument,
            Price suggestedStopLoss,
            Price suggestedTarget,
            String reason,
            Instant generatedAt) {
        return new StrategySignal(
                strategyId, instrument, SignalAction.ENTER_LONG, suggestedStopLoss, suggestedTarget, reason, generatedAt);
    }

    public static StrategySignal exitLong(String strategyId, Instrument instrument, String reason, Instant generatedAt) {
        return new StrategySignal(strategyId, instrument, SignalAction.EXIT_LONG, null, null, reason, generatedAt);
    }
}
