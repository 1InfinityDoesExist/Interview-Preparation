package com.codivora.education.interview.drills;

public final class AllDemos {
  private AllDemos() {}

  public static void main(String[] args) throws InterruptedException {
    section("Drill A: thread-pool exhaustion & the bulkhead fix");
    ThreadPoolExhaustionDemo.main(args);
    section("Drill C: connection leak drains the pool");
    ConnectionLeakDemo.main(args);
    section("Drill G: deadlock from opposite lock order");
    DeadlockDemo.main(args);
    section("Drill K: retry storm (metastable failure)");
    RetryStormDemo.main(args);
    section("Drill L: N+1 queries & a query budget");
    NPlusOneQueryBudgetDemo.main(args);
    section("Drill E: cross-user data leak");
    CrossUserDataLeakDemo.main(args);
    section("Drill D: poison message & dead-letter queue");
    PoisonMessageDlqDemo.main(args);
  }

  private static void section(String title) {
    System.out.println("\n########## " + title + " ##########");
  }
}
