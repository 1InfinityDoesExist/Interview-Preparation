package com.codivora.education.interview.drills;

import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

public final class ConnectionLeakDemo {
  private ConnectionLeakDemo() {}

  static final class ConnectionPool {
    private final Semaphore permits;

    ConnectionPool(int size) {
      this.permits = new Semaphore(size);
    }

    int available() {
      return permits.availablePermits();
    }

    Connection borrow() {
      try {
        if (!permits.tryAcquire(200, TimeUnit.MILLISECONDS)) {
          throw new IllegalStateException(
              "connection is not available, request timed out after 200ms");
        }
      } catch (InterruptedException ex) {
        Thread.currentThread().interrupt();
        throw new IllegalStateException("interrupted");
      }
      return new Connection(permits);
    }
  }

  static final class Connection implements AutoCloseable {
    private final Semaphore permits;

    Connection(Semaphore permits) {
      this.permits = permits;
    }

    @Override
    public void close() {
      permits.release();
    }
  }

  public static void main(String[] args) {
    System.out.println(
        "=== Drill C: connections borrowed and never returned drain the pool for good ===");
    ConnectionPool leaky = new ConnectionPool(3);
    IntStream.rangeClosed(1, 3).forEach(i -> leaky.borrow());
    System.out.println("  borrowed 3 without close() -> available = " + leaky.available());
    try {
      leaky.borrow();
    } catch (IllegalStateException ex) {
      System.out.println("  4th borrow -> " + ex.getMessage() + "   (the leak, not a small pool)");
    }

    System.out.println("\n=== Fix: try-with-resources always returns the connection ===");
    ConnectionPool healthy = new ConnectionPool(3);
    IntStream.rangeClosed(1, 20)
        .forEach(
            i -> {
              try (Connection connection = healthy.borrow()) {
                doWork(connection);
              }
            });
    System.out.println(
        "  20 borrow/return cycles done -> available = "
            + healthy.available()
            + "   (ladder: duration -> leaks -> size; never size-first)");
  }

  private static void doWork(Connection connection) {
    if (connection == null) {
      throw new IllegalStateException("no connection");
    }
  }
}
