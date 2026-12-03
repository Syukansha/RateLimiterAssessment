package com.syukri.rateLimiter;

public class RateLimiterTest {

    public static void main(String[] args) {

        RateLimiterConfig config = RateLimiterConfig.defaultConfig();

        runTests(
                "SlidingWindowLogRateLimiter",
                new SlidingWindowLogRateLimiter(config)
        );

        runTests(
                "TokenBucketRateLimiter",
                new TokenBucketRateLimiter(config)
        );
    }

    private static void runTests(String name, RateLimiter limiter) {

        System.out.println(" \n=== " + name + " ===");
        int idNumber = 1;
        String userId  = String.format("%03d", idNumber);

        // Test 1: First request
        System.out.println("First request: " + limiter.allowRequest(userId));

        // Test 2: Send another 99 requests
        for (int i = 0; i < 99; i++) {
            if (limiter.allowRequest(userId)) {
                idNumber++;
            }
        }

        System.out.println("Accepted requests: " + idNumber);

        // Test 3: Request number 101
        System.out.println("101st request: " + limiter.allowRequest(userId));

        // Test 4: Retry time
        System.out.println("Retry after: " + limiter.getRetryAfterMillis(userId) +
                        " ms");
    }
}
