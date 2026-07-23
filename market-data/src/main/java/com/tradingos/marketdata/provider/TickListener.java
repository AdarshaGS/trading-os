package com.tradingos.marketdata.provider;

import com.tradingos.common.domain.Tick;

@FunctionalInterface
public interface TickListener {
    void onTick(Tick tick);
}
