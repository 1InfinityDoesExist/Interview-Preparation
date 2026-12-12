package com.codivora.education.interview.jvmtx;

import java.util.concurrent.ExecutionException;

public final class AllDemos {
  private AllDemos() {}

  public static void main(String[] args) throws InterruptedException, ExecutionException {
    section("Class init is lazy, once-only; constants are inlined");
    ClassInitLazyDemo.main(args);
    section("Failed static init: ExceptionInInitializerError then NoClassDefFoundError");
    InitFailureDemo.main(args);
    section("Thread-safe lazy singletons: holder idiom & volatile DCL");
    SingletonIdiomsDemo.main(args);
    section("ThreadLocal leak on pooled threads");
    ThreadLocalLeakDemo.main(args);
    section("Transaction rollback rules");
    TransactionRollbackDemo.main(args);
    section("Propagation as connection arithmetic");
    PropagationDemo.main(args);
    section("Isolation anomalies");
    IsolationAnomaliesDemo.main(args);
    section("Template Method + Strategy (JdbcTemplate)");
    TemplateMethodStrategyDemo.main(args);
    section("Chain of Responsibility (filter chain)");
    ChainOfResponsibilityDemo.main(args);
    section("State vs Strategy");
    StateVsStrategyDemo.main(args);
  }

  private static void section(String title) {
    System.out.println("\n########## " + title + " ##########");
  }
}
