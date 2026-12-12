package com.codivora.education.interview.drills;

import java.util.ArrayList;
import java.util.List;

public final class RetryStormDemo {
  private RetryStormDemo() {}

  private static final int CAPACITY = 1000;
  private static final int BASELINE = 900;
  private static final int RETRIES = 3;
  private static final int TICKS = 5;

  public static void main(String[] args) {
    System.out.println(
        "=== Drill K: adding retries made the outage WORSE (metastable failure) ===");
    System.out.println(
        "  capacity="
            + CAPACITY
            + " req/tick, healthy baseline="
            + BASELINE
            + ", a spike at tick 1 triggers failures");

    System.out.println("\n  naive retries (every failure retries " + RETRIES + "x):");
    System.out.println("    in-flight per tick -> " + simulate(false));
    System.out.println(
        "    load stays above capacity even after the spike passes -> never recovers");

    System.out.println("\n  retry budget (retries capped at 10% of baseline) + jitter + breaker:");
    System.out.println("    in-flight per tick -> " + simulate(true));
    System.out.println("    load drops back under capacity -> recovers");

    System.out.println(
        "\n  fan-out multiplier: 3 layers x "
            + RETRIES
            + " retries each = "
            + (int) Math.pow(RETRIES, 3)
            + "x load at the bottom for ONE request");
  }

  private static List<Integer> simulate(boolean budgeted) {
    List<Integer> trace = new ArrayList<>();
    int inFlight = BASELINE + 600;
    for (int tick = 1; tick <= TICKS; tick++) {
      trace.add(inFlight);
      int processed = Math.min(inFlight, CAPACITY);
      int failed = inFlight - processed;
      int retryLoad = budgeted ? Math.min(failed * RETRIES, BASELINE / 10) : failed * RETRIES;
      inFlight = BASELINE + retryLoad;
    }
    return trace;
  }
}
