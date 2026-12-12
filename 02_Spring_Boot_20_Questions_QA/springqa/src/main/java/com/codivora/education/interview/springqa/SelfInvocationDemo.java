package com.codivora.education.interview.springqa;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.atomic.AtomicInteger;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

public final class SelfInvocationDemo {
  private SelfInvocationDemo() {}

  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.METHOD)
  @interface Audited {}

  @Aspect
  static class AuditAspect {
    private final AtomicInteger advised = new AtomicInteger();

    @Before("@annotation(com.codivora.education.interview.springqa.SelfInvocationDemo.Audited)")
    public void countAdvice() {
      advised.incrementAndGet();
    }

    int advisedCount() {
      return advised.get();
    }
  }

  static class ReportService {
    @Audited
    public void generate() {}

    public void generateViaSelf() {
      this.generate();
    }
  }

  @Configuration
  @EnableAspectJAutoProxy
  static class Config {}

  public static void main(String[] args) {
    try (var context =
        new AnnotationConfigApplicationContext(
            Config.class, AuditAspect.class, ReportService.class)) {
      ReportService service = context.getBean(ReportService.class);
      AuditAspect aspect = context.getBean(AuditAspect.class);

      System.out.println("=== AOP advice lives on the proxy; this.method() is the raw object ===");
      service.generate();
      System.out.println(
          "  external call service.generate() -> advised count = " + aspect.advisedCount());
      service.generateViaSelf();
      System.out.println(
          "  self-call this.generate() inside -> advised count = "
              + aspect.advisedCount()
              + "  (unchanged: the proxy was never re-entered)");
      System.out.println("  same failure hits @Transactional / @Async / @Cacheable identically");
    }
  }
}
