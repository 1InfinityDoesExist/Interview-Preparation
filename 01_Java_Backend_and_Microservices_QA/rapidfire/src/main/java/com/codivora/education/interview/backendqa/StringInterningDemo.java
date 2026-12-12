package com.codivora.education.interview.backendqa;

public final class StringInterningDemo {
  private StringInterningDemo() {}

  public static void main(String[] args) {
    String literalA = "codivora";
    String literalB = "codivora";
    String built = new StringBuilder("codi").append("vora").toString();

    System.out.println("=== String pool: literals interned, runtime-built strings are not ===");
    System.out.println(
        "  literalA == literalB        -> " + (literalA == literalB) + "   (same pooled object)");
    System.out.println(
        "  literalA == built           -> "
            + (literalA == built)
            + "  (built at runtime, off-pool)");
    System.out.println(
        "  literalA == built.intern()  -> "
            + (literalA == built.intern())
            + "   (intern() returns the pooled copy)");
    System.out.println(
        "  literalA.equals(built)      -> "
            + literalA.equals(built)
            + "   (value equal -> always use equals)");
  }
}
