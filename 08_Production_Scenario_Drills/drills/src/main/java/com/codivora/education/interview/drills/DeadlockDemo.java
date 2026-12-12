package com.codivora.education.interview.drills;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public final class DeadlockDemo {
  private DeadlockDemo() {}

  private static final Object LOCK_A = new Object();
  private static final Object LOCK_B = new Object();
  private static final Object ORDERED_LOCK_1 = new Object();
  private static final Object ORDERED_LOCK_2 = new Object();

  public static void main(String[] args) throws InterruptedException {
    System.out.println("=== Drill G: two threads take two locks in OPPOSITE order -> a cycle ===");
    CountDownLatch bothHoldOne = new CountDownLatch(2);
    Thread t1 = daemon("worker-AB", () -> lockInOrder(LOCK_A, LOCK_B, bothHoldOne));
    Thread t2 = daemon("worker-BA", () -> lockInOrder(LOCK_B, LOCK_A, bothHoldOne));
    t1.start();
    t2.start();
    bothHoldOne.await(2, TimeUnit.SECONDS);

    ThreadMXBean bean = ManagementFactory.getThreadMXBean();
    long[] deadlocked = pollForDeadlock(bean);
    if (deadlocked == null) {
      System.out.println("  no deadlock detected this run (timing)");
    } else {
      String names =
          Arrays.stream(bean.getThreadInfo(deadlocked))
              .map(info -> info.getThreadName())
              .toList()
              .toString();
      System.out.println(
          "  ThreadMXBean.findDeadlockedThreads() -> "
              + names
              + "   (the JVM names both victims; jstack does too)");
    }

    System.out.println("\n=== Fix: one global lock order (both take A then B) -> no cycle ===");
    CountDownLatch done = new CountDownLatch(2);
    daemon("fixed-1", () -> orderedWork(done)).start();
    daemon("fixed-2", () -> orderedWork(done)).start();
    boolean finished = done.await(2, TimeUnit.SECONDS);
    System.out.println(
        "  both threads completed = " + finished + "   (a deadlock victim is also safe to retry)");
  }

  private static void lockInOrder(Object first, Object second, CountDownLatch bothHoldOne) {
    synchronized (first) {
      bothHoldOne.countDown();
      sleep(100);
      synchronized (second) {
        sleep(10);
      }
    }
  }

  private static void orderedWork(CountDownLatch done) {
    synchronized (ORDERED_LOCK_1) {
      sleep(20);
      synchronized (ORDERED_LOCK_2) {
        sleep(10);
      }
    }
    done.countDown();
  }

  private static long[] pollForDeadlock(ThreadMXBean bean) {
    return java.util.stream.IntStream.range(0, 20)
        .mapToObj(
            i -> {
              long[] found = bean.findDeadlockedThreads();
              if (found == null) {
                sleep(100);
              }
              return found;
            })
        .filter(found -> found != null)
        .findFirst()
        .orElse(null);
  }

  private static Thread daemon(String name, Runnable task) {
    Thread thread = new Thread(task, name);
    thread.setDaemon(true);
    return thread;
  }

  private static void sleep(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
    }
  }
}
