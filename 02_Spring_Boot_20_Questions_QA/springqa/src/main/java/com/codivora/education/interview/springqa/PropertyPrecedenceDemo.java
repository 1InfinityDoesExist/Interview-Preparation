package com.codivora.education.interview.springqa;

import java.util.Map;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.StandardEnvironment;

public final class PropertyPrecedenceDemo {
  private PropertyPrecedenceDemo() {}

  public static void main(String[] args) {
    var environment = new StandardEnvironment();
    MutablePropertySources sources = environment.getPropertySources();
    sources.addLast(
        new MapPropertySource(
            "packagedDefaults", Map.of("server.port", "8080", "app.name", "codivora")));
    sources.addFirst(new MapPropertySource("externalFile", Map.of("server.port", "8081")));
    sources.addFirst(new MapPropertySource("osEnvironment", Map.of("server.port", "8888")));
    sources.addFirst(new MapPropertySource("commandLineArgs", Map.of("server.port", "9999")));

    System.out.println(
        "=== Property precedence: args > env > external file > packaged defaults ===");
    System.out.println(
        "  all four define server.port -> "
            + environment.getProperty("server.port")
            + "   (command-line args win)");
    sources.remove("commandLineArgs");
    System.out.println(
        "  drop args      -> server.port = "
            + environment.getProperty("server.port")
            + "   (env vars next)");
    sources.remove("osEnvironment");
    System.out.println(
        "  drop env       -> server.port = "
            + environment.getProperty("server.port")
            + "   (external file next)");
    sources.remove("externalFile");
    System.out.println(
        "  drop file      -> server.port = "
            + environment.getProperty("server.port")
            + "   (packaged default last)");
    System.out.println("  app.name (only in defaults) -> " + environment.getProperty("app.name"));
  }
}
