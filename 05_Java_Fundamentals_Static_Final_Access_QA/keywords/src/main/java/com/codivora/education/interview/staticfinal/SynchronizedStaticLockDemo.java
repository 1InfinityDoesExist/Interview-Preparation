package com.codivora.education.interview.staticfinal;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public final class SynchronizedStaticLockDemo {
  private SynchronizedStaticLockDemo() {}

  static final class Resource {
    static synchronized void staticWork(CountDownLatch entered, CountDownLatch release) {
      enterAndWait(entered, release);
    }

    synchronized void instanceWork(CountDownLatch entered, CountDownLatch release) {
      enterAndWait(entered, release);
    }
  }

  private static void enterAndWait(CountDownLatch entered, CountDownLatch release) {
    entered.countDown();
    await(release);
  }

  public static void main(String[] args) throws InterruptedException {
    System.out.println("=== A synchronized static locks the Class object, not any instance ===");
    CountDownLatch bothEntered = new CountDownLatch(2);
    CountDownLatch release = new CountDownLatch(1);
    Resource resource = new Resource();

    Thread staticThread = new Thread(() -> Resource.staticWork(bothEntered, release));
    Thread instanceThread = new Thread(() -> resource.instanceWork(bothEntered, release));
    staticThread.start();
    instanceThread.start();

    boolean concurrent = bothEntered.await(2, TimeUnit.SECONDS);
    System.out.println("  both methods inside their synchronized block at once = " + concurrent);
    System.out.println(
        "  static locks Resource.class, instance locks the object -> different monitors, no exclusion");

    release.countDown();
    staticThread.join();
    instanceThread.join();
  }

  private static void await(CountDownLatch latch) {
    try {
      latch.await();
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
    }
  }
}
