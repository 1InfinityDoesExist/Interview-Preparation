package com.codivora.education.interview.staticfinal;

public final class StaticHidingVsOverridingDemo {
  private StaticHidingVsOverridingDemo() {}

  static class A {
    static String s() {
      return "A.s";
    }

    String i() {
      return "A.i";
    }
  }

  static final class B extends A {
    static String s() {
      return "B.s";
    }

    @Override
    String i() {
      return "B.i";
    }
  }

  @SuppressWarnings("static-access")
  public static void main(String[] args) {
    A ab = new B();
    System.out.println("=== One line, two binding rules ===");
    System.out.println("  ab.s() [static -> declared type A]  -> " + ab.s());
    System.out.println("  ab.i() [instance -> runtime type B] -> " + ab.i());
    System.out.println(
        "  static is HIDDEN (invokestatic, no dispatch); instance is OVERRIDDEN (invokevirtual)");

    A nullRef = null;
    System.out.println("\n=== The null-instance static call ===");
    System.out.println(
        "  ((A) null).s() -> " + nullRef.s() + "   (no NPE: no instance is ever touched)");
  }
}
