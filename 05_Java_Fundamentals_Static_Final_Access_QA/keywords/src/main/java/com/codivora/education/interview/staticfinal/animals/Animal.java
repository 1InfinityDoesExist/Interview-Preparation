package com.codivora.education.interview.staticfinal.animals;

public class Animal {
  protected int energy;

  public Animal(int energy) {
    this.energy = energy;
  }

  public int energyViaPublicGetter() {
    return energy;
  }
}
