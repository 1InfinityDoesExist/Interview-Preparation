package com.codivora.education.interview.springqa;

public final class AllDemos {
  private AllDemos() {}

  public static void main(String[] args) throws InterruptedException {
    section("Self-invocation bypasses the AOP proxy");
    SelfInvocationDemo.main(args);
    section("Prototype frozen inside a singleton");
    PrototypeInSingletonDemo.main(args);
    section("Bean lifecycle order");
    BeanLifecycleDemo.main(args);
    section("Qualifier / Primary / Map registry");
    QualifierRegistryDemo.main(args);
    section("@ConditionalOnMissingBean");
    ConditionalBeanDemo.main(args);
    section("Property precedence");
    PropertyPrecedenceDemo.main(args);
    section("Thread pool fill order");
    ThreadPoolFillOrderDemo.main(args);
    section("Oversell: check-then-write vs atomic update");
    OversellDemo.main(args);
    section("N+1 queries vs JOIN FETCH");
    NPlusOneDemo.main(args);
  }

  private static void section(String title) {
    System.out.println("\n########## " + title + " ##########");
  }
}
