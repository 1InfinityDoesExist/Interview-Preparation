package com.codivora.education.interview.corejava;

import java.util.ArrayList;
import java.util.List;

public final class FinalSemanticsDemo {
  private FinalSemanticsDemo() {}

  public static void main(String[] args) {
    System.out.println("=== final locks the REFERENCE, not the object it points to ===");
    final List<String> tags = new ArrayList<>();
    tags.add("java");
    tags.add("interview");
    System.out.println(
        "  final List still mutated -> "
            + tags
            + "   (tags = new ArrayList<>() would NOT compile)");

    System.out.println("\n=== final on a primitive/String is a true compile-time constant ===");
    final int maxRetries = 3;
    final String appName = "codivora";
    System.out.println(
        "  maxRetries = "
            + maxRetries
            + ", appName = "
            + appName
            + "   (single assignment; reassignment is a compile error)");
    System.out.println(
        "  final also means: no method override, no subclass (String, Integer are final)");
  }
}
