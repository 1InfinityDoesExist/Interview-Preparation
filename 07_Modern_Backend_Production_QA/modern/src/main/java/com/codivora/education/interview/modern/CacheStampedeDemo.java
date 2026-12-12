package com.codivora.education.interview.modern;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class CacheStampedeDemo {
  private CacheStampedeDemo() {}

  private static final int READERS = 500;
  private static final String HOT_KEY = "trending";

  static final class NaiveCache {
    private final Map<String, String> cache = new ConcurrentHashMap<>();
    private final AtomicInteger dbLoads = new AtomicInteger();

    int dbLoads() {
      return dbLoads.get();
    }

    String read(String key) {
      String cached = cache.get(key);
      if (cached == null) {
        cached = expensiveLoad(dbLoads);
        cache.put(key, cached);
      }
      return cached;
    }
  }

  static final class SingleFlightCache {
    private final Map<String, String> cache = new ConcurrentHashMap<>();
    private final AtomicInteger dbLoads = new AtomicInteger();

    int dbLoads() {
      return dbLoads.get();
    }

    String read(String key) {
      return cache.computeIfAbsent(key, k -> expensiveLoad(dbLoads));
    }
  }

  public static void main(String[] args) throws InterruptedException {
    System.out.println("=== Hot key expires -> " + READERS + " concurrent misses ===");
    NaiveCache naive = new NaiveCache();
    stampede(naive::read);
    System.out.println(
        "  naive cache-aside -> DB loads = "
            + naive.dbLoads()
            + "   (the stampede: everyone missed and hit the DB at once)");

    SingleFlightCache singleFlight = new SingleFlightCache();
    stampede(singleFlight::read);
    System.out.println(
        "  single-flight (computeIfAbsent) -> DB loads = "
            + singleFlight.dbLoads()
            + "   (one recomputes, the rest wait for its result)");
    System.out.println("  also fix with TTL jitter and early/probabilistic refresh");
  }

  private static void stampede(java.util.function.Function<String, String> reader)
      throws InterruptedException {
    ExecutorService pool = Executors.newFixedThreadPool(64);
    IntStream.range(0, READERS).forEach(i -> pool.submit(() -> reader.apply(HOT_KEY)));
    pool.shutdown();
    pool.awaitTermination(30, TimeUnit.SECONDS);
  }

  private static String expensiveLoad(AtomicInteger dbLoads) {
    dbLoads.incrementAndGet();
    try {
      Thread.sleep(20);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
    }
    return "aggregated-value";
  }
}
