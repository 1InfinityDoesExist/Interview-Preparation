# Core Java Revision — Fundamentals (runnable proofs)

Runnable Java that BACKS the answers in this topic's Q&A PDF. Each demo is a small `main()` that
prints a trace proving one fundamentals answer — the checklist-round concepts interviewers use to
measure precision.

## Modules

- `corejava` — ten `main()` demos across the five clusters the PDF names: object contracts,
  String/boxing, collections internals, exceptions, and static/final/immutability. Plain Java,
  Streams style where idiomatic, zero comments.

## Build

```
mvn -q -o compile
```

## Run everything

```
cd corejava
java -cp target/classes com.codivora.education.interview.corejava.AllDemos
```

Or run any single demo, e.g. `...corejava.PassByValueDemo`.
