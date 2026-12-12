package com.codivora.education.interview.staticfinal;

import java.lang.reflect.Field;
import java.util.Arrays;

public final class StaticNestedVsInnerDemo {
  private StaticNestedVsInnerDemo() {}

  static final class Outer {
    private int outerState = 42;

    static final class Nested {}

    final class Inner {
      int readOuter() {
        return outerState;
      }
    }
  }

  public static void main(String[] args) {
    System.out.println(
        "=== A non-static inner class secretly holds a reference to its enclosing instance ===");
    System.out.println(
        "  static nested synthetic fields -> "
            + syntheticFields(Outer.Nested.class)
            + "   (independent, namespaced top-level class)");
    System.out.println(
        "  inner class synthetic fields   -> "
            + syntheticFields(Outer.Inner.class)
            + "   (this$0 pins Outer alive -> the classic memory-leak vector)");
    System.out.println(
        "  default to static nested unless you truly need the outer instance (Effective Java 24)");
  }

  private static String syntheticFields(Class<?> type) {
    return Arrays.stream(type.getDeclaredFields())
        .filter(Field::isSynthetic)
        .map(field -> field.getName() + ":" + field.getType().getSimpleName())
        .toList()
        .toString();
  }
}
