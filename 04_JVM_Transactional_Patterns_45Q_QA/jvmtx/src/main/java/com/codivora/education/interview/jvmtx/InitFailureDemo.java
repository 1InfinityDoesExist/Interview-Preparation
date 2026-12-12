package com.codivora.education.interview.jvmtx;

public final class InitFailureDemo {
  private InitFailureDemo() {}

  static final class BrokenConfig {
    static final int SETTING = load();

    private static int load() {
      throw new IllegalStateException("config file missing");
    }
  }

  public static void main(String[] args) {
    System.out.println(
        "=== A failed static initializer disguises itself as NoClassDefFoundError ===");
    try {
      int value = BrokenConfig.SETTING;
      System.out.println("  first access -> " + value);
    } catch (Throwable first) {
      System.out.println(
          "  first access  -> "
              + first.getClass().getSimpleName()
              + " caused by "
              + first.getCause());
    }
    try {
      int value = BrokenConfig.SETTING;
      System.out.println("  second access -> " + value);
    } catch (Throwable second) {
      System.out.println(
          "  second access -> "
              + second.getClass().getSimpleName()
              + "   (the jar is present; scroll up to the original ExceptionInInitializerError)");
    }
  }
}
