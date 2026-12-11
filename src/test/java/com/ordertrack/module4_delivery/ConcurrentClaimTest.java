package com.ordertrack.module4_delivery;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 20 agents claim the same order at the same instant — exactly one must win.
 * No database or Redis needed for this test.
 */
class ConcurrentClaimTest {

    @Test
    void onlyOneAgentWinsWhenManyClaimTheSameOrderSimultaneously() throws InterruptedException {
        LockService lockService = new LockService();
        int agents = 20;
        ExecutorService pool = Executors.newFixedThreadPool(agents);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(agents);
        AtomicInteger wins = new AtomicInteger();

        for (int i = 0; i < agents; i++) {
            long agentId = i + 1;
            pool.submit(() -> {
                try {
                    startGate.await();
                    if (lockService.tryLock(999_999L, agentId, Duration.ofSeconds(30))) {
                        wins.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneGate.countDown();
                }
            });
        }

        startGate.countDown();
        assertTrue(doneGate.await(10, TimeUnit.SECONDS), "Threads did not finish in time");
        pool.shutdown();
        assertEquals(1, wins.get(), "Exactly one agent must win the lock");
    }
}
