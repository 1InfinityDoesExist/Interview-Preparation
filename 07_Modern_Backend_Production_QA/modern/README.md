# Modern Backend & Production — Runnable Demos

Each class has a `main()` that proves one modern-backend answer from the PDF. Requires JDK 21
(virtual threads, record patterns, sealed types are all final in 21).

## What each demo proves

- **`RecordDefensiveCopyDemo`** — records are only shallowly immutable: a `List` component can still
  be mutated from outside; a compact constructor with `List.copyOf` makes it truly immutable. Backs
  Q1/Q3 and the shallow-immutability eliminator.
- **`SealedPatternMatchingDemo`** — a `sealed interface PaymentResult permits ...` handled by an
  exhaustive `switch` with record deconstruction and a guarded pattern (`when amount > ...`), needing
  no `default`; plus the `instanceof` pattern that fuses check + cast + bind. Backs Q4/Q5/Q6.
- **`OptionalDisciplineDemo`** — `Optional` on return types with `map`/`orElse`/`isPresent`; a blind
  `.get()` on an empty Optional throws `NoSuchElementException` (NPE with extra steps). Backs Q8.
- **`VirtualThreadsDemo`** — 100,000 virtual threads each block 100ms and all finish in roughly one
  100ms window, because a blocking call unmounts the virtual thread from its carrier: "cheap waiting,
  not cheap work." Uses `newVirtualThreadPerTaskExecutor` (one per task, no pooling). Backs Q11/Q14.
- **`VirtualThreadPoolCeilingDemo`** — 10,000 virtual threads hit a `Semaphore(10)` standing in for a
  DB connection pool; peak concurrent DB users stays at 10. Virtual threads removed the accidental
  throttle, so you must add an intentional one (sized via Little's law). Backs Q19/appendix A8.
- **`CacheStampedeDemo`** — a hot key expires and 500 concurrent readers miss at once: naive
  cache-aside triggers hundreds of DB loads (the stampede), while `computeIfAbsent` single-flight
  triggers exactly one. Backs appendix A4.
- **`TokenBucketRateLimiterDemo`** — capacity C sets the burst and refill rate R the sustained rate:
  8 simultaneous requests get 5 allowed (burst = capacity) and 3 rejected (429); after a 1s refill of
  R tokens, the sustained rate resumes. Backs appendix A7.
- **`GracefulDegradationDemo`** — the fallback ladder: live -> stale cache -> generic default ->
  drop the optional feature, while an essential path (payment) fails honestly. Backs appendix A10.

## Run

```
mvn -q -o compile
java -cp target/classes com.codivora.education.interview.modern.AllDemos
```

Single demo: swap `AllDemos` for any `<DemoClass>`.
