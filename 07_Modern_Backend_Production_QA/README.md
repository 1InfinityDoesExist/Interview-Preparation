# Modern Backend & Production Q&A (runnable proofs)

Runnable Java 21 that BACKS the answers in this topic's Q&A PDF — the "2026 engineer" round on
modern language features, virtual threads, and production mechanisms. Each demo is a small `main()`
that prints a trace proving one answer.

## Modules

- `modern` — eight `main()` demos across the four modernities the PDF names: language (records,
  sealed + pattern matching, Optional), concurrency (virtual threads, the connection-pool ceiling),
  and production/ops (cache stampede + single-flight, token bucket, graceful degradation). Plain
  Java 21, Streams style, zero comments. Virtual threads run natively on JDK 21 (no preview flags).

## Build

```
mvn -q -o compile
```

## Run everything

```
cd modern
java -cp target/classes com.codivora.education.interview.modern.AllDemos
```

Or run any single demo, e.g. `...modern.VirtualThreadsDemo`.
