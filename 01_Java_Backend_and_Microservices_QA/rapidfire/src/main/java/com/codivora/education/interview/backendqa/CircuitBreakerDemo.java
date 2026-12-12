package com.codivora.education.interview.backendqa;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import java.util.stream.IntStream;

public final class CircuitBreakerDemo {
  private CircuitBreakerDemo() {}

  enum State {
    CLOSED,
    OPEN,
    HALF_OPEN
  }

  static final class CircuitBreaker {
    private final int failureThreshold;
    private final long cooldownMillis;
    private State state = State.CLOSED;
    private int consecutiveFailures;
    private long openedAt;

    CircuitBreaker(int failureThreshold, long cooldownMillis) {
      this.failureThreshold = failureThreshold;
      this.cooldownMillis = cooldownMillis;
    }

    State state() {
      return state;
    }

    <T> T call(Supplier<T> action, Supplier<T> fallback, long now) {
      if (state == State.OPEN && now - openedAt >= cooldownMillis) {
        state = State.HALF_OPEN;
      }
      if (state == State.OPEN) {
        return fallback.get();
      }
      try {
        T result = action.get();
        consecutiveFailures = 0;
        state = State.CLOSED;
        return result;
      } catch (RuntimeException ex) {
        onFailure(now);
        return fallback.get();
      }
    }

    private void onFailure(long now) {
      consecutiveFailures++;
      if (state == State.HALF_OPEN || consecutiveFailures >= failureThreshold) {
        state = State.OPEN;
        openedAt = now;
      }
    }
  }

  public static void main(String[] args) {
    CircuitBreaker breaker = new CircuitBreaker(3, 120);
    AtomicBoolean healthy = new AtomicBoolean(false);
    Supplier<String> fallback = () -> "FALLBACK(last-known)";

    System.out.println("=== Circuit breaker: CLOSED -> OPEN -> HALF_OPEN -> CLOSED ===");
    IntStream.rangeClosed(1, 10)
        .forEach(
            step -> {
              long now = step * 50L;
              if (step == 8) {
                healthy.set(true);
              }
              Supplier<String> dependency =
                  () -> {
                    if (!healthy.get()) {
                      throw new IllegalStateException("dependency down");
                    }
                    return "OK(live)";
                  };
              String before = breaker.state().name();
              String result = breaker.call(dependency, fallback, now);
              System.out.printf(
                  "  step %2d now=%3d healthy=%-5b %-9s -> %-9s result=%s%n",
                  step, now, healthy.get(), before, breaker.state().name(), result);
            });
    System.out.println("  step 3 trips OPEN; step 6 half-open probe fails and re-opens;");
    System.out.println(
        "  step 9 half-open probe succeeds and closes -> a hang became a fast failure");
  }
}
