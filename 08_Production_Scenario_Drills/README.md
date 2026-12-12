# Production Scenario Drills — Debug It Live (runnable proofs)

Runnable Java that REPRODUCES the incidents in this topic's Q&A PDF. Scenario rounds grade your
diagnostic order (symptom -> hypothesis -> cheapest test -> fix -> guardrail); these demos make the
failure actually happen and then show the fix, so the mechanism is visible, not just described.

## Modules

- `drills` — seven `main()` demos that reproduce the marquee drills: thread-pool exhaustion (+
  bulkhead), a connection leak draining the pool, a real JVM deadlock detected live, a retry-storm
  metastable-failure simulation, N+1 queries with a query budget, a cross-user data leak, and a
  poison message with a dead-letter queue. Plain Java, Streams style where idiomatic (incident
  simulations keep imperative loops), zero comments.

## Build

```
mvn -q -o compile
```

## Run everything

```
cd drills
java -cp target/classes com.codivora.education.interview.drills.AllDemos
```

Or run any single drill, e.g. `...drills.DeadlockDemo`.
