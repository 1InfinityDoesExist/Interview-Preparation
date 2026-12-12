package com.codivora.education.interview.jvmtx;

public final class ClassInitLazyDemo {
  private ClassInitLazyDemo() {}

  static final class Constants {
    static final int MAX = 100;

    static {
      System.out.println("  [Constants static block ran]");
    }
  }

  static final class Lazy {
    static final String VALUE = compute();

    static {
      System.out.println("  [Lazy static block ran]");
    }

    private static String compute() {
      return "computed-at-init";
    }
  }

  public static void main(String[] args) {
    System.out.println("=== Reading a compile-time constant does NOT initialize the class ===");
    System.out.println("  Constants.MAX = " + Constants.MAX);
    System.out.println(
        "  (no 'Constants static block ran' line above -> MAX was inlined; class never initialized)");

    System.out.println("\n=== Reading a runtime-computed static forces one-time init ===");
    System.out.println("  first read Lazy.VALUE = " + Lazy.VALUE);
    System.out.println(
        "  second read Lazy.VALUE = "
            + Lazy.VALUE
            + "   (no second static-block line -> init is once-only and thread-safe)");
  }
}
