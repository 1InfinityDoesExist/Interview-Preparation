package com.codivora.education.interview.staticfinal;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public final class EffectivelyFinalCaptureDemo {
  private EffectivelyFinalCaptureDemo() {}

  public static void main(String[] args) {
    System.out.println(
        "=== Lambdas capture locals BY VALUE, so the local must be effectively final ===");
    int base = 10;
    Runnable printBase = () -> System.out.println("  captured base = " + base);
    printBase.run();
    System.out.println(
        "  (base = 20 here would make it non-effectively-final -> lambda would not compile)");

    System.out.println("\n=== The reference is final; the object's STATE can still change ===");
    int[] counter = {0};
    Runnable increment = () -> counter[0]++;
    IntStream.range(0, 5).forEach(i -> increment.run());
    System.out.println(
        "  mutated captured array via a final reference -> counter[0] = " + counter[0]);

    List<String> log = new ArrayList<>();
    Runnable record = () -> log.add("event");
    record.run();
    record.run();
    System.out.println("  mutated captured list via a final reference -> " + log);
  }
}
