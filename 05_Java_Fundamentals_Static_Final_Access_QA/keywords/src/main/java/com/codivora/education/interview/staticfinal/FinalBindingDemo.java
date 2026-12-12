package com.codivora.education.interview.staticfinal;

import java.util.ArrayList;
import java.util.List;

public final class FinalBindingDemo {
  private FinalBindingDemo() {}

  static final class Money {
    private final int cents;

    Money(int cents) {
      this.cents = cents;
    }

    int cents() {
      return cents;
    }
  }

  public static void main(String[] args) {
    System.out.println(
        "=== final locks the binding (variable / method / class), not the object ===");
    final List<String> tags = new ArrayList<>();
    tags.add("java");
    tags.add("final");
    System.out.println(
        "  final List still mutated -> " + tags + "   (tags = ... would not compile)");

    System.out.println(
        "\n=== Blank final: the compiler proves exactly-once assignment on every path ===");
    final int limit;
    if (args.length > 3) {
      limit = args.length;
    } else {
      limit = 3;
    }
    System.out.println("  blank final assigned once per path -> limit = " + limit);

    System.out.println(
        "\n=== Blank finals are how immutable classes take constructor parameters ===");
    Money money = new Money(1999);
    System.out.println("  Money.cents (private final, set in ctor) -> " + money.cents());
    System.out.println("  final method: no override; final class: no subclass (String, Integer)");
  }
}
