package com.codivora.education.interview.drills;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

public final class ThreadPoolExhaustionDemo {
  private ThreadPoolExhaustionDemo() {}

  private static final int POOL_SIZE = 4;

  public static void main(String[] args) throws InterruptedException {
    System.out.println(
        "=== Drill A: a slow dependency parks every pool thread -> fast work starves ===");
    ExecutorService shared = Executors.newFixedThreadPool(POOL_SIZE);
    IntStream.range(0, POOL_SIZE * 3).forEach(i -> shared.submit(() -> sleep(300)));
    long starvedDelay = measureStartDelay(shared);
    System.out.println(
        "  fast task on the SATURATED shared pool waited "
            + starvedDelay
            + "ms to even start   (the cascade: their slowness became our stall)");
    shutdown(shared);

    System.out.println(
        "\n=== Fix: a bulkhead (dedicated pool per dependency) isolates the fast path ===");
    ExecutorService slowPool = Executors.newFixedThreadPool(POOL_SIZE);
    ExecutorService fastPool = Executors.newFixedThreadPool(2);
    IntStream.range(0, POOL_SIZE * 3).forEach(i -> slowPool.submit(() -> sleep(300)));
    long isolatedDelay = measureStartDelay(fastPool);
    System.out.println(
        "  fast task on its OWN pool waited "
            + isolatedDelay
            + "ms   (one dependency can no longer drain the whole server)");
    shutdown(slowPool);
    shutdown(fastPool);
  }

  private static long measureStartDelay(ExecutorService pool) throws InterruptedException {
    long submittedAt = System.currentTimeMillis();
    long[] startedAt = {0};
    java.util.concurrent.CountDownLatch started = new java.util.concurrent.CountDownLatch(1);
    pool.submit(
        () -> {
          startedAt[0] = System.currentTimeMillis();
          started.countDown();
        });
    started.await(5, TimeUnit.SECONDS);
    return startedAt[0] - submittedAt;
  }

  private static void sleep(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
    }
  }

  private static void shutdown(ExecutorService pool) throws InterruptedException {
    pool.shutdown();
    pool.awaitTermination(10, TimeUnit.SECONDS);
  }
}
