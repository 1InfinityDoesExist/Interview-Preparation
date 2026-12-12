package com.codivora.education.interview.experiences;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class IdempotentChargeDemo {
  private IdempotentChargeDemo() {}

  static final class ChargeService {
    private final Map<String, String> responseByKey = new ConcurrentHashMap<>();
    private final AtomicInteger chargeCount = new AtomicInteger();

    int chargeCount() {
      return chargeCount.get();
    }

    String charge(String idempotencyKey, int cents) {
      boolean[] firstTime = {false};
      String response =
          responseByKey.computeIfAbsent(
              idempotencyKey,
              key -> {
                firstTime[0] = true;
                return "charged " + cents + " (charge #" + chargeCount.incrementAndGet() + ")";
              });
      return firstTime[0] ? response : response + " [replayed]";
    }

    String chargeWithoutKey(int cents) {
      return "charged " + cents + " (charge #" + chargeCount.incrementAndGet() + ")";
    }
  }

  public static void main(String[] args) throws InterruptedException {
    System.out.println(
        "=== Double-click: two simultaneous requests with the SAME idempotency key ===");
    ChargeService service = new ChargeService();
    String key = "intent-42";
    ExecutorService pool = Executors.newFixedThreadPool(2);
    List<Future<String>> clicks =
        IntStream.range(0, 2).mapToObj(i -> pool.submit(() -> service.charge(key, 5000))).toList();
    pool.shutdown();
    pool.awaitTermination(10, TimeUnit.SECONDS);
    clicks.forEach(f -> System.out.println("  click -> " + get(f)));
    System.out.println(
        "  total charges = "
            + service.chargeCount()
            + "   (the atomic computeIfAbsent is the unique-constraint gate: charged once)");

    System.out.println("\n=== No idempotency key: every retry charges again ===");
    ChargeService naive = new ChargeService();
    IntStream.rangeClosed(1, 3)
        .forEach(
            attempt ->
                System.out.println("  retry " + attempt + " -> " + naive.chargeWithoutKey(5000)));
    System.out.println("  total charges = " + naive.chargeCount() + "   (double/triple charge)");
  }

  private static String get(Future<String> future) {
    try {
      return future.get();
    } catch (Exception ex) {
      return "error: " + ex.getMessage();
    }
  }
}
