package com.codivora.education.interview.backendqa;

import java.util.HashMap;
import java.util.Map;

public final class HashMapContractDemo {
  private HashMapContractDemo() {}

  static final class MutableKey {
    private int id;

    MutableKey(int id) {
      this.id = id;
    }

    void setId(int id) {
      this.id = id;
    }

    @Override
    public boolean equals(Object other) {
      return other instanceof MutableKey key && key.id == id;
    }

    @Override
    public int hashCode() {
      return Integer.hashCode(id);
    }
  }

  static final class BrokenKey {
    private final String name;

    BrokenKey(String name) {
      this.name = name;
    }

    @Override
    public boolean equals(Object other) {
      return other instanceof BrokenKey key && key.name.equals(name);
    }
  }

  public static void main(String[] args) {
    System.out.println("=== A. Mutating a key's hash field after insert = silent loss ===");
    Map<MutableKey, String> byKey = new HashMap<>();
    MutableKey key = new MutableKey(1);
    byKey.put(key, "order-1");
    System.out.println("  get before mutation      -> " + byKey.get(key));
    key.setId(999);
    System.out.println(
        "  get after key.setId(999) -> "
            + byKey.get(key)
            + "   (entry still present, size="
            + byKey.size()
            + ")");

    System.out.println("\n=== B. equals without hashCode = equal keys, different buckets ===");
    Map<BrokenKey, String> broken = new HashMap<>();
    broken.put(new BrokenKey("alice"), "user-1");
    BrokenKey lookAlike = new BrokenKey("alice");
    System.out.println("  equals(lookAlike)  -> " + new BrokenKey("alice").equals(lookAlike));
    System.out.println("  get(lookAlike)     -> " + broken.get(lookAlike));
    System.out.println(
        "  containsKey        -> "
            + broken.containsKey(lookAlike)
            + "   (identity hashCode scatters equal keys across buckets)");
  }
}
