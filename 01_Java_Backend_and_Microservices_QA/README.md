# Java Backend & Microservices — Rapid-Fire Q&A (runnable proofs)

Runnable Java that BACKS the answers in this topic's Q&A PDF. Each demo prints a trace so a
learner runs it and SEES the mechanism the interviewer is probing.

## Modules

- `rapidfire` — nine small `main()` demos, one per marquee rapid-fire concept (HashMap contract,
  Integer cache, String pool, visibility vs atomicity, thread-pool saturation, circuit breaker,
  saga + compensation, idempotency key, retry storm). Plain Java, Streams style, zero comments.

## Build

```
mvn -q -o compile
```

## Run everything

```
cd rapidfire
java -cp target/classes com.codivora.education.interview.backendqa.AllDemos
```

Or run any single demo, e.g. `...backendqa.CircuitBreakerDemo`.
