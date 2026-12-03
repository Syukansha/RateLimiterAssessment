package com.syukri.rateLimiter;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

public class SlidingWindowLogRateLimiter implements RateLimiter {

    private final int maxRequests;
    private final long windowNanos;

    private final ConcurrentHashMap<String, UserWindow> userWindows = new ConcurrentHashMap<>();

    private static class UserWindow {
        private final Deque<Long> timestamps = new ArrayDeque<>();
    }

    public SlidingWindowLogRateLimiter(RateLimiterConfig config) {
        this.maxRequests = config.getMaxRequests();
        this.windowNanos = config.getWindowNanos();
    }

    @Override
    public boolean allowRequest(String userId) {
        validateUserId(userId);
        UserWindow window = userWindows.computeIfAbsent(userId, key -> new UserWindow());

        synchronized (window) {
            long now = System.nanoTime();
            removeExpiredRequests(window, now);
            if (window.timestamps.size() < maxRequests) {
                window.timestamps.addLast(now);
                return true;
            }
            return false;
        }
    }

    @Override
    public long getRetryAfterMillis(String userId) {
        validateUserId(userId);
        UserWindow window = userWindows.get(userId);
        if (window == null) {
            return 0;
        }
        synchronized (window) {
            long now = System.nanoTime();
            removeExpiredRequests(window, now);
            if (window.timestamps.size() < maxRequests) {
                return 0;
            }
            long oldestRequest = window.timestamps.peekFirst();
            long elapsed = now - oldestRequest;
            long remaining = windowNanos - elapsed;
            if (remaining <= 0) {
                return 0;
            }
            return (remaining + 999_999L) / 1_000_000L;
        }
    }

    private void removeExpiredRequests(UserWindow window, long now) {
        while (!window.timestamps.isEmpty()) {
            long oldest = window.timestamps.peekFirst();
            if (now - oldest >= windowNanos) {
                window.timestamps.removeFirst();
            } else {
                break;
            }
        }
    }

    private void validateUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException(
                    "User ID cannot be null or blank"
            );
        }
    }

}