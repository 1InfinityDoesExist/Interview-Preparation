package com.codivora.education.interview.experiences;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public final class SplitwiseMachineCodingDemo {
  private SplitwiseMachineCodingDemo() {}

  interface SplitStrategy {
    String name();

    Map<String, Long> shares(long amountCents);
  }

  record EqualSplit(List<String> people) implements SplitStrategy {
    @Override
    public String name() {
      return "EQUAL";
    }

    @Override
    public Map<String, Long> shares(long amountCents) {
      long base = amountCents / people.size();
      long remainder = amountCents % people.size();
      Map<String, Long> result = new LinkedHashMap<>();
      IntStream.range(0, people.size())
          .forEach(i -> result.put(people.get(i), base + (i < remainder ? 1 : 0)));
      return result;
    }
  }

  record ExactSplit(Map<String, Long> exact) implements SplitStrategy {
    @Override
    public String name() {
      return "EXACT";
    }

    @Override
    public Map<String, Long> shares(long amountCents) {
      long sum = exact.values().stream().mapToLong(Long::longValue).sum();
      if (sum != amountCents) {
        throw new IllegalArgumentException("exact shares " + sum + " != amount " + amountCents);
      }
      return exact;
    }
  }

  record PercentSplit(Map<String, Integer> percents) implements SplitStrategy {
    @Override
    public String name() {
      return "PERCENT";
    }

    @Override
    public Map<String, Long> shares(long amountCents) {
      Map<String, Long> result = new LinkedHashMap<>();
      percents.forEach((person, percent) -> result.put(person, amountCents * percent / 100));
      return result;
    }
  }

  private static void printSplit(long amountCents, SplitStrategy strategy) {
    System.out.println(
        "  [" + strategy.name() + "] " + amountCents + " -> " + strategy.shares(amountCents));
  }

  private static Map<String, Long> exactShares() {
    Map<String, Long> exact = new LinkedHashMap<>();
    exact.put("alice", 5000L);
    exact.put("bob", 3000L);
    exact.put("carol", 2000L);
    return exact;
  }

  private static Map<String, Integer> percentShares() {
    Map<String, Integer> percents = new LinkedHashMap<>();
    percents.put("alice", 50);
    percents.put("bob", 30);
    percents.put("carol", 20);
    return percents;
  }

  public static void main(String[] args) {
    System.out.println("=== Machine coding: extensible Splitwise (strategy per split type) ===");
    long amount = 10_000;
    printSplit(amount, new EqualSplit(List.of("alice", "bob", "carol")));
    printSplit(amount, new ExactSplit(exactShares()));
    printSplit(amount, new PercentSplit(percentShares()));
    System.out.println(
        "  the walkthrough trap 'add a new split type' = ONE new class implementing SplitStrategy");
    System.out.println(
        "  money is integer minor units (cents); EQUAL hands the remainder cents to the first payers");
  }
}
