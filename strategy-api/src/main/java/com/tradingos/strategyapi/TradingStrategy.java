package com.tradingos.strategyapi;

import com.tradingos.common.domain.StrategySignal;

/**
 * The port every strategy plugin implements. The strategy engine only ever depends on this
 * interface — never on a concrete strategy class — so new strategies are added by dropping in a
 * new implementation module, not by modifying the engine.
 *
 * <p>Strategies never place orders. {@link #evaluate(StrategyContext)} returns a decision; the
 * execution engine (Phase 2) is solely responsible for turning that decision into a risk-checked,
 * sized order.
 */
public interface TradingStrategy {

    /** Called once when the strategy engine activates this strategy. */
    void initialize();

    /** Called once per evaluation cycle with the latest context; must return a decision, never place an order. */
    StrategySignal evaluate(StrategyContext context);

    /** Called once when the strategy engine deactivates this strategy. */
    void shutdown();

    /** Static identity of this strategy, available before and after initialize()/shutdown(). */
    StrategyMetadata getMetadata();
}
