package com.codivora.education.interview.backendqa;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class ThreadPoolSaturationDemo {
  private ThreadPoolSaturationDemo() {}

  public static void main(String[] args) throws InterruptedException {
    System.out.println(
        "=== A. Bounded queue + AbortPolicy: overload is rejected (backpressure) ===");
    AtomicInteger rejected = new AtomicInteger();
    ThreadPoolExecutor abort =
        new ThreadPoolExecutor(
            2,
            4,
            1,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(2),
            new ThreadPoolExecutor.AbortPolicy());
    IntStream.rangeClosed(1, 12)
        .forEach(
            i -> {
              try {
                abort.submit(ThreadPoolSaturationDemo::slowTask);
              } catch (RejectedExecutionException ex) {
                rejected.incrementAndGet();
              }
            });
    System.out.println(
        "  submitted 12 (core=2 max=4 queue=2) -> rejected "
            + rejected.get()
            + "   (max in flight = maxPool + queue = 6)");
    shutdown(abort);

    System.out.println(
        "\n=== B. Unbounded queue: maxPoolSize never activates (the hidden trap) ===");
    ThreadPoolExecutor unbounded =
        new ThreadPoolExecutor(2, 8, 1, TimeUnit.SECONDS, new LinkedBlockingQueue<>());
    IntStream.rangeClosed(1, 200)
        .forEach(i -> unbounded.submit(ThreadPoolSaturationDemo::slowTask));
    System.out.println(
        "  submitted 200 (core=2 max=8 unbounded) -> largestPoolSize="
            + unbounded.getLargestPoolSize()
            + "   (stuck at core; overload hides in the queue until OOM)");
    shutdown(unbounded);

    System.out.println("\n=== C. CallerRunsPolicy: the caller thread absorbs the overflow ===");
    ThreadPoolExecutor callerRuns =
        new ThreadPoolExecutor(
            1,
            1,
            1,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(1),
            new ThreadPoolExecutor.CallerRunsPolicy());
    String mainThread = Thread.currentThread().getName();
    AtomicInteger ranOnCaller = new AtomicInteger();
    IntStream.rangeClosed(1, 8)
        .forEach(
            i ->
                callerRuns.submit(
                    () -> {
                      if (Thread.currentThread().getName().equals(mainThread)) {
                        ranOnCaller.incrementAndGet();
                      }
                      slowTask();
                    }));
    System.out.println(
        "  overflow tasks run on the CALLER thread -> "
            + ranOnCaller.get()
            + "   (natural throttle: the submitter slows down)");
    shutdown(callerRuns);
  }

  private static void slowTask() {
    try {
      Thread.sleep(20);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
    }
  }

  private static void shutdown(ThreadPoolExecutor pool) throws InterruptedException {
    pool.shutdown();
    pool.awaitTermination(10, TimeUnit.SECONDS);
  }
}
