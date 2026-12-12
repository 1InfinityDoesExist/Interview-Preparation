package com.codivora.education.interview.corejava;

import java.util.HashSet;
import java.util.Set;

public final class OverloadingVsOverridingDemo {
  private OverloadingVsOverridingDemo() {}

  static class Animal {
    String speak() {
      return "...";
    }
  }

  static final class Dog extends Animal {
    @Override
    String speak() {
      return "Woof";
    }
  }

  static String describe(Object value) {
    return "Object overload";
  }

  static String describe(String value) {
    return "String overload";
  }

  static final class BadPoint {
    private final int x;

    BadPoint(int x) {
      this.x = x;
    }

    public boolean equals(BadPoint other) {
      return other != null && other.x == x;
    }

    @Override
    public int hashCode() {
      return x;
    }
  }

  public static void main(String[] args) {
    System.out.println(
        "=== Overriding: chosen at RUNTIME by the actual type (dynamic dispatch) ===");
    Animal asAnimal = new Dog();
    System.out.println(
        "  Animal ref = new Dog(); speak() -> " + asAnimal.speak() + "   (Dog's version)");

    System.out.println(
        "\n=== Overloading: chosen at COMPILE time by the declared type (static dispatch) ===");
    Object declaredObject = "hello";
    System.out.println("  describe(Object ref = \"hello\") -> " + describe(declaredObject));
    System.out.println("  describe(\"hello\")               -> " + describe("hello"));

    System.out.println("\n=== The @Override trap: equals(BadPoint) OVERLOADS, never overrides ===");
    Set<BadPoint> set = new HashSet<>();
    set.add(new BadPoint(7));
    System.out.println(
        "  set.contains(new BadPoint(7)) -> "
            + set.contains(new BadPoint(7))
            + "   (Object.equals identity used; @Override would have caught the wrong signature)");
  }
}
