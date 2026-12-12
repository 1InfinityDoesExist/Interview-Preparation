package com.codivora.education.interview.springqa;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

public final class ConditionalBeanDemo {
  private ConditionalBeanDemo() {}

  interface MessageService {
    String describe();
  }

  @Configuration
  static class AutoConfig {
    @Bean
    @ConditionalOnMissingBean
    MessageService messageService() {
      return () -> "DEFAULT service (auto-configured because you defined none)";
    }
  }

  @Configuration
  static class UserConfig {
    @Bean
    MessageService myMessageService() {
      return () -> "USER service (your @Bean wins; the default backed off)";
    }
  }

  public static void main(String[] args) {
    System.out.println(
        "=== @ConditionalOnMissingBean: the default backs off when you define your own ===");
    try (var context = new AnnotationConfigApplicationContext(AutoConfig.class)) {
      System.out.println(
          "  no user bean       -> " + context.getBean(MessageService.class).describe());
    }
    try (var context = new AnnotationConfigApplicationContext(UserConfig.class, AutoConfig.class)) {
      System.out.println(
          "  user bean present  -> " + context.getBean(MessageService.class).describe());
      System.out.println(
          "  MessageService beans in context = "
              + context.getBeanNamesForType(MessageService.class).length
              + "   (only yours)");
    }
  }
}
