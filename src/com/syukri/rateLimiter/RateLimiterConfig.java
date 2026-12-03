package com.syukri.rateLimiter;

public class RateLimiterConfig {

    private final int maxRequests;
    private final long windowNanos;

    public RateLimiterConfig(
            int maxRequests,
            long windowNanos
    ) {
        if (maxRequests <= 0) {
            throw new IllegalArgumentException(
                    "Maximum requests must be positive"
            );
        }

        if (windowNanos <= 0) {
            throw new IllegalArgumentException(
                    "Window duration must be positive"
            );
        }

        this.maxRequests = maxRequests;
        this.windowNanos = windowNanos;
    }

    public int getMaxRequests() {
        return maxRequests;
    }

    public long getWindowNanos() {
        return windowNanos;
    }

    public static RateLimiterConfig defaultConfig() {
        return new RateLimiterConfig(
                100,
                60_000_000_000L
        );
    }
}
