package com.codivora.education.interview.modern;

public final class AllDemos {
  private AllDemos() {}

  public static void main(String[] args) throws InterruptedException {
    section("Records are shallowly immutable (defensive copy)");
    RecordDefensiveCopyDemo.main(args);
    section("sealed + records + pattern-matching switch");
    SealedPatternMatchingDemo.main(args);
    section("Optional discipline");
    OptionalDisciplineDemo.main(args);
    section("Virtual threads: cheap waiting");
    VirtualThreadsDemo.main(args);
    section("Virtual threads funnel through the connection pool");
    VirtualThreadPoolCeilingDemo.main(args);
    section("Cache stampede & single-flight");
    CacheStampedeDemo.main(args);
    section("Token bucket rate limiter");
    TokenBucketRateLimiterDemo.main(args);
    section("Graceful degradation");
    GracefulDegradationDemo.main(args);
  }

  private static void section(String title) {
    System.out.println("\n########## " + title + " ##########");
  }
}
