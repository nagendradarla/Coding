package mocks.breaker;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Reported problems
 * (a) 🚨 One customer’s misconfigured EDR credentials made calls fail for all customers using that EDR vendor.
 * (b) During a real outage, the breaker sometimes never opens, even after hundreds of failures.
 * (c) When it does open, it closes again almost immediately, and the vendor keeps getting hammered.
 * (d) When it closes, hundreds of calls hit the vendor at once. If the vendor is still down, the breaker flips open again.
 * (e) After a few weeks, breakers open on healthy vendors after a single failure.
 * (f) Playbooks crash with NullPointerException while a breaker is open.
 */

public class VendorCircuitBreaker {
    private static final int FAILURE_THRESHOLD = 5;
    private static final long COOL_DOWN_MS = 30 * 1000;          // seconds

    private static class State {
        final AtomicInteger failures = new AtomicInteger();
        volatile boolean open;
        volatile long openedAt;
        final AtomicBoolean trialInFlight = new AtomicBoolean();
    }

    private record TenantKey(String tenantId, String vendor) {}
    private final ConcurrentHashMap<TenantKey, State> states = new ConcurrentHashMap<>();

    public <T> T call(String tenantId, String vendor, Callable<T> action) throws Exception {
        TenantKey tenantKey = new TenantKey(tenantId, vendor);
        State s = states.computeIfAbsent(tenantKey, k -> new State());
        long now = System.currentTimeMillis();
        boolean isTrial = false;
        if (s.open) {
            if (now - s.openedAt > COOL_DOWN_MS && s.trialInFlight.compareAndSet(false, true)) {
                //s.open = false;
                isTrial = true;
            } else {
                //return null;     // fail fast while open
                throw new VendorUnAvaiableException("Vendor " + vendor + " is unavailable for tenant " + tenantId);
            }
        }
        try {
            T t = action.call();
            s.failures.set(0);
            if (isTrial) {
                s.open = false;
            }
            return t;
        } catch (Exception e) {
            if (isTrial || s.failures.incrementAndGet() >= FAILURE_THRESHOLD) {
                s.open = true;
                s.openedAt = System.currentTimeMillis();
            }
            throw e;
        } finally {
            if (isTrial) {
                s.trialInFlight.compareAndSet(true, false);
            }
        }
    }

    public static class VendorUnAvaiableException extends RuntimeException {
        public VendorUnAvaiableException(String message) {
            super(message);
        }
    }
}

