# Real Interview Experiences — Decoded (runnable proofs)

This topic decodes what interview loops actually grade. Its section 10 answers the technical
questions that recur across every loop, and Loop B is a machine-coding round. This module makes
those runnable: each demo is a small `main()` that prints a trace proving one recurring answer.

## Modules

- `recurring` — six `main()` demos backing the recurring hard questions and the machine-coding
  round: an LRU cache from scratch, memory-leak diagnosis (strong vs weak references), the
  double-click-to-one-charge idempotency gate, an extensible Splitwise build, why an index gets
  skipped, and top-K frequent with a heap. Plain Java; the DSA kernels (linked-list and heap ops)
  stay imperative on purpose. Zero comments.

## Build

```
mvn -q -o compile
```

## Run everything

```
cd recurring
java -cp target/classes com.codivora.education.interview.experiences.AllDemos
```

Or run any single demo, e.g. `...experiences.LruCacheDemo`.
