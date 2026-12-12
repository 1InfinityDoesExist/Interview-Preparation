package com.codivora.education.interview.springqa;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

public final class PrototypeInSingletonDemo {
  private PrototypeInSingletonDemo() {}

  @Scope("prototype")
  static class Task {
    private static final AtomicInteger SEQUENCE = new AtomicInteger();
    private final int id = SEQUENCE.incrementAndGet();

    int id() {
      return id;
    }
  }

  static class FrozenConsumer {
    @Autowired private Task task;

    int taskId() {
      return task.id();
    }
  }

  static class FreshConsumer {
    @Autowired private ObjectProvider<Task> taskProvider;

    int nextTaskId() {
      return taskProvider.getObject().id();
    }
  }

  @Configuration
  static class Config {}

  public static void main(String[] args) {
    try (var context =
        new AnnotationConfigApplicationContext(
            Config.class, Task.class, FrozenConsumer.class, FreshConsumer.class)) {
      FrozenConsumer frozen = context.getBean(FrozenConsumer.class);
      FreshConsumer fresh = context.getBean(FreshConsumer.class);

      System.out.println(
          "=== Prototype injected into a singleton: injection is a one-time lookup ===");
      System.out.println(
          "  @Autowired Task (frozen) ids -> "
              + IntStream.rangeClosed(1, 3).mapToObj(i -> String.valueOf(frozen.taskId())).toList()
              + "   (same instance forever)");
      System.out.println(
          "  ObjectProvider.getObject() ids -> "
              + IntStream.rangeClosed(1, 3)
                  .mapToObj(i -> String.valueOf(fresh.nextTaskId()))
                  .toList()
              + "   (fresh prototype per call)");
    }
  }
}
