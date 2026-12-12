package com.codivora.education.interview.drills;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class NPlusOneQueryBudgetDemo {
  private NPlusOneQueryBudgetDemo() {}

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

    String findCustomer(int orderId) {
      queries.incrementAndGet();
      return "customer-of-" + orderId;
    }

    List<Order> findAllJoinFetchCustomer(int n) {
      queries.incrementAndGet();
      return IntStream.rangeClosed(1, n).mapToObj(Order::new).toList();
    }
  }

  private static final int BUDGET = 2;

  public static void main(String[] args) {
    System.out.println(
        "=== Drill L: latency grew with the data; the DB shows thousands of tiny queries ===");
    int rows = 500;

    OrderRepository lazy = new OrderRepository();
    lazy.findAll(rows).forEach(order -> lazy.findCustomer(order.id()));
    report("lazy load in a loop", lazy.queryCount(), rows);

    OrderRepository fetched = new OrderRepository();
    fetched.findAllJoinFetchCustomer(rows);
    report("JOIN FETCH / @EntityGraph", fetched.queryCount(), rows);

    System.out.println(
        "  make 'queries per request' a test assertion (budget="
            + BUDGET
            + ") and N+1 is caught in CI, not at 2am");
  }

  private static void report(String label, int queryCount, int rows) {
    String verdict = queryCount <= BUDGET ? "within budget" : "BUDGET EXCEEDED (scales with rows)";
    System.out.println(
        "  " + label + " (" + rows + " rows) -> queries=" + queryCount + "  [" + verdict + "]");
  }
}
