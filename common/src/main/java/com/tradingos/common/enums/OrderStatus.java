package com.tradingos.common.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Order lifecycle state. Transitions are restricted to {@link #canTransitionTo(OrderStatus)} so
 * that a stray or duplicate broker callback can never move an order backwards or out of a
 * terminal state.
 */
public enum OrderStatus {
    NEW,
    PENDING,
    PARTIALLY_FILLED,
    FILLED,
    CANCELLED,
    REJECTED,
    EXPIRED;

    public boolean isTerminal() {
        return this == FILLED || this == CANCELLED || this == REJECTED || this == EXPIRED;
    }

    public boolean canTransitionTo(OrderStatus next) {
        return legalNextStates().contains(next);
    }

    private Set<OrderStatus> legalNextStates() {
        return switch (this) {
            case NEW -> EnumSet.of(PENDING, REJECTED, CANCELLED);
            case PENDING -> EnumSet.of(PARTIALLY_FILLED, FILLED, CANCELLED, REJECTED, EXPIRED);
            case PARTIALLY_FILLED -> EnumSet.of(PARTIALLY_FILLED, FILLED, CANCELLED, EXPIRED);
            case FILLED, CANCELLED, REJECTED, EXPIRED -> EnumSet.noneOf(OrderStatus.class);
        };
    }
}
