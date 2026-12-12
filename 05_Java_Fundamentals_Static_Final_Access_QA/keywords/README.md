# static, final & Access Modifiers — Runnable Demos

Each class has a `main()` that proves one keyword answer from the PDF.

## What each demo proves

- **`InitOrderAndConstructorTrapDemo`** — reproduces the PDF's centerpiece snippet: static blocks
  run once, parent-first; then per instance the initializers and constructors run parent-first; and
  the parent constructor's call to an overridden `size()` prints `n=0` because the child's field is
  assigned only AFTER `super()` returns. Backs section 3 and the two eliminators.
- **`StaticHidingVsOverridingDemo`** — `A ab = new B()`: `ab.s()` binds to the declared type `A`
  (static hiding, `invokestatic`), while `ab.i()` binds to the runtime type `B` (overriding,
  `invokevirtual`); and `((A) null).s()` returns `A.s` with no NPE. Backs Q2/Q33/Q38 and appendix A3.
- **`FinalBindingDemo`** — `final` locks the binding, not the object: a `final List` still mutates; a
  blank final is proved assigned exactly once on every path; a `private final` field set in the
  constructor is how immutable classes take parameters. Backs Q11/Q12/Q20 and appendix A1.
- **`MutableConstantDemo`** — `static final` locks only the reference, so a `Date`/array behind it is
  a fake constant that mutates via `setTime()`/element assignment; a `List.of(...)` constant rejects
  mutation. Backs Q30.
- **`EffectivelyFinalCaptureDemo`** — a lambda captures a local by value, so the local must be
  effectively final; but the captured object's STATE can still change (the `int[]` / list trick), so
  a lambda can mutate through a final reference. Backs Q15/Q19.
- **`SynchronizedStaticLockDemo`** — a `synchronized static` method locks the `Class` object while a
  `synchronized` instance method locks the instance, so two threads run both at once (different
  monitors, no mutual exclusion). Backs Q8.
- **`StaticNestedVsInnerDemo`** — reflection shows a non-static inner class carries a synthetic
  `this$0` field pointing at its enclosing instance (the memory-leak vector), while a static nested
  class has no such field. Backs Q6 and appendix A5.
- **`AccessRingsDemo`** — a real cross-package example: `dogs.Dog extends animals.Animal` and reads
  `Animal`'s `protected energy` through its own type; the code compiles ONLY because `Dog` is a
  subclass (the JLS 6.6.2 own-type rule). Backs Q21/Q22 and appendix A2.

## Run

```
mvn -q -o compile
java -cp target/classes com.codivora.education.interview.staticfinal.AllDemos
```

Single demo: swap `AllDemos` for any `<DemoClass>`.
