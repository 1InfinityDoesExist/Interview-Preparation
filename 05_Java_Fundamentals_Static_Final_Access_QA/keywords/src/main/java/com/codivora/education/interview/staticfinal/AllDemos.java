package com.codivora.education.interview.staticfinal;

public final class AllDemos {
  private AllDemos() {}

  public static void main(String[] args) throws InterruptedException {
    section("Init order + the n=0 constructor trap");
    InitOrderAndConstructorTrapDemo.main(args);
    section("Static hiding vs instance overriding");
    StaticHidingVsOverridingDemo.main(args);
    section("final locks the binding, not the object");
    FinalBindingDemo.main(args);
    section("The mutable-constant trap");
    MutableConstantDemo.main(args);
    section("Effectively-final capture");
    EffectivelyFinalCaptureDemo.main(args);
    section("synchronized static locks the Class object");
    SynchronizedStaticLockDemo.main(args);
    section("Static nested vs inner class (this$0)");
    StaticNestedVsInnerDemo.main(args);
    section("Access rings + cross-package protected");
    AccessRingsDemo.main(args);
  }

  private static void section(String title) {
    System.out.println("\n########## " + title + " ##########");
  }
}
