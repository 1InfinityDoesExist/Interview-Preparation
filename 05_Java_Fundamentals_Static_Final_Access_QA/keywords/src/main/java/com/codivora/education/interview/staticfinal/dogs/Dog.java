package com.codivora.education.interview.staticfinal.dogs;

import com.codivora.education.interview.staticfinal.animals.Animal;

public final class Dog extends Animal {
  public Dog(int energy) {
    super(energy);
  }

  public int readOwnProtected() {
    return this.energy;
  }

  public int readAnotherDogsProtected(Dog other) {
    return other.energy;
  }
}
