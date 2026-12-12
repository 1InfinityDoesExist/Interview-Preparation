package com.codivora.education.interview.staticfinal;

import java.util.Date;
import java.util.List;

public final class MutableConstantDemo {
  private MutableConstantDemo() {}

  static final Date DEADLINE = new Date(0);
  static final int[] LIMITS = {1, 2, 3};
  static final List<String> ROLES = List.of("admin", "user");

  public static void main(String[] args) {
    System.out.println(
        "=== 'static final' locks the reference, so a mutable target is a fake constant ===");
    System.out.println("  DEADLINE before -> " + DEADLINE.getTime());
    DEADLINE.setTime(999_999);
    System.out.println(
        "  DEADLINE after setTime() -> " + DEADLINE.getTime() + "   (the 'constant' changed)");

    LIMITS[0] = 99;
    System.out.println(
        "  LIMITS after LIMITS[0]=99 -> [" + LIMITS[0] + ", " + LIMITS[1] + ", " + LIMITS[2] + "]");

    System.out.println("\n=== A real constant uses an immutable type ===");
    try {
      ROLES.add("root");
    } catch (UnsupportedOperationException ex) {
      System.out.println(
          "  ROLES.add() -> UnsupportedOperationException   (List.of is truly immutable)");
    }
  }
}
