# Rate Limiter Assessment

A pure Java implementation of per-user rate limiting, featuring two classic algorithms — **Sliding Window Log** and **Token Bucket** — behind a common interface, plus a retry helper that waits out rate-limit rejections automatically.

Built with **JDK 17**. No build tool and no external dependencies.

## Features

- **Two rate-limiting algorithms** implementing the same `RateLimiter` interface, so they are interchangeable.
- **Per-user limits** — each `userId` gets its own independent window/bucket.
- **Thread-safe** — `ConcurrentHashMap` for user lookup plus per-user synchronization.
- **Retry-after hints** — `getRetryAfterMillis(userId)` tells a caller how long to wait before the next request will be accepted.
- **Automatic retry** — `RetryHelper.allowWithRetry(userId, maxRetries)` sleeps for the suggested retry interval and retries up to a configurable number of attempts.
- **Monotonic timing** — all time calculations use `System.nanoTime()`, immune to wall-clock changes.

## Rate Limiting Algorithms

### Sliding Window Log (`SlidingWindowLogRateLimiter`)

Keeps a timestamp log (deque) of accepted requests per user. On each request it evicts timestamps older than the window, then accepts the request only if fewer than `maxRequests` remain in the window.

- Exact limiting — no boundary bursts.
- Memory grows with the number of requests kept in the window.
- Retry-after = time until the oldest logged request expires.

### Token Bucket (`TokenBucketRateLimiter`)

Each user starts with a full bucket of `capacity` tokens. Tokens refill continuously at `capacity / windowNanos` per nanosecond, capped at capacity. Each accepted request consumes one token.

- Allows short bursts up to the bucket capacity, then smooths to the refill rate.
- Constant memory per user (token count + last refill time).
- Retry-after = time until one full token has refilled.

## Project Structure

```
src/com/syukri/rateLimiter/
├── RateLimiter.java                 # Common interface: allowRequest / getRetryAfterMillis
├── RateLimiterConfig.java           # Immutable config (maxRequests, windowNanos) + defaults
├── SlidingWindowLogRateLimiter.java # Sliding window log implementation
├── TokenBucketRateLimiter.java      # Token bucket implementation
├── RetryHelper.java                 # Retry wrapper honoring retry-after hints
├── Main.java                        # Interactive console entry point
├── RateLimiterTest.java             # Plain-Java test scenarios (own main method)
└── RetryDemo.java                   # Demo of retry behavior for both algorithms
```

## Configuration

`RateLimiterConfig` takes:

| Parameter     | Meaning                                  | Default                  |
|---------------|------------------------------------------|--------------------------|
| `maxRequests` | Max requests allowed per window          | `100`                    |
| `windowNanos` | Window duration in nanoseconds           | `60_000_000_000L` (60 s) |

Both values must be positive; invalid values throw `IllegalArgumentException`. The same validation applies to user IDs (null/blank rejected).

```java
// Default: 100 requests per 60 seconds
RateLimiterConfig config = RateLimiterConfig.defaultConfig();

// Custom: 3 requests per 1 second
RateLimiterConfig config = new RateLimiterConfig(3, 1_000_000_000L);
```

## Usage

```java
RateLimiter limiter = new SlidingWindowLogRateLimiter(config);
// or: new TokenBucketRateLimiter(config);

if (limiter.allowRequest("USER001")) {
    // proceed with the request
} else {
    long waitMillis = limiter.getRetryAfterMillis("USER001");
    // wait waitMillis before trying again
}

// Or let RetryHelper handle the waiting:
RetryHelper retryHelper = new RetryHelper(limiter);
boolean allowed = retryHelper.allowWithRetry("USER001", 3); // up to 3 retries
```

## Running

Requires **JDK 17**.

1. Open the project folder in IntelliJ IDEA. The `src` directory is configured as a Sources Root.
2. Ensure JDK 17 is set under **Project Structure → SDK** (download it there if missing).
3. Run any entry point via the gutter arrow or `Shift+F10`:
   - `Main` — interactive console: choose an algorithm and request count.
   - `RateLimiterTest` — runs limit/boundary/retry-after scenarios against both algorithms.
   - `RetryDemo` — shows a blocked request being retried successfully after the retry-after delay.

## Sample Output (`RetryDemo`)

```
=== Sliding Window ===
Request 1: true
Request 2: true
Request 3: true
Request 4: false
Retry after: 999 ms
Request with retry: true (waited ~1000 ms)

=== Token Bucket ===
Request 1: true
Request 2: true
Request 3: true
Request 4: false
Retry after: 334 ms
Request with retry: true (waited ~334 ms)
```

Note: with a 3-request / 1-second config, the sliding window waits for the oldest request to expire (~1 s), while the token bucket only waits for one token to refill (~333 ms) — illustrating the behavioral difference between the two algorithms.