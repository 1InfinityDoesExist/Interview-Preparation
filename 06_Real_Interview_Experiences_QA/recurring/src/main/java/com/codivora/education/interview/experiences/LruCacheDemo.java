package com.codivora.education.interview.experiences;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class LruCacheDemo {
  private LruCacheDemo() {}

  static final class Node<K, V> {
    K key;
    V value;
    Node<K, V> prev;
    Node<K, V> next;

    Node(K key, V value) {
      this.key = key;
      this.value = value;
    }
  }

  static final class LruCache<K, V> {
    private final int capacity;
    private final Map<K, Node<K, V>> index = new HashMap<>();
    private final Node<K, V> head = new Node<>(null, null);
    private final Node<K, V> tail = new Node<>(null, null);

    LruCache(int capacity) {
      this.capacity = capacity;
      head.next = tail;
      tail.prev = head;
    }

    V get(K key) {
      Node<K, V> node = index.get(key);
      if (node == null) {
        return null;
      }
      moveToFront(node);
      return node.value;
    }

    void put(K key, V value) {
      Node<K, V> existing = index.get(key);
      if (existing != null) {
        existing.value = value;
        moveToFront(existing);
        return;
      }
      Node<K, V> node = new Node<>(key, value);
      index.put(key, node);
      addFront(node);
      if (index.size() > capacity) {
        Node<K, V> lru = tail.prev;
        unlink(lru);
        index.remove(lru.key);
      }
    }

    List<K> keysMostRecentFirst() {
      List<K> keys = new ArrayList<>();
      for (Node<K, V> cursor = head.next; cursor != tail; cursor = cursor.next) {
        keys.add(cursor.key);
      }
      return keys;
    }

    private void addFront(Node<K, V> node) {
      node.prev = head;
      node.next = head.next;
      head.next.prev = node;
      head.next = node;
    }

    private void unlink(Node<K, V> node) {
      node.prev.next = node.next;
      node.next.prev = node.prev;
    }

    private void moveToFront(Node<K, V> node) {
      unlink(node);
      addFront(node);
    }
  }

  public static void main(String[] args) {
    System.out.println(
        "=== Hand-rolled LRU: HashMap for O(1) lookup + doubly linked list for O(1) recency ===");
    LruCache<Integer, String> cache = new LruCache<>(2);
    cache.put(1, "a");
    cache.put(2, "b");
    cache.get(1);
    cache.put(3, "c");
    System.out.println("  put 1,2; get 1 (touch); put 3 -> order=" + cache.keysMostRecentFirst());
    System.out.println(
        "  get(2) -> " + cache.get(2) + "   (2 was least-recently-used and got evicted)");
    System.out.println("  get(1) -> " + cache.get(1) + " ; get(3) -> " + cache.get(3));

    System.out.println(
        "\n=== Java's LinkedHashMap(accessOrder=true) is the same structure built in ===");
    Map<Integer, String> builtin =
        new LinkedHashMap<>(16, 0.75f, true) {
          @Override
          protected boolean removeEldestEntry(Map.Entry<Integer, String> eldest) {
            return size() > 2;
          }
        };
    builtin.put(1, "a");
    builtin.put(2, "b");
    builtin.get(1);
    builtin.put(3, "c");
    System.out.println("  same eviction -> keys=" + builtin.keySet() + " (2 evicted)");
  }
}
