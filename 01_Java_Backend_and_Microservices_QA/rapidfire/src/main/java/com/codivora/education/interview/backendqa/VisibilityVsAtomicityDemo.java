package com.codivora.education.interview.backendqa;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.IntStream;

public final class VisibilityVsAtomicityDemo {
  private VisibilityVsAtomicityDemo() {}

  static final class RacyCounter {
    private int value;

    void increment() {
      value++;
    }

    int value() {
      return value;
    }
  }

  private static final int THREADS = 8;
  private static final int PER_THREAD = 200_000;
  private static final int EXPECTED = THREADS * PER_THREAD;

  public static void main(String[] args) throws InterruptedException {
    RacyCounter racy = new RacyCounter();
    AtomicInteger atomic = new AtomicInteger();
    LongAdder adder = new LongAdder();

    runConcurrently(
        () -> {
          racy.increment();
          atomic.incrementAndGet();
          adder.increment();
        });

    System.out.println("=== volatile/plain ++ is visibility, not atomicity ===");
    System.out.println("  expected total       -> " + EXPECTED);
    System.out.println(
        "  plain int++ (racing) -> "
            + racy.value()
            + "   (lost updates: read-modify-write interleaves)");
    System.out.println("  AtomicInteger (CAS)  -> " + atomic.get() + "   (exact)");
    System.out.println(
        "  LongAdder (sharded)  -> " + adder.sum() + "   (exact, wins under heavy contention)");
  }

  private static void runConcurrently(Runnable step) throws InterruptedException {
    ExecutorService pool = Executors.newFixedThreadPool(THREADS);
    IntStream.range(0, THREADS)
        .forEach(t -> pool.submit(() -> IntStream.range(0, PER_THREAD).forEach(i -> step.run())));
    pool.shutdown();
    pool.awaitTermination(30, TimeUnit.SECONDS);
  }
}
