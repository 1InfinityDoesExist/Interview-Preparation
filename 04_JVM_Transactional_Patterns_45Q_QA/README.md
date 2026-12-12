# JVM, Transactions & Patterns — 45-Question Battery (runnable proofs)

Runnable Java that BACKS the answers in this topic's Q&A PDF. Each demo is a small `main()` that
prints a trace proving one deep-round mechanism across the six zones: JVM memory, classloading, GC,
the Java Memory Model, Spring transactions, and pattern recognition.

## Modules

- `jvmtx` — ten `main()` demos: class-init laziness & constant inlining, the failed-initializer
  disguise, thread-safe lazy singletons, ThreadLocal leaks, transaction rollback rules, propagation
  as connection arithmetic, isolation anomalies, and three pattern-recognition demos (Template
  Method + Strategy, Chain of Responsibility, State vs Strategy). Plain Java, Streams style, zero
  comments. Transactions are modeled plainly (no DB) so the mechanism is visible.

## Build

```
mvn -q -o compile
```

## Run everything

```
cd jvmtx
java -cp target/classes com.codivora.education.interview.jvmtx.AllDemos
```

Or run any single demo, e.g. `...jvmtx.PropagationDemo`.
