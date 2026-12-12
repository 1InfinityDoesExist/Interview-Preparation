package com.codivora.education.interview.backendqa;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public final class SagaCompensationDemo {
  private SagaCompensationDemo() {}

  record Step(String name, Runnable action, Runnable compensation) {}

  static final class Saga {
    private final Deque<Step> completed = new ArrayDeque<>();

    boolean run(List<Step> steps) {
      for (Step step : steps) {
        try {
          step.action().run();
          completed.push(step);
          System.out.println("  [fwd]  ok   " + step.name());
        } catch (RuntimeException ex) {
          System.out.println("  [fwd]  FAIL " + step.name() + " -> " + ex.getMessage());
          compensate();
          return false;
        }
      }
      return true;
    }

    private void compensate() {
      completed.forEach(
          step -> {
            step.compensation().run();
            System.out.println("  [comp] undo " + step.name());
          });
    }
  }

  public static void main(String[] args) {
    System.out.println("=== A. Saga succeeds: every local transaction commits ===");
    new Saga()
        .run(
            List.of(
                new Step("reserveInventory", noop(), noop()),
                new Step("chargePayment", noop(), noop()),
                new Step("createShipment", noop(), noop())));

    System.out.println("\n=== B. Saga fails at shipment: compensations run in reverse ===");
    boolean committed =
        new Saga()
            .run(
                List.of(
                    new Step("reserveInventory", noop(), noop()),
                    new Step("chargePayment", noop(), noop()),
                    new Step("createShipment", failWith("no courier capacity"), noop())));
    System.out.println(
        "  saga committed = "
            + committed
            + "   (payment refunded, then inventory released -- not a 2PC rollback)");
  }

  private static Runnable noop() {
    return () -> {};
  }

  private static Runnable failWith(String reason) {
    return () -> {
      throw new IllegalStateException(reason);
    };
  }
}
