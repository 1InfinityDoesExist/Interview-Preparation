# static, final & Access Modifiers — The 20 Questions (runnable proofs)

Runnable Java that BACKS the answers in this topic's Q&A PDF. Each demo is a small `main()` that
prints a trace proving one keyword answer — the precision questions that dominate the first 15
minutes of a Java screen.

## Modules

- `keywords` — eight `main()` demos across the three worlds and one timeline the PDF names: the
  static world, the final world, the access world, and class-initialization order. Includes a real
  cross-package `protected` example (a `Dog` in one package extending an `Animal` in another). Plain
  Java, Streams style where idiomatic, zero comments.

## Build

```
mvn -q -o compile
```

## Run everything

```
cd keywords
java -cp target/classes com.codivora.education.interview.staticfinal.AllDemos
```

Or run any single demo, e.g. `...staticfinal.StaticHidingVsOverridingDemo`.
