package com.codivora.education.interview.corejava;

public final class AllDemos {
  private AllDemos() {}

  public static void main(String[] args) {
    section("equals/hashCode contract & the vanishing key");
    EqualsHashCodeContractDemo.main(args);
    section("Pass-by-value");
    PassByValueDemo.main(args);
    section("Fail-fast iterators & CME");
    FailFastIteratorDemo.main(args);
    section("Overloading vs overriding");
    OverloadingVsOverridingDemo.main(args);
    section("final semantics");
    FinalSemanticsDemo.main(args);
    section("Immutable class & defensive copies");
    ImmutableClassDemo.main(args);
    section("Initialization order");
    InitializationOrderDemo.main(args);
    section("Generics type erasure");
    GenericsErasureDemo.main(args);
    section("Equality traps (Integer cache, String, Double)");
    EqualityTrapsDemo.main(args);
    section("try-with-resources");
    TryWithResourcesDemo.main(args);
  }

  private static void section(String title) {
    System.out.println("\n########## " + title + " ##########");
  }
}
