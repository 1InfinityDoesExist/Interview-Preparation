package com.codivora.education.interview.staticfinal;

public final class InitOrderAndConstructorTrapDemo {
  private InitOrderAndConstructorTrapDemo() {}

  static class Parent {
    static {
      System.out.println("  P-static");
    }

    {
      System.out.println("  P-init");
    }

    Parent() {
      System.out.println("  P-ctor");
      size();
    }

    void size() {
      System.out.println("  P.size");
    }
  }

  static final class Child extends Parent {
    static {
      System.out.println("  C-static");
    }

    private int n = 10;

    {
      System.out.println("  C-init");
    }

    Child() {
      System.out.println("  C-ctor");
    }

    @Override
    void size() {
      System.out.println("  C.size n=" + n);
    }
  }

  public static void main(String[] args) {
    System.out.println(
        "=== new Child() #1: statics run once parent-first, then the instance chain ===");
    new Child();
    System.out.println("=== new Child() #2: statics skipped ===");
    new Child();
    System.out.println("  note 'C.size n=0': the parent constructor's size() dispatches to Child,");
    System.out.println("  but Child's field n=10 is assigned AFTER super() returns -> it reads 0");
  }
}
