# Rapid-Fire Q&A — Runnable Demos

Each class has a `main()` that proves one high-frequency interview answer from the PDF.

## What each demo proves

- **`HashMapContractDemo`** — the equals/hashCode contract. (A) mutating a key's hash-relevant
  field after `put` makes `get` return `null` even though the entry is still in the map;
  (B) overriding `equals` but not `hashCode` scatters equal keys into different buckets, so
  `containsKey` is `false`. Backs Q "equals/hashCode contract" and elimination trap ③.
- **`IntegerCacheDemo`** — autoboxing caches `-128..127`, so `127 == 127` is `true` but
  `128 == 128` is `false`; `equals` is always correct. Backs "== vs equals for Integers" and trap ④.
- **`StringInterningDemo`** — literals share one pooled object (`==` true), a runtime-built
  `String` is off-pool (`==` false), and `intern()` returns the pooled copy. Backs "why is String
  immutable / String pool" and "== vs equals for Strings".
- **`VisibilityVsAtomicityDemo`** — eight threads each do 200k increments. A plain `int++` loses
  updates (read-modify-write races), while `AtomicInteger` (CAS) and `LongAdder` (sharded) are
  exact. Backs "volatile vs synchronized", "AtomicInteger vs synchronized counter", trap ⑥.
- **`ThreadPoolSaturationDemo`** — (A) a bounded queue + `AbortPolicy` rejects overload (max
  in-flight = maxPool + queue); (B) an **unbounded** queue keeps the pool at core size so
  `maxPoolSize` never activates (overload hides until OOM); (C) `CallerRunsPolicy` runs overflow
  on the submitting thread as natural backpressure. Backs "ThreadPoolExecutor saturation" and trap ⑦.
- **`CircuitBreakerDemo`** — a `CLOSED -> OPEN -> HALF_OPEN -> CLOSED` state machine driven by a
  virtual clock: trips OPEN at the failure threshold, fails fast to a fallback during cool-down,
  probes in HALF_OPEN, re-opens on a failed probe, and closes on a successful one. Backs
  "circuit breaker states" and "why one slow dependency takes the service down".
- **`SagaCompensationDemo`** — forward local transactions each with a compensating action; on a
  failed step the completed steps are compensated in reverse order (refund, then release) — not a
  distributed rollback. Backs "transaction across two services" and trap ⑨ (2PC is wrong).
- **`IdempotencyKeyDemo`** — a retried POST without a key double-charges; the same idempotency key
  replays the stored result via an atomic `computeIfAbsent` (a DB unique constraint in prod), so
  the charge happens exactly once. Backs "how do you make an API idempotent" and trap ⑩.
- **`RetryStormDemo`** — (A) a safe retry: idempotent op, exponential backoff + jitter, bounded
  attempt budget; (B) retry amplification — three layers retrying three times each is 27 calls to
  a failing dependency for one request. Backs "what makes retries safe" and the retry-storm postmortem.

## Run

```
mvn -q -o compile
java -cp target/classes com.codivora.education.interview.backendqa.AllDemos
```

Single demo: `java -cp target/classes com.codivora.education.interview.backendqa.<DemoClass>`.
