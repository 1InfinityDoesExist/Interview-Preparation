package com.codivora.education.interview.backendqa;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import java.util.stream.IntStream;

public final class RetryStormDemo {
  private RetryStormDemo() {}

  static <T> T retry(Supplier<T> action, int maxAttempts, long baseMillis) {
    RuntimeException last = null;
    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      try {
        T result = action.get();
        System.out.println("  attempt " + attempt + " -> OK");
        return result;
      } catch (RuntimeException ex) {
        last = ex;
        System.out.println(
            "  attempt "
                + attempt
                + " -> "
                + ex.getMessage()
                + "; backoff ~"
                + backoffWithJitter(attempt, baseMillis)
                + "ms");
      }
    }
    throw last;
  }

  private static long backoffWithJitter(int attempt, long baseMillis) {
    long exponential = baseMillis * (1L << (attempt - 1));
    return exponential + ThreadLocalRandom.current().nextLong(baseMillis + 1);
  }

  public static void main(String[] args) {
    System.out.println(
        "=== A. Safe retry: idempotent op, exp backoff + jitter, bounded budget ===");
    int[] calls = {0};
    Supplier<String> flaky =
        () -> {
          if (++calls[0] < 3) {
            throw new IllegalStateException("timeout");
          }
          return "done";
        };
    System.out.println("  result = " + retry(flaky, 5, 50));

    System.out.println("\n=== B. Retry amplification: stacked retries multiply into a storm ===");
    int perLayer = 3;
    int layers = 3;
    int totalCalls = IntStream.range(0, layers).map(l -> perLayer).reduce(1, (a, b) -> a * b);
    System.out.println(
        "  "
            + layers
            + " layers x "
            + perLayer
            + " retries each = "
            + totalCalls
            + " calls to a failing dependency for ONE user request");
    System.out.println("  fix: retry at ONE layer only, add a retry budget + circuit breaker");
  }
}
