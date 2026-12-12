package com.codivora.education.interview.modern;

import java.util.ArrayList;
import java.util.List;

public final class RecordDefensiveCopyDemo {
  private RecordDefensiveCopyDemo() {}

  record LeakyOrder(String id, List<String> items) {}

  record SafeOrder(String id, List<String> items) {
    SafeOrder {
      items = List.copyOf(items);
    }
  }

  public static void main(String[] args) {
    System.out.println(
        "=== Records are only SHALLOWLY immutable: the field is final, the List is not ===");
    List<String> source = new ArrayList<>(List.of("book", "pen"));
    LeakyOrder leaky = new LeakyOrder("A-1", source);
    source.add("smuggled-in");
    leaky.items().add("smuggled-via-accessor");
    System.out.println("  leaky.items() -> " + leaky.items() + "   (mutated from outside)");

    System.out.println("\n=== A compact constructor with List.copyOf makes it truly immutable ===");
    List<String> source2 = new ArrayList<>(List.of("book", "pen"));
    SafeOrder safe = new SafeOrder("A-2", source2);
    source2.add("smuggled-in");
    System.out.println("  after mutating the constructor arg -> " + safe.items());
    try {
      safe.items().add("x");
    } catch (UnsupportedOperationException ex) {
      System.out.println(
          "  safe.items().add(...) -> UnsupportedOperationException (List.copyOf is immutable)");
    }
  }
}
