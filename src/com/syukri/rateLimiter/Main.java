package com.syukri.rateLimiter;

import com.syukri.rateLimiter.RateLimiter;
import java.util.*;

public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.print("Which method of Rate Limiter? SlidingWindowLog(1) | TokenBucket(2): ");
        int type = input.nextInt();
        RateLimiterProcess(type);


    }
    public static void RateLimiterProcess(int type){

        Scanner input = new Scanner(System.in);
        RateLimiterConfig rateLimiterConfig = RateLimiterConfig.defaultConfig();

        enum rateLimiterType{
            SlidingWindow,
            TokenBucket,
        }
        RateLimiter rateLimiter;
        String typeRateLimiter ;

        if(type == 1) { typeRateLimiter = String.valueOf(rateLimiterType.SlidingWindow); rateLimiter = new SlidingWindowLogRateLimiter(rateLimiterConfig); }
        else {typeRateLimiter = String.valueOf(rateLimiterType.TokenBucket); rateLimiter = new TokenBucketRateLimiter(rateLimiterConfig); }

        int requests = 1;
        String userId  = String.format("%03d", requests);

        // Test 1: First request
        System.out.println("First request: " + rateLimiter.allowRequest(userId));

        // Test 2: Send another 99 requests
        for (int i = 0; i < requests; i++) {
            if (rateLimiter.allowRequest(userId)) {
                requests++;
            }
        }

        System.out.println("Accepted requests: " + requests);

        // Test 3: Request number 101
        System.out.println("101st request: " + rateLimiter.allowRequest(userId));

        // Test 4: Retry time
        System.out.println("Retry after: " + rateLimiter.getRetryAfterMillis(userId) +
                " ms");
    }
}