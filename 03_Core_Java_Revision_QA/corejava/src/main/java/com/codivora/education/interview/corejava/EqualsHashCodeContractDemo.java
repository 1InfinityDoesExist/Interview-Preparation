package com.codivora.education.interview.corejava;

import java.util.HashMap;
import java.util.Map;

public final class EqualsHashCodeContractDemo {
  private EqualsHashCodeContractDemo() {}

  static final class PointEqualsOnly {
    private final int x;
    private final int y;

    PointEqualsOnly(int x, int y) {
      this.x = x;
      this.y = y;
    }

    @Override
    public boolean equals(Object other) {
      return other instanceof PointEqualsOnly p && p.x == x && p.y == y;
    }
  }

  static final class PointBoth {
    private final int x;
    private final int y;

    PointBoth(int x, int y) {
      this.x = x;
      this.y = y;
    }

    @Override
    public boolean equals(Object other) {
      return other instanceof PointBoth p && p.x == x && p.y == y;
    }

    @Override
    public int hashCode() {
      return 31 * x + y;
    }
  }

  record PointRecord(int x, int y) {}

  public static void main(String[] args) {
    System.out.println("=== The vanishing HashMap key: equals without hashCode ===");
    PointEqualsOnly a = new PointEqualsOnly(2, 3);
    PointEqualsOnly b = new PointEqualsOnly(2, 3);
    Map<PointEqualsOnly, String> broken = new HashMap<>();
    broken.put(a, "stored");
    System.out.println("  a.equals(b)            -> " + a.equals(b));
    System.out.println(
        "  default hashCodes match-> "
            + (a.hashCode() == b.hashCode())
            + "   (identity hashCodes differ -> different buckets)");
    System.out.println(
        "  broken.get(b)          -> " + broken.get(b) + "   (key exists but unfindable)");

    System.out.println("\n=== Override BOTH from the same fields -> retrieval works ===");
    Map<PointBoth, String> fixed = new HashMap<>();
    fixed.put(new PointBoth(2, 3), "stored");
    System.out.println("  fixed.get(new PointBoth(2,3)) -> " + fixed.get(new PointBoth(2, 3)));

    System.out.println("\n=== Records generate equals + hashCode correctly for free ===");
    Map<PointRecord, String> byRecord = new HashMap<>();
    byRecord.put(new PointRecord(2, 3), "stored");
    System.out.println(
        "  byRecord.get(new PointRecord(2,3)) -> " + byRecord.get(new PointRecord(2, 3)));
  }
}
