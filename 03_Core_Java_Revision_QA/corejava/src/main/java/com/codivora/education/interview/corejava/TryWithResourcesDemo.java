package com.codivora.education.interview.corejava;

import java.util.Arrays;

public final class TryWithResourcesDemo {
  private TryWithResourcesDemo() {}

  static final class Resource implements AutoCloseable {
    private final String name;
    private final boolean failOnClose;

    Resource(String name, boolean failOnClose) {
      this.name = name;
      this.failOnClose = failOnClose;
    }

    @Override
    public void close() {
      System.out.println("  closing " + name);
      if (failOnClose) {
        throw new IllegalStateException("close failed for " + name);
      }
    }
  }

  public static void main(String[] args) {
    System.out.println("=== try-with-resources closes in REVERSE order of opening ===");
    try (Resource first = new Resource("A", false);
        Resource second = new Resource("B", false)) {
      System.out.println("  body running with A and B open");
    }

    System.out.println(
        "\n=== Body exception is primary; close exception is SUPPRESSED, not lost ===");
    try (Resource flaky = new Resource("C", true)) {
      throw new RuntimeException("body failed");
    } catch (RuntimeException ex) {
      System.out.println("  primary    -> " + ex.getMessage());
      System.out.println(
          "  suppressed -> "
              + Arrays.toString(ex.getSuppressed())
              + "   (finally would have silently dropped this)");
    }
  }
}
