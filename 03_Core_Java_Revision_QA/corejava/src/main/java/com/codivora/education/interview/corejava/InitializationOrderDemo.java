package com.codivora.education.interview.corejava;

public final class InitializationOrderDemo {
  private InitializationOrderDemo() {}

  static class Parent {
    static {
      System.out.println("  [static]   Parent   (runs once, at class load)");
    }

    {
      System.out.println("  [instance] Parent   (before Parent constructor)");
    }

    Parent() {
      System.out.println("  [ctor]     Parent");
    }
  }

  static final class Child extends Parent {
    static {
      System.out.println("  [static]   Child    (runs once, after Parent static)");
    }

    {
      System.out.println("  [instance] Child    (before Child constructor)");
    }

    Child() {
      System.out.println("  [ctor]     Child");
    }
  }

  public static void main(String[] args) {
    System.out.println(
        "=== Init order: static (parent->child) -> then per instance (parent->child) ===");
    System.out.println("new Child() #1:");
    new Child();
    System.out.println("new Child() #2 (static blocks already ran):");
    new Child();
  }
}
