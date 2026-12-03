package com.syukri.rateLimiter;

public class RetryHelper {

    private final RateLimiter rateLimiter;

    public RetryHelper(RateLimiter rateLimiter) {
        if (rateLimiter == null) {
            throw new IllegalArgumentException(
                    "Rate limiter cannot be null"
            );
        }
        this.rateLimiter = rateLimiter;
    }

    public boolean allowWithRetry(String userId, int maxRetries) {
        if (maxRetries < 0) {
            throw new IllegalArgumentException(
                    "Max retries cannot be negative"
            );
        }

        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            if (rateLimiter.allowRequest(userId)) {
                return true;
            }

            if (attempt == maxRetries) {
                break;
            }

            long waitMillis = rateLimiter.getRetryAfterMillis(userId);

            try {
                Thread.sleep(waitMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }

        return false;
    }
}