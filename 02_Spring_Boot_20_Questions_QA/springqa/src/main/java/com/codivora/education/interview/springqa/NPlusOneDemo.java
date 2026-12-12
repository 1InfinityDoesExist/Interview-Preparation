package com.codivora.education.interview.springqa;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class NPlusOneDemo {
  private NPlusOneDemo() {}

  record Order(int id) {}

  static final class OrderRepository {
    private final AtomicInteger queries = new AtomicInteger();

    int queryCount() {
      return queries.get();
    }

    List<Order> findAll(int n) {
      queries.incrementAndGet();
      return IntStream.rangeClosed(1, n).mapToObj(Order::new).toList();
    }

    List<String> findLineItems(int orderId) {
      queries.incrementAndGet();
      return List.of("item-" + orderId + "-a", "item-" + orderId + "-b");
    }

    List<Order> findAllWithLineItems(int n) {
      queries.incrementAndGet();
      return IntStream.rangeClosed(1, n).mapToObj(Order::new).toList();
    }
  }

  private static final int ORDERS = 5;

  public static void main(String[] args) {
    System.out.println("=== N+1: lazy children in a loop vs a single JOIN FETCH ===");

    OrderRepository lazy = new OrderRepository();
    lazy.findAll(ORDERS).forEach(order -> lazy.findLineItems(order.id()));
    System.out.println(
        "  lazy load per order -> queries = "
            + lazy.queryCount()
            + "   (1 for orders + "
            + ORDERS
            + " for children = N+1)");

    OrderRepository fetched = new OrderRepository();
    fetched.findAllWithLineItems(ORDERS);
    System.out.println(
        "  JOIN FETCH / EntityGraph -> queries = "
            + fetched.queryCount()
            + "   (one round trip; EAGER only moves the cost to every query)");
  }
}
