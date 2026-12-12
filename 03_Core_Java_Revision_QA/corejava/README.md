# Core Java Revision — Runnable Demos

Each class has a `main()` that proves one canonical fundamentals answer from the PDF.

## What each demo proves

- **`EqualsHashCodeContractDemo`** — the vanishing-key walk: a class overriding `equals` but not
  `hashCode` is stored under one bucket and looked up in another, so `get` returns `null` though the
  key exists; overriding both from the same fields fixes it, and a `record` generates both correctly.
  Backs STEP 1 and the drill card ①/②.
- **`PassByValueDemo`** — Java is always pass-by-value: reassigning a primitive or a reference
  parameter changes nothing in the caller, but mutating the shared object through the reference is
  visible; a `swap` that reassigns parameters proves it is not by-reference. Backs appendix A5.
- **`FailFastIteratorDemo`** — structural modification during a for-each throws
  `ConcurrentModificationException` (modCount check); `removeIf` is the correct removal; a
  `ConcurrentHashMap` iterates weakly-consistently and never throws. Backs STEP 3 fail-fast and the
  CHM table.
- **`OverloadingVsOverridingDemo`** — overriding is dynamic dispatch (an `Animal` ref to a `Dog`
  runs `Dog.speak()`); overloading is static dispatch (`describe(Object)` vs `describe(String)`
  chosen by the declared type); and an `equals(BadPoint)` overload silently fails to override
  `Object.equals`, breaking a `HashSet`. Backs appendix A9.
- **`FinalSemanticsDemo`** — `final` locks the reference, not the object: a `final List` still
  mutates; `final` on a primitive/String is a true constant; `final` also blocks override/subclass.
  Backs STEP 5 and appendix A6.
- **`ImmutableClassDemo`** — the design-an-immutable-class drill: without defensive copies the
  internal list leaks and is mutated from outside (via the constructor arg AND the getter); with
  `List.copyOf` in and out the state is sealed and the getter's view rejects mutation. The
  defensive-copy step is the pass/fail line. Backs STEP 5 and the answer-guide drill.
- **`InitializationOrderDemo`** — the exact order: static blocks (parent then child, once at load),
  then per instance the instance initializers and constructors (parent before child). Backs the
  init-order quiz.
- **`GenericsErasureDemo`** — `List<String>.class == List<Integer>.class` (the `<T>` is erased);
  smuggling an `Integer` into a `List<String>` via the raw type surfaces as a `ClassCastException`
  at the read site (the synthesized cast). Backs appendix A7.
- **`EqualityTrapsDemo`** — the trap battery in one run: the Integer cache (`127==127` true,
  `128==128` false), a null wrapper unboxing to `NullPointerException`, `new String` vs pool vs
  `intern`, and `Double.equals` disagreeing with `==` on `NaN` and `-0.0`. Backs STEP 2 and the
  edge-cases section.
- **`TryWithResourcesDemo`** — resources close in reverse order; when the body and `close` both
  throw, the body exception is primary and the close exception is preserved as a suppressed
  exception (which a bare `finally` would silently drop). Backs STEP 4 discipline 2.

## Run

```
mvn -q -o compile
java -cp target/classes com.codivora.education.interview.corejava.AllDemos
```

Single demo: swap `AllDemos` for any `<DemoClass>`.
