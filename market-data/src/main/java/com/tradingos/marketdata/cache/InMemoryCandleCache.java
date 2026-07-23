package com.tradingos.marketdata.cache;

import com.tradingos.common.domain.Candle;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.enums.CandleInterval;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCandleCache implements CandleCache {

    private final Map<CacheKey, Deque<Candle>> store = new ConcurrentHashMap<>();
    private final int maxCandlesPerKey;

    public InMemoryCandleCache(int maxCandlesPerKey) {
        if (maxCandlesPerKey <= 0) {
            throw new IllegalArgumentException("maxCandlesPerKey must be positive");
        }
        this.maxCandlesPerKey = maxCandlesPerKey;
    }

    @Override
    public synchronized void put(Instrument instrument, CandleInterval interval, Candle candle) {
        Deque<Candle> deque = store.computeIfAbsent(new CacheKey(instrument, interval), key -> new ArrayDeque<>());
        deque.addLast(candle);
        while (deque.size() > maxCandlesPerKey) {
            deque.removeFirst();
        }
    }

    @Override
    public synchronized Optional<Candle> getLatest(Instrument instrument, CandleInterval interval) {
        Deque<Candle> deque = store.get(new CacheKey(instrument, interval));
        return deque == null || deque.isEmpty() ? Optional.empty() : Optional.of(deque.peekLast());
    }

    @Override
    public synchronized List<Candle> getRecent(Instrument instrument, CandleInterval interval, int count) {
        Deque<Candle> deque = store.get(new CacheKey(instrument, interval));
        if (deque == null) {
            return List.of();
        }
        List<Candle> all = new ArrayList<>(deque);
        int fromIndex = Math.max(0, all.size() - count);
        return List.copyOf(all.subList(fromIndex, all.size()));
    }
}
