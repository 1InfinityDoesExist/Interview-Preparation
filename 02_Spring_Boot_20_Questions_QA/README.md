# Spring Boot — The 20 Questions (runnable proofs)

Runnable code that BACKS the answers in this topic's Q&A PDF. The container/proxy demos spin a
real Spring `ApplicationContext` so you SEE the actual Spring mechanism (not a mock of it); the
concurrency/data demos are plain Java.

## Modules

- `springqa` — nine `main()` demos across the five "machines" the PDF organizes Spring rounds by:
  the proxy (self-invocation), the container (prototype-in-singleton, lifecycle, qualifier/registry,
  conditional beans), config (property precedence), and data/concurrency (thread-pool fill order,
  oversell, N+1). Streams style, zero comments.

## Build

```
mvn -q -o compile
```

## Run everything

```
cd springqa
CP=$(mvn -q -o dependency:build-classpath -Dmdep.outputFile=/dev/stdout | tail -1)
java -cp "target/classes:$CP" com.codivora.education.interview.springqa.AllDemos
```

Or run any single demo, e.g. `...springqa.SelfInvocationDemo`.
