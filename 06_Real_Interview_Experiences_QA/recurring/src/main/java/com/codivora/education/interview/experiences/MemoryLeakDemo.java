package com.codivora.education.interview.experiences;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.stream.IntStream;

public final class MemoryLeakDemo {
  private MemoryLeakDemo() {}

  public static void main(String[] args) {
    System.out.println("=== A leak = objects still REACHABLE but useless; GC cannot free them ===");
    Map<Object, String> strongCache = new HashMap<>();
    WeakHashMap<Object, String> weakCache = new WeakHashMap<>();

    IntStream.range(0, 1000).forEach(i -> strongCache.put(new Object(), "session"));
    IntStream.range(0, 1000).forEach(i -> weakCache.put(new Object(), "session"));

    System.out.println("  after inserting 1000 entries each (only the maps hold the keys now):");
    System.out.println(
        "    strong HashMap size = "
            + strongCache.size()
            + "   (the map holds keys strongly -> nothing can be collected)");

    forceGc();

    System.out.println(
        "    weak WeakHashMap size = "
            + weakCache.size()
            + "   (keys were only weakly held -> GC reclaimed them)");
    System.out.println(
        "  unbounded static cache = the classic leak; fix with eviction / TTL / WeakHashMap");
  }

  private static void forceGc() {
    IntStream.range(0, 3)
        .forEach(
            i -> {
              System.gc();
              try {
                Thread.sleep(50);
              } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
              }
            });
  }
}
