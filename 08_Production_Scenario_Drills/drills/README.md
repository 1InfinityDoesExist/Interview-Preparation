# Production Scenario Drills — Runnable Demos

Each class has a `main()` that REPRODUCES one incident from the PDF and then shows the fix.

## What each demo proves

- **`ThreadPoolExhaustionDemo`** (Drill A) — a fixed pool saturated by slow-dependency tasks makes an
  unrelated fast task wait hundreds of ms just to start (the cascade); a bulkhead (a dedicated pool
  per dependency) lets the fast task start immediately. Backs Drill A.
- **`ConnectionLeakDemo`** (Drill C) — connections modeled as `Semaphore` permits: borrowing three
  without `close()` drains the pool so the next borrow times out ("connection is not available"),
  while try-with-resources sustains 20 borrow/return cycles. Backs the duration -> leaks -> size
  ladder.
- **`DeadlockDemo`** (Drill G) — two threads take two locks in opposite order and deadlock;
  `ThreadMXBean.findDeadlockedThreads()` detects and names both victims live; a single global lock
  order makes the same work complete. Backs Drill G.
- **`RetryStormDemo`** (Drill K) — a tick-by-tick simulation: naive N-times retries push in-flight
  load above capacity and it never recovers (metastable failure), while a retry budget (capped at
  10%) plus backoff/breaker brings load back under capacity. Also the fan-out multiplier. Backs Drill K.
- **`NPlusOneQueryBudgetDemo`** (Drill L) — a query-counting repository shows lazy loading in a loop
  runs 1+N queries (BUDGET EXCEEDED) while a single JOIN FETCH stays within a per-request query
  budget of 2 — the assertion that catches N+1 in CI. Backs Drill L.
- **`CrossUserDataLeakDemo`** (Drill E) — a mutable field on a "singleton" service makes concurrent
  requests return someone else's user (a shared-memory race), and a cache key missing the userId lets
  the first user poison the entry for everyone; the fix is stateless singletons + userId in every key.
  Backs Drill E (a SEV-1 severity-first drill).
- **`PoisonMessageDlqDemo`** (Drill D) — a naive consumer retries a poison message in place and
  freezes the offset so later messages never process (lag climbs forever); a retry cap + dead-letter
  queue skips it and keeps flowing. Backs Drill D.

## Run

```
mvn -q -o compile
java -cp target/classes com.codivora.education.interview.drills.AllDemos
```

Single drill: swap `AllDemos` for any `<DemoClass>`.
