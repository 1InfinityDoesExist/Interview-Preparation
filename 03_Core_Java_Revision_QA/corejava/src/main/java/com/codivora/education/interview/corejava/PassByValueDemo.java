package com.codivora.education.interview.corejava;

public final class PassByValueDemo {
  private PassByValueDemo() {}

  static final class Box {
    private int value;

    Box(int value) {
      this.value = value;
    }
  }

  static void reassignPrimitive(int n) {
    n = 999;
  }

  static void reassignReference(Box box) {
    box = new Box(999);
  }

  static void mutateThroughReference(Box box) {
    box.value = 999;
  }

  static void swap(Box first, Box second) {
    Box temp = first;
    first = second;
    second = temp;
  }

  public static void main(String[] args) {
    System.out.println("=== Java is always pass-by-value: a copy of WHAT is the only question ===");

    int primitive = 1;
    reassignPrimitive(primitive);
    System.out.println(
        "  primitive after reassign   -> " + primitive + "   (copy of the value; unchanged)");

    Box reassigned = new Box(1);
    reassignReference(reassigned);
    System.out.println(
        "  box.value after reassign   -> "
            + reassigned.value
            + "   (copy of the reference repointed locally; caller unchanged)");

    Box mutated = new Box(1);
    mutateThroughReference(mutated);
    System.out.println(
        "  box.value after mutate     -> "
            + mutated.value
            + "   (same object mutated through the shared reference; visible)");

    Box left = new Box(10);
    Box right = new Box(20);
    swap(left, right);
    System.out.println(
        "  swap(left,right) -> left="
            + left.value
            + " right="
            + right.value
            + "   (reassigning parameters swaps nothing: proof it is not by-reference)");
  }
}
