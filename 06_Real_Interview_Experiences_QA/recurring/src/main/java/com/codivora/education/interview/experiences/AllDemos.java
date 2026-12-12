package com.codivora.education.interview.experiences;

public final class AllDemos {
  private AllDemos() {}

  public static void main(String[] args) throws InterruptedException {
    section("LRU cache from scratch");
    LruCacheDemo.main(args);
    section("Finding a memory leak (strong vs weak references)");
    MemoryLeakDemo.main(args);
    section("Double-click to exactly-one charge (idempotency)");
    IdempotentChargeDemo.main(args);
    section("Machine coding: extensible Splitwise");
    SplitwiseMachineCodingDemo.main(args);
    section("Why the index did not help");
    IndexUsageDemo.main(args);
    section("Top-K frequent with a heap");
    TopKFrequentDemo.main(args);
  }

  private static void section(String title) {
    System.out.println("\n########## " + title + " ##########");
  }
}
