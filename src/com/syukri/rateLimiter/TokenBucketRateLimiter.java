package com.syukri.rateLimiter;

import java.util.concurrent.ConcurrentHashMap;

public class TokenBucketRateLimiter implements RateLimiter {

    private final int capacity;
    private final long windowNanos;
    private final double refillRatePerNano;

    private final ConcurrentHashMap<String, UserBucket>
            buckets = new ConcurrentHashMap<>();

    private static class UserBucket {
        private double tokens;
        private long lastRefillTime;

        UserBucket(int capacity, long now) {
            this.tokens = capacity;
            this.lastRefillTime = now;
        }
    }

    public TokenBucketRateLimiter(RateLimiterConfig config) {
        this(config.getMaxRequests(), config.getWindowNanos());
    }

    public TokenBucketRateLimiter(
            int capacity,
            long windowNanos
    ) {
        if (capacity <= 0 || windowNanos <= 0) {
            throw new IllegalArgumentException(
                    "Capacity and window must be positive"
            );
        }

        this.capacity = capacity;
        this.windowNanos = windowNanos;

        this.refillRatePerNano =
                (double) capacity / windowNanos;
    }

    @Override
    public boolean allowRequest(String userId) {

        validateUserId(userId);

        UserBucket bucket = buckets.computeIfAbsent(
                userId,
                key -> new UserBucket(
                        capacity,
                        System.nanoTime()
                )
        );

        synchronized (bucket) {

            refillTokens(bucket);

            if (bucket.tokens < 1.0) {
                return false;
            }

            bucket.tokens -= 1.0;

            return true;
        }
    }

    @Override
    public long getRetryAfterMillis(String userId) {

        validateUserId(userId);

        UserBucket bucket = buckets.get(userId);

        if (bucket == null) {
            return 0;
        }

        synchronized (bucket) {

            refillTokens(bucket);

            if (bucket.tokens >= 1.0) {
                return 0;
            }

            double requiredTokens = 1.0 - bucket.tokens;

            double requiredNanos =
                    requiredTokens / refillRatePerNano;

            return (long) Math.ceil(
                    requiredNanos / 1_000_000.0
            );
        }
    }

    private void refillTokens(UserBucket bucket) {

        long now = System.nanoTime();

        long elapsed = now - bucket.lastRefillTime;

        double newTokens = elapsed * refillRatePerNano;

        bucket.tokens = Math.min(
                capacity,
                bucket.tokens + newTokens
        );

        bucket.lastRefillTime = now;
    }

    private void validateUserId(String userId) {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException(
                    "User ID cannot be null or blank"
            );
        }
    }
}
