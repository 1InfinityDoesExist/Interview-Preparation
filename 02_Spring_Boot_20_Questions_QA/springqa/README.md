# Spring Boot 20-Questions — Runnable Demos

Each class has a `main()` that proves one high-frequency Spring answer from the PDF. The
container/proxy demos build a real `AnnotationConfigApplicationContext` and close it (self-terminating),
so the behavior is Spring's own — not a simulation. A `logback.xml` pins logging to WARN so only the
demo traces print.

## What each demo proves

- **`SelfInvocationDemo`** — a real Spring AOP `@Aspect` counts advised calls. An external call is
  advised; a `this.method()` self-call inside the bean is NOT (the proxy is never re-entered). This
  is the #1 Spring gotcha and the same failure mode behind `@Transactional`/`@Async`/`@Cacheable`
  doing nothing. Backs Q9/Q10 and appendix 16.5.
- **`PrototypeInSingletonDemo`** — a `@Scope("prototype")` bean `@Autowired` into a singleton is
  frozen (same id every call), because injection is a one-time lookup; an `ObjectProvider` re-looks-up
  and yields a fresh instance per call. Backs Q6 and appendix 16.6.
- **`BeanLifecycleDemo`** — prints the real order: constructor (field still `null`) -> field
  injection -> `BeanNameAware` -> `@PostConstruct` -> `afterPropertiesSet` -> ready -> `@PreDestroy`.
  Explains why an `@Autowired` field is null in the constructor (Q5) and where proxies are applied
  (appendix 16.2).
- **`QualifierRegistryDemo`** — two impls of one interface resolved by `@Primary`, by
  `@Qualifier("paypal")`, and by injecting `Map<String, PaymentGateway>` (the strategy-registry
  pattern). Backs Q8.
- **`ConditionalBeanDemo`** — Spring Boot's `@ConditionalOnMissingBean`: the default bean is created
  when no user bean exists and backs off (count stays 1) when the user defines their own. Backs the
  auto-configuration mechanism (appendix 16.1).
- **`PropertyPrecedenceDemo`** — a real `StandardEnvironment` with four property sources shows
  args > env > external file > packaged defaults by dropping the top source and re-resolving. Backs Q20.
- **`ThreadPoolFillOrderDemo`** — a Spring `ThreadPoolTaskExecutor` (core=2, queue=3, max=4) shows the
  counter-intuitive fill order: core threads fill first, then the queue, then growth to max, then
  rejection; a second pool with an unbounded queue stays stuck at core (the trap). Backs Q13 and
  appendix 16.7.
- **`OversellDemo`** — 400 buyers race for 100 units. Check-then-write oversells (sold exceeds stock,
  invariant broken); an atomic conditional update (`compareAndSet`, the `UPDATE .. WHERE stock>=1`
  analog) sells exactly the stock. Backs Q17.
- **`NPlusOneDemo`** — a query-counting repository: lazy child loading in a loop costs 1+N queries; a
  single `JOIN FETCH` costs 1. Backs Q16 (and why EAGER just moves the cost).

## Run

```
mvn -q -o compile
CP=$(mvn -q -o dependency:build-classpath -Dmdep.outputFile=/dev/stdout | tail -1)
java -cp "target/classes:$CP" com.codivora.education.interview.springqa.AllDemos
```

Single demo: swap `AllDemos` for any `<DemoClass>`.
