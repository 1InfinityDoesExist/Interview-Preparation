package com.codivora.education.interview.springqa;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class OversellDemo {
  private OversellDemo() {}

  static final class CheckThenWriteInventory {
    private int stock;

    CheckThenWriteInventory(int stock) {
      this.stock = stock;
    }

    boolean buy() {
      int current = stock;
      if (current <= 0) {
        return false;
      }
      Thread.yield();
      stock = current - 1;
      return true;
    }

    int remaining() {
      return stock;
    }
  }

  static final class AtomicUpdateInventory {
    private final AtomicInteger stock;

    AtomicUpdateInventory(int stock) {
      this.stock = new AtomicInteger(stock);
    }

    boolean buy() {
      while (true) {
        int current = stock.get();
        if (current <= 0) {
          return false;
        }
        if (stock.compareAndSet(current, current - 1)) {
          return true;
        }
      }
    }

    int remaining() {
      return stock.get();
    }
  }

  private static final int STOCK = 100;
  private static final int BUYERS = 400;

  public static void main(String[] args) throws InterruptedException {
    CheckThenWriteInventory racy = new CheckThenWriteInventory(STOCK);
    AtomicInteger racySold = new AtomicInteger();
    runConcurrently(
        () -> {
          if (racy.buy()) {
            racySold.incrementAndGet();
          }
        });

    AtomicUpdateInventory safe = new AtomicUpdateInventory(STOCK);
    AtomicInteger safeSold = new AtomicInteger();
    runConcurrently(
        () -> {
          if (safe.buy()) {
            safeSold.incrementAndGet();
          }
        });

    System.out.println(
        "=== Two buyers race for the last unit: check-then-write vs atomic update ===");
    System.out.println("  stock=" + STOCK + ", buyers=" + BUYERS);
    System.out.println(
        "  check-then-write -> sold="
            + racySold.get()
            + " remaining="
            + racy.remaining()
            + "   (OVERSOLD: sold exceeds the "
            + STOCK
            + " in stock; lost updates break the invariant)");
    System.out.println(
        "  atomic UPDATE .. WHERE stock>=1 -> sold="
            + safeSold.get()
            + " remaining="
            + safe.remaining()
            + "   (sold exactly the stock)");
  }

  private static void runConcurrently(Runnable buy) throws InterruptedException {
    ExecutorService pool = Executors.newFixedThreadPool(64);
    IntStream.range(0, BUYERS).forEach(i -> pool.submit(buy));
    pool.shutdown();
    pool.awaitTermination(30, TimeUnit.SECONDS);
  }
}
