package com.codivora.education.interview.springqa;

import java.util.concurrent.CountDownLatch;
import java.util.stream.IntStream;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

public final class ThreadPoolFillOrderDemo {
  private ThreadPoolFillOrderDemo() {}

  public static void main(String[] args) throws InterruptedException {
    System.out.println("=== Fill order: core threads -> queue -> grow to max -> reject ===");
    CountDownLatch gate = new CountDownLatch(1);
    ThreadPoolTaskExecutor pool = new ThreadPoolTaskExecutor();
    pool.setCorePoolSize(2);
    pool.setMaxPoolSize(4);
    pool.setQueueCapacity(3);
    pool.setThreadNamePrefix("worker-");
    pool.initialize();

    int rejected = submitBlocking(pool, gate, 8);
    System.out.println(
        "  submitted 8 (core=2 queue=3 max=4) -> live threads="
            + pool.getPoolSize()
            + " queued="
            + pool.getThreadPoolExecutor().getQueue().size()
            + " rejected="
            + rejected);
    System.out.println(
        "  first 2 fill core, next 3 wait in queue, next 2 grow to max, 8th is rejected");
    gate.countDown();
    pool.shutdown();

    System.out.println("\n=== Unbounded queue trap: maxPoolSize never engages ===");
    CountDownLatch gate2 = new CountDownLatch(1);
    ThreadPoolTaskExecutor unbounded = new ThreadPoolTaskExecutor();
    unbounded.setCorePoolSize(2);
    unbounded.setMaxPoolSize(8);
    unbounded.setQueueCapacity(Integer.MAX_VALUE);
    unbounded.initialize();
    submitBlocking(unbounded, gate2, 50);
    System.out.println(
        "  submitted 50 (core=2 max=8 unbounded) -> live threads="
            + unbounded.getPoolSize()
            + "   (stuck at core; queue grows unbounded until OOM)");
    gate2.countDown();
    unbounded.shutdown();
  }

  private static int submitBlocking(ThreadPoolTaskExecutor pool, CountDownLatch gate, int tasks)
      throws InterruptedException {
    int[] rejected = {0};
    IntStream.rangeClosed(1, tasks)
        .forEach(
            i -> {
              try {
                pool.execute(() -> await(gate));
              } catch (TaskRejectedException ex) {
                rejected[0]++;
              }
            });
    Thread.sleep(50);
    return rejected[0];
  }

  private static void await(CountDownLatch gate) {
    try {
      gate.await();
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
    }
  }
}
