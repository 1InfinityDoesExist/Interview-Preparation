package com.codivora.education.interview.modern;

import java.util.stream.IntStream;

public final class TokenBucketRateLimiterDemo {
  private TokenBucketRateLimiterDemo() {}

  static final class TokenBucket {
    private final double capacity;
    private final double refillPerMilli;
    private double tokens;
    private long lastRefillMillis;

    TokenBucket(double capacity, double refillPerSecond) {
      this.capacity = capacity;
      this.refillPerMilli = refillPerSecond / 1000.0;
      this.tokens = capacity;
    }

    boolean tryAcquire(long nowMillis) {
      double elapsed = nowMillis - lastRefillMillis;
      tokens = Math.min(capacity, tokens + elapsed * refillPerMilli);
      lastRefillMillis = nowMillis;
      if (tokens >= 1.0) {
        tokens -= 1.0;
        return true;
      }
      return false;
    }
  }

  public static void main(String[] args) {
    System.out.println(
        "=== Token bucket: capacity C sets the burst, refill rate R the sustained rate ===");
    TokenBucket bucket = new TokenBucket(5, 2);

    System.out.println("  t=0ms: 8 requests arrive at once (C=5, R=2/sec)");
    long allowedBurst = IntStream.rangeClosed(1, 8).filter(i -> bucket.tryAcquire(0)).count();
    System.out.println(
        "    allowed="
            + allowedBurst
            + " rejected="
            + (8 - allowedBurst)
            + " (429 + Retry-After)   -> burst capped at capacity");

    System.out.println("  t=1000ms: 4 requests arrive (bucket refilled by R*1s = 2 tokens)");
    long allowedAfter = IntStream.rangeClosed(1, 4).filter(i -> bucket.tryAcquire(1000)).count();
    System.out.println(
        "    allowed="
            + allowedAfter
            + " rejected="
            + (4 - allowedAfter)
            + "   -> sustained rate follows the refill");
    System.out.println(
        "  token bucket allows bursts; a leaky bucket smooths to a strict constant rate");
  }
}
