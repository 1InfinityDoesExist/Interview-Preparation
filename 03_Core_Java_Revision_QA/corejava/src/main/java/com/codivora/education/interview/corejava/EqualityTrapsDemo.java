package com.codivora.education.interview.corejava;

public final class EqualityTrapsDemo {
  private EqualityTrapsDemo() {}

  public static void main(String[] args) {
    System.out.println("=== Integer autoboxing cache (-128..127) ===");
    Integer smallA = 127;
    Integer smallB = 127;
    Integer bigA = 128;
    Integer bigB = 128;
    System.out.println(
        "  127 == 127 -> "
            + (smallA == smallB)
            + " ; 128 == 128 -> "
            + (bigA == bigB)
            + " ; 128.equals(128) -> "
            + bigA.equals(bigB));

    System.out.println("\n=== Auto-unboxing a null wrapper -> NullPointerException ===");
    Integer nothing = null;
    try {
      int unboxed = nothing;
      System.out.println("  unboxed = " + unboxed);
    } catch (NullPointerException ex) {
      System.out.println("  int x = (Integer) null threw NullPointerException");
    }

    System.out.println("\n=== String pool vs new String vs intern ===");
    String literal = "hi";
    String constructed = new String("hi");
    System.out.println("  \"hi\" == \"hi\"            -> " + (literal == "hi"));
    System.out.println("  \"hi\" == new String(\"hi\") -> " + (literal == constructed));
    System.out.println("  \"hi\" == constructed.intern() -> " + (literal == constructed.intern()));
    System.out.println("  \"hi\".equals(new String) -> " + literal.equals(constructed));

    System.out.println("\n=== Double.equals disagrees with == on NaN and -0.0 ===");
    System.out.println(
        "  Double.NaN == Double.NaN         -> "
            + (Double.NaN == Double.NaN)
            + " ; Double.valueOf(NaN).equals(NaN) -> "
            + Double.valueOf(Double.NaN).equals(Double.NaN));
    System.out.println(
        "  0.0 == -0.0                      -> "
            + (0.0 == -0.0)
            + " ; Double.valueOf(0.0).equals(-0.0)  -> "
            + Double.valueOf(0.0).equals(-0.0));
  }
}
