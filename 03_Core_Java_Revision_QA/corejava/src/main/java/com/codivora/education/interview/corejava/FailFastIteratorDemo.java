package com.codivora.education.interview.corejava;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public final class FailFastIteratorDemo {
  private FailFastIteratorDemo() {}

  public static void main(String[] args) {
    System.out.println("=== Fail-fast: structural modification during iteration -> CME ===");
    List<Integer> list = new ArrayList<>(List.of(1, 2, 3, 4, 5));
    try {
      for (Integer n : list) {
        if (n == 3) {
          list.remove(n);
        }
      }
      System.out.println("  finished without exception (unexpected)");
    } catch (ConcurrentModificationException ex) {
      System.out.println(
          "  caught ConcurrentModificationException (modCount changed under the iterator)");
    }

    System.out.println("\n=== Correct removal: removeIf (or Iterator.remove) ===");
    List<Integer> safe = new ArrayList<>(List.of(1, 2, 3, 4, 5));
    safe.removeIf(n -> n == 3);
    System.out.println("  after removeIf(n==3) -> " + safe);

    System.out.println(
        "\n=== ConcurrentHashMap is weakly consistent: no CME on concurrent put ===");
    ConcurrentHashMap<Integer, Integer> chm = new ConcurrentHashMap<>();
    chm.put(1, 1);
    chm.put(2, 2);
    chm.keySet().forEach(k -> chm.putIfAbsent(k + 100, k));
    System.out.println(
        "  iterated + inserted during iteration, size now = "
            + chm.size()
            + "   (weakly consistent, never throws CME)");
  }
}
