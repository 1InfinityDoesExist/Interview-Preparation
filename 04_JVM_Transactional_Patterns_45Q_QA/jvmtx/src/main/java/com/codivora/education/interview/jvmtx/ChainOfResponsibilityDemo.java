package com.codivora.education.interview.jvmtx;

import java.util.List;

public final class ChainOfResponsibilityDemo {
  private ChainOfResponsibilityDemo() {}

  record Request(boolean authenticated, boolean authorized) {}

  interface Filter {
    String doFilter(Request request, FilterChain chain);
  }

  static final class FilterChain {
    private final List<Filter> filters;
    private int index;

    FilterChain(List<Filter> filters) {
      this.filters = filters;
    }

    String proceed(Request request) {
      if (index < filters.size()) {
        return filters.get(index++).doFilter(request, this);
      }
      return "200 OK (reached the controller)";
    }
  }

  static final Filter AUTHENTICATION =
      (request, chain) -> request.authenticated() ? chain.proceed(request) : "401 Unauthenticated";

  static final Filter AUTHORIZATION =
      (request, chain) -> request.authorized() ? chain.proceed(request) : "403 Forbidden";

  public static void main(String[] args) {
    System.out.println(
        "=== Chain of Responsibility: ordered filters, each handles or passes along ===");
    System.out.println("  correct order [authn, authz]:");
    System.out.println(
        "    anonymous request        -> "
            + new FilterChain(List.of(AUTHENTICATION, AUTHORIZATION))
                .proceed(new Request(false, false)));
    System.out.println(
        "    logged-in, no permission -> "
            + new FilterChain(List.of(AUTHENTICATION, AUTHORIZATION))
                .proceed(new Request(true, false)));
    System.out.println(
        "    logged-in, permitted     -> "
            + new FilterChain(List.of(AUTHENTICATION, AUTHORIZATION))
                .proceed(new Request(true, true)));

    System.out.println("  wrong order [authz, authn] is a real bug:");
    System.out.println(
        "    anonymous request        -> "
            + new FilterChain(List.of(AUTHORIZATION, AUTHENTICATION))
                .proceed(new Request(false, false))
            + "   (403 instead of 401: order is the configuration surface)");
  }
}
