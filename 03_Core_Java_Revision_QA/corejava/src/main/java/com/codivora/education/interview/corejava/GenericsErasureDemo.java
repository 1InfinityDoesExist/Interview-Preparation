package com.codivora.education.interview.corejava;

import java.util.ArrayList;
import java.util.List;

public final class GenericsErasureDemo {
  private GenericsErasureDemo() {}

  @SuppressWarnings({"unchecked", "rawtypes"})
  public static void main(String[] args) {
    System.out.println("=== Generics are erased: one runtime class for every type parameter ===");
    List<String> strings = new ArrayList<>();
    List<Integer> integers = new ArrayList<>();
    System.out.println("  strings.getClass()  -> " + strings.getClass().getName());
    System.out.println("  integers.getClass() -> " + integers.getClass().getName());
    System.out.println(
        "  same runtime class  -> "
            + (strings.getClass() == integers.getClass())
            + "   (the <T> is gone; List<String>.class == List<Integer>.class)");

    System.out.println("\n=== Erasure inserts casts on read -> heap pollution surfaces late ===");
    List raw = strings;
    raw.add(42);
    System.out.println(
        "  smuggled an Integer into a List<String> via the raw type (compiles with a warning)");
    try {
      String value = strings.get(0);
      System.out.println("  read back -> " + value);
    } catch (ClassCastException ex) {
      System.out.println(
          "  read back -> ClassCastException at the use site (the synthesized cast fails)");
    }
    System.out.println("  consequences: no new T[], no T.class, no instanceof List<String>");
  }
}
