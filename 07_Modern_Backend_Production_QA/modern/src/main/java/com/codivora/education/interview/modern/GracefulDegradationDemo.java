package com.codivora.education.interview.modern;

public final class GracefulDegradationDemo {
  private GracefulDegradationDemo() {}

  static String renderRecommendations(boolean liveUp, boolean staleCacheAvailable) {
    if (liveUp) {
      return "live personalized recommendations";
    }
    if (staleCacheAvailable) {
      return "stale cached recommendations (degraded, still useful)";
    }
    return "generic 'popular items' default (feature dropped, page still renders)";
  }

  static String renderPayment(boolean paymentUp) {
    if (paymentUp) {
      return "payment confirmed";
    }
    return "honest failure: payment is essential and cannot be faked (keep browsing alive)";
  }

  public static void main(String[] args) {
    System.out.println("=== Graceful degradation: serve something useful, never a blank error ===");
    System.out.println("  recs up                 -> " + renderRecommendations(true, true));
    System.out.println("  recs down, stale cache  -> " + renderRecommendations(false, true));
    System.out.println("  recs down, no cache     -> " + renderRecommendations(false, false));

    System.out.println(
        "\n=== Essential vs optional: degrade the optional, fail the essential honestly ===");
    System.out.println("  payment up   -> " + renderPayment(true));
    System.out.println("  payment down -> " + renderPayment(false));
    System.out.println(
        "  the circuit breaker DETECTS the failure; degradation DECIDES what to serve instead");
  }
}
