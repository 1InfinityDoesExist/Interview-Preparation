package com.codivora.education.interview.modern;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class VirtualThreadPoolCeilingDemo {
  private VirtualThreadPoolCeilingDemo() {}

  private static final int TASKS = 10_000;
  private static final int DB_POOL = 10;

  public static void main(String[] args) {
    System.out.println("=== A million virtual threads still funnel through N DB connections ===");
    Semaphore connectionPool = new Semaphore(DB_POOL);
    AtomicInteger inFlight = new AtomicInteger();
    AtomicInteger peak = new AtomicInteger();

    try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
      IntStream.range(0, TASKS)
          .forEach(i -> executor.submit(() -> query(connectionPool, inFlight, peak)));
    }

    System.out.println(
        "  "
            + TASKS
            + " virtual threads, DB pool (semaphore) = "
            + DB_POOL
            + " -> peak concurrent DB users = "
            + peak.get());
    System.out.println(
        "  virtual threads removed the accidental throttle the thread pool used to provide;");
    System.out.println(
        "  reintroduce an INTENTIONAL one (semaphore / bulkhead), sized via Little's law");
  }

  private static void query(Semaphore pool, AtomicInteger inFlight, AtomicInteger peak) {
    try {
      pool.acquire();
      try {
        int now = inFlight.incrementAndGet();
        peak.accumulateAndGet(now, Math::max);
        Thread.sleep(2);
        inFlight.decrementAndGet();
      } finally {
        pool.release();
      }
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
    }
  }
}
