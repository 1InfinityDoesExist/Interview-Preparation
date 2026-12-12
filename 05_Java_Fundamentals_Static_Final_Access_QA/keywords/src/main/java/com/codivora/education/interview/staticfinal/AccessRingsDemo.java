package com.codivora.education.interview.staticfinal;

import com.codivora.education.interview.staticfinal.dogs.Dog;

public final class AccessRingsDemo {
  private AccessRingsDemo() {}

  public static void main(String[] args) {
    System.out.println(
        "=== Access rings: private < default < protected < public (strict superset) ===");
    System.out.println("  Dog (in package 'dogs') extends Animal (in package 'animals')");

    Dog rex = new Dog(50);
    Dog fido = new Dog(80);
    System.out.println(
        "  rex reads its own protected energy   -> "
            + rex.readOwnProtected()
            + "   (this.energy: allowed through Dog's own type)");
    System.out.println(
        "  rex reads another Dog's protected     -> "
            + rex.readAnotherDogsProtected(fido)
            + "   (someDog.energy: allowed, same type)");
    System.out.println(
        "  the cross-package 'protected' access above compiles ONLY because Dog is a subclass");
    System.out.println(
        "  it would NOT compile through an Animal or a sibling reference (JLS 6.6.2 own-type rule)");
  }
}
