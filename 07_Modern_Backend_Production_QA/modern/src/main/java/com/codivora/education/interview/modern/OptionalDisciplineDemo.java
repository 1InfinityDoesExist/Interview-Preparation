package com.codivora.education.interview.modern;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

public final class OptionalDisciplineDemo {
  private OptionalDisciplineDemo() {}

  private static final Map<String, String> USERS = Map.of("u1", "alice");

  static Optional<String> findUser(String id) {
    return Optional.ofNullable(USERS.get(id));
  }

  public static void main(String[] args) {
    System.out.println("=== Optional on return types forces the caller to confront absence ===");
    System.out.println(
        "  findUser(u1).map(String::toUpperCase).orElse(\"?\") -> "
            + findUser("u1").map(String::toUpperCase).orElse("?"));
    System.out.println(
        "  findUser(u9).orElse(\"<unknown>\")                  -> "
            + findUser("u9").orElse("<unknown>"));
    System.out.println(
        "  findUser(u9).isPresent()                          -> " + findUser("u9").isPresent());

    System.out.println(
        "\n=== Blind Optional.get() just recreates NullPointerException with extra steps ===");
    try {
      String value = findUser("u9").get();
      System.out.println("  got " + value);
    } catch (NoSuchElementException ex) {
      System.out.println(
          "  findUser(u9).get() -> NoSuchElementException (never call get() without a presence check)");
    }
  }
}
