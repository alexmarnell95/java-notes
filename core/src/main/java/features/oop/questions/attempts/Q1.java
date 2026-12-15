package features.oop.questions.attempts;

public class Q1 {
  abstract static class Animal {
    String noise;
    String name;

    public Animal(String name, String noise) {
      this.name = name;
      this.noise = noise;
    }

    public abstract void makeNoise();

    public String name() {
      return name;
    }
  }

  static class Cat extends Animal {
    public Cat(String name, String noise){
      super(name, noise);
    }

    @Override
    public void makeNoise() {
      System.out.println(name + " goes: " + noise);
    }
  }

  static class Dog extends Animal {
    public Dog(String name, String noise) {
      super(name, noise);
    }

    @Override
    public void makeNoise() {
      System.out.println(name + " goes: " + noise);
    }
  }

  static void main() {
    Animal cat = new Cat("Lil", "meow");
    Animal dog = new Dog("Bob", "woof");

    cat.makeNoise();
    dog.makeNoise();
  }
}
