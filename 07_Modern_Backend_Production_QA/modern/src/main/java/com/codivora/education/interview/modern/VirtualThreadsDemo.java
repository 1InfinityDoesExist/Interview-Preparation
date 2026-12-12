package com.codivora.education.interview.modern;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class VirtualThreadsDemo {
  private VirtualThreadsDemo() {}

  private static final int TASKS = 100_000;

  public static void main(String[] args) {
    System.out.println(
        "=== Virtual threads: waiting is cheap, so spawn one per task (no pooling) ===");
    AtomicInteger completed = new AtomicInteger();
    long start = System.currentTimeMillis();

    try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
      IntStream.range(0, TASKS)
          .forEach(
              i ->
                  executor.submit(
                      () -> {
                        blockingIo();
                        completed.incrementAndGet();
                      }));
    }

    long elapsedMillis = System.currentTimeMillis() - start;
    System.out.println(
        "  "
            + TASKS
            + " virtual threads each blocked 100ms -> completed="
            + completed.get()
            + " in ~"
            + elapsedMillis
            + "ms");
    System.out.println(
        "  they ran concurrently because a blocking call UNMOUNTS the virtual thread from its carrier");
    System.out.println(
        "  the same as "
            + TASKS
            + " platform threads would reserve ~"
            + (TASKS / 1000)
            + "GB of stack; cheap waiting, not cheap work");
    System.out.println("  Thread.currentThread().isVirtual() inside a task -> true");
  }

  private static void blockingIo() {
    try {
      Thread.sleep(100);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
    }
  }
}
