package com.codivora.education.interview.springqa;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;

public final class BeanLifecycleDemo {
  private BeanLifecycleDemo() {}

  static class Dependency {}

  static class LifecycleBean implements BeanNameAware, InitializingBean {
    @Autowired private Dependency dependency;

    LifecycleBean() {
      System.out.println(
          "  1. constructor        : dependency injected? "
              + (dependency != null)
              + "   (field injection has not run yet)");
    }

    @Override
    public void setBeanName(String name) {
      System.out.println(
          "  2. BeanNameAware      : name = "
              + name
              + "   (dependency injected? "
              + (dependency != null)
              + ")");
    }

    @PostConstruct
    void init() {
      System.out.println("  3. @PostConstruct     : dependency injected? " + (dependency != null));
    }

    @Override
    public void afterPropertiesSet() {
      System.out.println("  4. afterPropertiesSet : InitializingBean callback");
    }

    @PreDestroy
    void cleanup() {
      System.out.println("  6. @PreDestroy        : releasing resources on shutdown");
    }
  }

  @Configuration
  static class Config {}

  public static void main(String[] args) {
    System.out.println("=== Bean lifecycle order (proxies, if any, are created at step 5) ===");
    try (var context =
        new AnnotationConfigApplicationContext(
            Config.class, Dependency.class, LifecycleBean.class)) {
      context.getBean(LifecycleBean.class);
      System.out.println("  5. ready              : bean (or its proxy) live in the context");
    }
  }
}
