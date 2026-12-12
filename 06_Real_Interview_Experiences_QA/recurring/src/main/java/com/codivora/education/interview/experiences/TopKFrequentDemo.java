package com.codivora.education.interview.experiences;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class TopKFrequentDemo {
  private TopKFrequentDemo() {}

  static List<String> topKFrequent(List<String> words, int k) {
    Map<String, Long> counts =
        words.stream().collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    PriorityQueue<Map.Entry<String, Long>> minHeap =
        new PriorityQueue<>(Comparator.comparingLong(Map.Entry::getValue));
    for (Map.Entry<String, Long> entry : counts.entrySet()) {
      minHeap.offer(entry);
      if (minHeap.size() > k) {
        minHeap.poll();
      }
    }
    return minHeap.stream()
        .sorted(Comparator.comparingLong((Map.Entry<String, Long> e) -> e.getValue()).reversed())
        .map(Map.Entry::getKey)
        .toList();
  }

  public static void main(String[] args) {
    List<String> words =
        List.of(
            "cache", "index", "cache", "proxy", "cache", "index", "proxy", "cache", "index",
            "retry");
    System.out.println("=== Top-K frequent with a size-k min-heap: O(n log k) ===");
    System.out.println("  words -> " + words);
    System.out.println(
        "  top 3 frequent -> "
            + topKFrequent(words, 3)
            + "   (heap keeps only k; the smallest count is evicted each time it overflows)");
  }
}
