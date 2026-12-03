package com.syukri.rateLimiter;

public class RetryDemo {

    public static void main(String[] args) {

        // Small limit and short window
        RateLimiterConfig config = new RateLimiterConfig(
                3,
                1_000_000_000L
        );

        System.out.println("\n=== Sliding Window ===");
        runScenario(new SlidingWindowLogRateLimiter(config));

        System.out.println("\n=== Token Bucket ===");
        runScenario(new TokenBucketRateLimiter(config));
    }

    private static void runScenario(RateLimiter limiter) {

        RetryHelper retryHelper = new RetryHelper(limiter);
        String userId = "USER001";

        // limit: 3 requests allowed
        for (int i = 1; i <= 3; i++) {
            System.out.println("Request " + i + ": " + limiter.allowRequest(userId));
        }

        // Blocked the next request
        System.out.println("Request 4: " + limiter.allowRequest(userId));

        System.out.println("Retry after: " + limiter.getRetryAfterMillis(userId) + " ms");


        long start = System.nanoTime();
        boolean allowed = retryHelper.allowWithRetry(userId, 3);
        long elapsedMillis = (System.nanoTime() - start) / 1_000_000L;

        System.out.println("Request with retry: " + allowed +" (waited " + elapsedMillis + " ms)");
    }
}