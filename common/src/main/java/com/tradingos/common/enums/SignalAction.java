package com.tradingos.common.enums;

/** The decision a strategy hands back to the strategy engine. Strategies never place orders. */
public enum SignalAction {
    ENTER_LONG,
    EXIT_LONG,
    HOLD
}
