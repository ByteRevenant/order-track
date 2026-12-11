package com.ordertrack.module4_delivery;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MODULE 4 — Delivery Assignment (Member 4)
 *
 * LITE VERSION: in-memory lock instead of Redis.
 *
 * ConcurrentHashMap.compute() is atomic per key, so when many agents
 * claim the same order at the same instant, exactly one gets `true`.
 * Locks auto-expire after the TTL, same idea as Redis "SET NX EX".
 *
 * Limitation: this only protects ONE running copy of the app (one JVM).
 * To support several app instances, swap this class for the Redis version.
 */
@Service
public class LockService {

    private record Lock(long agentId, long expiresAtMillis) {}

    private final ConcurrentHashMap<Long, Lock> locks = new ConcurrentHashMap<>();

    public boolean tryLock(Long orderId, Long agentId, Duration ttl) {
        long now = System.currentTimeMillis();
        boolean[] won = {false};
        locks.compute(orderId, (id, existing) -> {
            if (existing == null || existing.expiresAtMillis() <= now) {
                won[0] = true;
                return new Lock(agentId, now + ttl.toMillis());
            }
            return existing;
        });
        return won[0];
    }

    public void release(Long orderId) {
        locks.remove(orderId);
    }

    public String currentHolder(Long orderId) {
        Lock l = locks.get(orderId);
        return (l == null || l.expiresAtMillis() <= System.currentTimeMillis()) ? null : String.valueOf(l.agentId());
    }
}
