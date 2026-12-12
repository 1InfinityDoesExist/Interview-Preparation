package com.codivora.education.interview.backendqa;

public final class IntegerCacheDemo {
  private IntegerCacheDemo() {}

  public static void main(String[] args) {
    Integer smallA = 127;
    Integer smallB = 127;
    Integer bigA = 128;
    Integer bigB = 128;

    System.out.println("=== Integer autoboxing cache (-128..127) ===");
    System.out.println(
        "  127 == 127          -> " + (smallA == smallB) + "    (same cached instance)");
    System.out.println(
        "  128 == 128          -> " + (bigA == bigB) + "   (outside cache -> new objects)");
    System.out.println(
        "  128.equals(128)     -> " + bigA.equals(bigB) + "    (value compare always right)");
    System.out.println("  works-in-test-fails-in-prod: small ids pass ==, larger ids break it");
  }
}
