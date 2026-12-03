package com.syukri.rateLimiter;

public interface RateLimiter {

    boolean allowRequest(String userId);

    long getRetryAfterMillis(String userId);
}