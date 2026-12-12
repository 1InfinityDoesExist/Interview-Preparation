# Recurring Interview Questions — Runnable Demos

Each class has a `main()` that proves one recurring answer the PDF's loops ask again and again
(section 10) plus the machine-coding round (Loop B).

## What each demo proves

- **`LruCacheDemo`** — an LRU cache built from scratch: a `HashMap` for O(1) lookup plus a doubly
  linked list with sentinel head/tail for O(1) recency and eviction; `get` touches to the front,
  `put` evicts the tail when over capacity. Shows the least-recently-used key is the one evicted, and
  that `LinkedHashMap(accessOrder=true)` is the same structure built in. Backs section 10.6.
- **`MemoryLeakDemo`** — a leak is something still reachable but useless. 1000 entries go into a
  strong `HashMap` and a `WeakHashMap` keyed by objects with no other references; after GC the strong
  map still holds all 1000 (the leak) while the weak map has been reclaimed. Backs section 10.3.
- **`IdempotentChargeDemo`** — two simultaneous "clicks" with the same idempotency key charge exactly
  once (an atomic `computeIfAbsent` is the unique-constraint gate; the replay returns the stored
  response), while charging without a key double/triple-charges on retry. Backs section 10.5.
- **`SplitwiseMachineCodingDemo`** — the machine-coding round: an expense splitter with EQUAL, EXACT,
  and PERCENT strategies behind one `SplitStrategy` interface, money in integer cents (EQUAL hands
  the remainder to the first payers). The walkthrough trap "add a new split type" is one new class.
  Backs Loop B.
- **`IndexUsageDemo`** — a sorted (`TreeMap`) index is used for an equality lookup and a leftmost
  prefix (`LIKE 'user3%'`) but skipped for a function on the column (`UPPER(email)`) and a leading
  wildcard (`LIKE '%.com'`), which fall back to a full scan. Counts seeks vs scans. Backs section 10.7.
- **`TopKFrequentDemo`** — top-K frequent elements with a size-k min-heap (`PriorityQueue`), O(n log
  k): the smallest count is evicted whenever the heap overflows k. Backs the DSA rounds.

## Run

```
mvn -q -o compile
java -cp target/classes com.codivora.education.interview.experiences.AllDemos
```

Single demo: swap `AllDemos` for any `<DemoClass>`.
