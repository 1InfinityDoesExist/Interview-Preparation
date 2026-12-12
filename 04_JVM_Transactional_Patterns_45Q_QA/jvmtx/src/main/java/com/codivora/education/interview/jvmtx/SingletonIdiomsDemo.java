package com.codivora.education.interview.jvmtx;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class SingletonIdiomsDemo {
  private SingletonIdiomsDemo() {}

  static final class HolderSingleton {
    static final AtomicInteger CONSTRUCTIONS = new AtomicInteger();

    private HolderSingleton() {
      CONSTRUCTIONS.incrementAndGet();
    }

    private static final class Holder {
      static final HolderSingleton INSTANCE = new HolderSingleton();
    }

    static HolderSingleton getInstance() {
      return Holder.INSTANCE;
    }
  }

  static final class DclSingleton {
    static final AtomicInteger CONSTRUCTIONS = new AtomicInteger();
    private static volatile DclSingleton instance;

    private DclSingleton() {
      CONSTRUCTIONS.incrementAndGet();
    }

    static DclSingleton getInstance() {
      DclSingleton local = instance;
      if (local == null) {
        synchronized (DclSingleton.class) {
          local = instance;
          if (local == null) {
            local = new DclSingleton();
            instance = local;
          }
        }
      }
      return local;
    }
  }

  public static void main(String[] args) throws InterruptedException {
    System.out.println(
        "=== Holder idiom: classloader guarantees once-only, thread-safe lazy init ===");
    System.out.println(
        "  before first getInstance -> constructions = " + HolderSingleton.CONSTRUCTIONS.get());
    int holderDistinct = hammer(HolderSingleton::getInstance);
    System.out.println(
        "  100 threads -> distinct instances = "
            + holderDistinct
            + ", constructions = "
            + HolderSingleton.CONSTRUCTIONS.get());

    System.out.println("\n=== Double-checked locking with a volatile field ===");
    int dclDistinct = hammer(DclSingleton::getInstance);
    System.out.println(
        "  100 threads -> distinct instances = "
            + dclDistinct
            + ", constructions = "
            + DclSingleton.CONSTRUCTIONS.get()
            + "   (volatile publishes a fully-constructed object)");
  }

  private static int hammer(java.util.function.Supplier<Object> factory)
      throws InterruptedException {
    Set<Object> instances = Collections.newSetFromMap(new ConcurrentHashMap<>());
    ExecutorService pool = Executors.newFixedThreadPool(16);
    IntStream.range(0, 100).forEach(i -> pool.submit(() -> instances.add(factory.get())));
    pool.shutdown();
    pool.awaitTermination(10, TimeUnit.SECONDS);
    return instances.size();
  }
}
