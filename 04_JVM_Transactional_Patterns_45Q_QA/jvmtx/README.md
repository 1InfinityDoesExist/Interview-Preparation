# JVM, Transactions & Patterns — Runnable Demos

Each class has a `main()` that proves one deep-round answer from the PDF.

## What each demo proves

- **`ClassInitLazyDemo`** — reading a `static final int` compile-time constant does NOT initialize
  its class (the value is inlined, so the static block never runs); reading a runtime-computed static
  triggers initialization exactly once. Backs Q5 (load-link-init) and the holder-idiom foundation.
- **`InitFailureDemo`** — a static initializer that throws makes the FIRST access fail with
  `ExceptionInInitializerError` and every LATER access fail with `NoClassDefFoundError` on a class
  whose jar is present — the disguise that sends people hunting a missing jar. Backs Q8.
- **`SingletonIdiomsDemo`** — 100 threads hammer both the holder-class idiom (classloader guarantees
  once-only, thread-safe lazy init) and a `volatile` double-checked-locking singleton; each yields a
  single distinct instance and a single construction. Backs Q27.
- **`ThreadLocalLeakDemo`** — on a single pooled thread, a task that sets a `ThreadLocal` without
  `remove()` leaks its value into the NEXT task; tasks that `remove()` in a `finally` leave no stale
  value. Backs Q30.
- **`TransactionRollbackDemo`** — a template that (like a Spring proxy) only sees exceptions that
  escape the method: normal return commits, an unchecked exception rolls back, a checked exception
  COMMITS by default, and a swallowed exception COMMITS — the two silent ways bad data persists.
  Backs Q36.
- **`PropagationDemo`** — propagation as connection arithmetic: `REQUIRES_NEW` commits an audit row
  on a SECOND connection (peak = 2 held at once) that survives the outer rollback; `REQUIRED` shares
  one connection so one failing step rolls back everything. Backs Q37.
- **`IsolationAnomaliesDemo`** — a non-repeatable read under READ_COMMITTED (two reads, two values),
  a stable read under REPEATABLE_READ (a snapshot taken at transaction start), and a lost update that
  isolation alone does NOT fix (needs `@Version` or `SELECT ... FOR UPDATE`). Backs Q38.
- **`TemplateMethodStrategyDemo`** — a mini `JdbcTemplate`: the Template Method owns the fixed
  open/execute/close skeleton (closing even on exception), and the `RowMapper` is the interchangeable
  Strategy for row-to-object mapping. Backs Q39.
- **`ChainOfResponsibilityDemo`** — an ordered filter chain (authentication then authorization);
  each filter handles or calls `chain.proceed(...)`. Correct order returns 401 for an anonymous
  request; the wrong order returns 403 — proof that ordering is the configuration surface. Backs Q40.
- **`StateVsStrategyDemo`** — same UML, different intent: a payment Strategy is chosen by the client
  and stays put; an Order in the State pattern transitions ITSELF (NEW -> PAID -> SHIPPED ->
  DELIVERED). Backs Q43.

## Run

```
mvn -q -o compile
java -cp target/classes com.codivora.education.interview.jvmtx.AllDemos
```

Single demo: swap `AllDemos` for any `<DemoClass>`.
