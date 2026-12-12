package com.codivora.education.interview.jvmtx;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

public final class StateVsStrategyDemo {
  private StateVsStrategyDemo() {}

  enum OrderState {
    NEW,
    PAID,
    SHIPPED,
    DELIVERED;

    OrderState next() {
      return this == DELIVERED ? DELIVERED : values()[ordinal() + 1];
    }
  }

  static final class Order {
    private OrderState state = OrderState.NEW;

    OrderState state() {
      return state;
    }

    void advance() {
      state = state.next();
    }
  }

  public static void main(String[] args) {
    System.out.println("=== Strategy: the CLIENT picks one algorithm and it stays put ===");
    IntFunction<String> card = cents -> "card charged " + cents;
    IntFunction<String> wallet = cents -> "wallet debited " + cents;
    System.out.println("  chose card   -> " + card.apply(500));
    System.out.println("  chose wallet -> " + wallet.apply(500));

    System.out.println("\n=== State: the OBJECT transitions ITSELF over time ===");
    Order order = new Order();
    List<OrderState> timeline = new ArrayList<>();
    timeline.add(order.state());
    IntStream.range(0, 3)
        .forEach(
            step -> {
              order.advance();
              timeline.add(order.state());
            });
    System.out.println("  order drove its own lifecycle -> " + timeline);
    System.out.println("  Strategy: client chooses; State: the object chooses the next behavior");
  }
}
