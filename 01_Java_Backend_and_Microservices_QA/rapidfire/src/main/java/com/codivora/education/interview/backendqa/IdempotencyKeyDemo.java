package com.codivora.education.interview.backendqa;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class IdempotencyKeyDemo {
  private IdempotencyKeyDemo() {}

  static final class PaymentApi {
    private final AtomicInteger serverTotalCents = new AtomicInteger();
    private final Map<String, String> resultByKey = new ConcurrentHashMap<>();

    String chargeWithoutKey(int cents) {
      return "charged " + cents + " (server total=" + serverTotalCents.addAndGet(cents) + ")";
    }

    String chargeIdempotent(String key, int cents) {
      return resultByKey.computeIfAbsent(
          key,
          k -> "charged " + cents + " (server total=" + serverTotalCents.addAndGet(cents) + ")");
    }
  }

  public static void main(String[] args) {
    System.out.println("=== A. Retried POST without an idempotency key: double charge ===");
    PaymentApi naive = new PaymentApi();
    IntStream.rangeClosed(1, 3)
        .forEach(
            attempt ->
                System.out.println("  retry " + attempt + " -> " + naive.chargeWithoutKey(100)));

    System.out.println("\n=== B. Same key replays the stored result: charged exactly once ===");
    PaymentApi safe = new PaymentApi();
    String key = "order-42-charge";
    IntStream.rangeClosed(1, 3)
        .forEach(
            attempt ->
                System.out.println(
                    "  retry " + attempt + " -> " + safe.chargeIdempotent(key, 100)));
    System.out.println(
        "  computeIfAbsent makes check-and-store atomic (a DB unique constraint in prod)");
  }
}
