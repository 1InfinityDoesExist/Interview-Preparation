package com.codivora.education.interview.backendqa;

public final class AllDemos {
  private AllDemos() {}

  public static void main(String[] args) throws InterruptedException {
    section("HashMap & equals/hashCode contract");
    HashMapContractDemo.main(args);
    section("Integer autoboxing cache");
    IntegerCacheDemo.main(args);
    section("String pool & interning");
    StringInterningDemo.main(args);
    section("Visibility vs atomicity");
    VisibilityVsAtomicityDemo.main(args);
    section("Thread pool saturation & backpressure");
    ThreadPoolSaturationDemo.main(args);
    section("Circuit breaker state machine");
    CircuitBreakerDemo.main(args);
    section("Saga with compensations");
    SagaCompensationDemo.main(args);
    section("Idempotency key");
    IdempotencyKeyDemo.main(args);
    section("Retry storm & amplification");
    RetryStormDemo.main(args);
  }

  private static void section(String title) {
    System.out.println("\n########## " + title + " ##########");
  }
}
