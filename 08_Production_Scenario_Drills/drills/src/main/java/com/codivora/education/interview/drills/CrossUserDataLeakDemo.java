package com.codivora.education.interview.drills;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class CrossUserDataLeakDemo {
  private CrossUserDataLeakDemo() {}

  static final class LeakySingletonService {
    private String currentUser;

    String handle(String user) {
      currentUser = user;
      sleep();
      return currentUser;
    }
  }

  static final class CacheService {
    private final Map<String, String> cache = new ConcurrentHashMap<>();

    String profileWithBadKey(String user) {
      return cache.computeIfAbsent("profile", key -> "profile-data-of-" + user);
    }

    String profileWithGoodKey(String user) {
      return cache.computeIfAbsent("profile:" + user, key -> "profile-data-of-" + user);
    }
  }

  public static void main(String[] args) throws InterruptedException {
    System.out.println(
        "=== Drill E: mutable singleton state -> concurrent requests swap users ===");
    LeakySingletonService service = new LeakySingletonService();
    AtomicInteger wrongUser = new AtomicInteger();
    ExecutorService pool = Executors.newFixedThreadPool(32);
    IntStream.range(0, 200)
        .forEach(
            i -> {
              String me = "user-" + i;
              pool.submit(
                  () -> {
                    if (!service.handle(me).equals(me)) {
                      wrongUser.incrementAndGet();
                    }
                  });
            });
    pool.shutdown();
    pool.awaitTermination(30, TimeUnit.SECONDS);
    System.out.println(
        "  requests that got back SOMEONE ELSE'S user = "
            + wrongUser.get()
            + " of 200   (a mutable field on a singleton is a shared-memory race)");

    System.out.println(
        "\n=== Cache key missing the userId -> first user poisons it for everyone ===");
    CacheService cache = new CacheService();
    System.out.println(
        "  bad key: alice -> "
            + cache.profileWithBadKey("alice")
            + " ; bob -> "
            + cache.profileWithBadKey("bob")
            + "   (bob sees alice's data)");
    System.out.println(
        "  good key: alice -> "
            + cache.profileWithGoodKey("alice")
            + " ; bob -> "
            + cache.profileWithGoodKey("bob"));
    System.out.println(
        "  SEV-1 first (stop the bleeding), then: stateless singletons + userId in every cache key");
  }

  private static void sleep() {
    try {
      Thread.sleep(1);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
    }
  }
}
