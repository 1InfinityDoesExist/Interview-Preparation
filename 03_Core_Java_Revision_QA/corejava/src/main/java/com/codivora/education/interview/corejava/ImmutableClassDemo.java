package com.codivora.education.interview.corejava;

import java.util.ArrayList;
import java.util.List;

public final class ImmutableClassDemo {
  private ImmutableClassDemo() {}

  static final class LeakyPeriod {
    private final List<String> items;

    LeakyPeriod(List<String> items) {
      this.items = items;
    }

    List<String> items() {
      return items;
    }
  }

  static final class SafePeriod {
    private final List<String> items;

    SafePeriod(List<String> items) {
      this.items = List.copyOf(items);
    }

    List<String> items() {
      return List.copyOf(items);
    }
  }

  public static void main(String[] args) {
    System.out.println("=== 'Immutable' class that leaks: no defensive copies ===");
    List<String> source = new ArrayList<>(List.of("a", "b"));
    LeakyPeriod leaky = new LeakyPeriod(source);
    source.add("c-mutated-via-constructor-arg");
    leaky.items().add("d-mutated-via-getter");
    System.out.println(
        "  leaky internal state -> "
            + leaky.items()
            + "   (mutated from OUTSIDE through the shared list)");

    System.out.println("\n=== Truly immutable: defensive copy IN and OUT ===");
    List<String> source2 = new ArrayList<>(List.of("a", "b"));
    SafePeriod safe = new SafePeriod(source2);
    source2.add("c");
    System.out.println("  after mutating the constructor arg -> " + safe.items());
    try {
      safe.items().add("d");
    } catch (UnsupportedOperationException ex) {
      System.out.println(
          "  getter returns an unmodifiable copy -> add() throws UnsupportedOperationException");
    }
    System.out.println(
        "  safe internal state -> " + safe.items() + "   (unchanged; the copies broke every leak)");
  }
}
