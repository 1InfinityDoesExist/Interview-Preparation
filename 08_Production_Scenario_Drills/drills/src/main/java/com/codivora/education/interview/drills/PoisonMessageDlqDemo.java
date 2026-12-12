package com.codivora.education.interview.drills;

import java.util.ArrayList;
import java.util.List;

public final class PoisonMessageDlqDemo {
  private PoisonMessageDlqDemo() {}

  private static final List<String> PARTITION = List.of("ok-1", "ok-2", "POISON", "ok-3", "ok-4");

  public static void main(String[] args) {
    System.out.println(
        "=== Drill D: a poison message freezes the offset -> lag climbs forever ===");
    List<String> processedNaive = new ArrayList<>();
    int offset = 0;
    int attempts = 0;
    while (offset < PARTITION.size() && attempts < 6) {
      String message = PARTITION.get(offset);
      attempts++;
      if (message.equals("POISON")) {
        System.out.println(
            "  offset "
                + offset
                + " '"
                + message
                + "' failed -> retried in place (attempt "
                + attempts
                + ")");
        continue;
      }
      processedNaive.add(message);
      offset++;
    }
    System.out.println(
        "  naive consumer processed "
            + processedNaive
            + " then STUCK at offset "
            + offset
            + " (ok-3, ok-4 never consumed)");

    System.out.println(
        "\n=== Fix: retry cap + dead-letter topic -> skip the poison, keep flowing ===");
    List<String> processed = new ArrayList<>();
    List<String> deadLetter = new ArrayList<>();
    PARTITION.forEach(
        message -> {
          if (message.equals("POISON")) {
            deadLetter.add(message);
            System.out.println(
                "  offset for '"
                    + message
                    + "' exceeded retry cap -> routed to DLQ, offset advances");
          } else {
            processed.add(message);
          }
        });
    System.out.println(
        "  processed="
            + processed
            + " dead-letter="
            + deadLetter
            + "   (also: slow handler creeps the offset; add consumers up to the partition count)");
  }
}
