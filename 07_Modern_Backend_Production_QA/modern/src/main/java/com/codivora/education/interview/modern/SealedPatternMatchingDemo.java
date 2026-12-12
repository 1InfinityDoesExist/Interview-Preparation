package com.codivora.education.interview.modern;

import java.util.List;

public final class SealedPatternMatchingDemo {
  private SealedPatternMatchingDemo() {}

  sealed interface PaymentResult permits Approved, Declined, Pending {}

  record Approved(long amountCents) implements PaymentResult {}

  record Declined(String reason) implements PaymentResult {}

  record Pending(String reference) implements PaymentResult {}

  static String describe(PaymentResult result) {
    return switch (result) {
      case Approved(long amount) when amount > 100_000 ->
          "approved (large: " + amount + " -> review)";
      case Approved(long amount) -> "approved " + amount;
      case Declined(String reason) -> "declined: " + reason;
      case Pending(String reference) -> "pending ref " + reference;
    };
  }

  public static void main(String[] args) {
    System.out.println(
        "=== sealed + records + pattern-matching switch = compiler-checked exhaustive handling ===");
    List<PaymentResult> results =
        List.of(
            new Approved(4_500),
            new Approved(250_000),
            new Declined("insufficient funds"),
            new Pending("psp-778"));
    results.forEach(result -> System.out.println("  " + describe(result)));
    System.out.println(
        "  no default branch needed; a new permitted type would fail to compile until handled");

    System.out.println(
        "\n=== instanceof pattern fuses check + cast + bind (kills check-then-cast drift) ===");
    Object value = new Declined("expired card");
    if (value instanceof Declined declined) {
      System.out.println("  bound directly -> reason = " + declined.reason());
    }
  }
}
