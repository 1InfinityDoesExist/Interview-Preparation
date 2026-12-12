package com.codivora.education.interview.jvmtx;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class ThreadLocalLeakDemo {
  private ThreadLocalLeakDemo() {}

  private static final ThreadLocal<String> CONTEXT = new ThreadLocal<>();

  public static void main(String[] args) throws InterruptedException, ExecutionException {
    ExecutorService pool = Executors.newSingleThreadExecutor();

    System.out.println(
        "=== Leaky tasks on a pooled thread: value survives into the next request ===");
    run(pool, () -> leakyTask("request-A"));
    run(pool, () -> leakyTask("request-B"));

    System.out.println(
        "\n=== Clean tasks remove() in finally: no stale value between requests ===");
    run(pool, () -> cleanTask("request-C"));
    run(pool, () -> cleanTask("request-D"));

    pool.shutdown();
  }

  private static String leakyTask(String user) {
    String onEntry = CONTEXT.get();
    CONTEXT.set(user);
    return "  " + user + " saw on entry: " + onEntry + "  (then set, NO remove)";
  }

  private static String cleanTask(String user) {
    try {
      String onEntry = CONTEXT.get();
      CONTEXT.set(user);
      return "  " + user + " saw on entry: " + onEntry + "  (then set, remove in finally)";
    } finally {
      CONTEXT.remove();
    }
  }

  private static void run(ExecutorService pool, java.util.concurrent.Callable<String> task)
      throws InterruptedException, ExecutionException {
    Future<String> future = pool.submit(task);
    System.out.println(future.get());
  }
}
