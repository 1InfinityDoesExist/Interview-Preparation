package com.codivora.education.interview.springqa;

import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

public final class QualifierRegistryDemo {
  private QualifierRegistryDemo() {}

  interface PaymentGateway {
    String name();
  }

  static final class StripeGateway implements PaymentGateway {
    @Override
    public String name() {
      return "stripe";
    }
  }

  static final class PaypalGateway implements PaymentGateway {
    @Override
    public String name() {
      return "paypal";
    }
  }

  static final class CheckoutService {
    private final PaymentGateway primary;
    private final PaymentGateway chosen;
    private final Map<String, PaymentGateway> registry;

    CheckoutService(
        PaymentGateway primary,
        @Qualifier("paypal") PaymentGateway chosen,
        Map<String, PaymentGateway> registry) {
      this.primary = primary;
      this.chosen = chosen;
      this.registry = registry;
    }
  }

  @Configuration
  static class Config {
    @Bean
    @Primary
    PaymentGateway stripe() {
      return new StripeGateway();
    }

    @Bean
    PaymentGateway paypal() {
      return new PaypalGateway();
    }

    @Bean
    CheckoutService checkout(
        PaymentGateway primary,
        @Qualifier("paypal") PaymentGateway chosen,
        Map<String, PaymentGateway> registry) {
      return new CheckoutService(primary, chosen, registry);
    }
  }

  public static void main(String[] args) {
    try (var context = new AnnotationConfigApplicationContext(Config.class)) {
      CheckoutService checkout = context.getBean(CheckoutService.class);

      System.out.println("=== Two impls of one interface: @Primary, @Qualifier, Map registry ===");
      System.out.println("  @Primary default   -> " + checkout.primary.name());
      System.out.println("  @Qualifier(paypal) -> " + checkout.chosen.name());
      System.out.println(
          "  Map<name,Gateway>  -> "
              + checkout.registry.keySet()
              + "   (strategy registry: pick by key at runtime)");
    }
  }
}
