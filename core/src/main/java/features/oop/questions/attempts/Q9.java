package features.oop.questions.attempts;

public class Q9 {

  static class Car {
    private Engine engine;
    private final String colour;
    private final int numWheels;

    Car(Engine engineType, String carColour, int numWheels) {
      this.engine = engineType;
      this.colour = carColour;
      this.numWheels = numWheels;
    }

    public void changeEngine(Engine newEngine) {
      this.engine = newEngine;
    }

    public Engine getEngine() {
      return engine;
    }

    public String getColour() {
      return colour;
    }

    public int getNumWheels() {
      return numWheels;
    }
  }

  static abstract class Engine {
    protected String type;
    protected double size;

    Engine(String type, double size) {
      this.type = type;
      this.size = size;
    }

    abstract void startEngine();

    abstract void checkEngine();
  }

  static class PetrolEngine extends Engine {

    PetrolEngine(double litres) {
      super("Petrol", litres);
    }

    @Override
    public void startEngine() {
      System.out.println("You hear the firing of the pistons");
    }

    @Override
    public void checkEngine() {
      System.out.println("This is a " + size + "L " + type + " engine");
    }
  }

  static class ElectricEngine extends Engine {

    ElectricEngine(double capacity) {
      super("Eletric", capacity);
    }

    @Override
    public void startEngine() {
      System.out.println("You hear the whir of the electric motors");
    }

    @Override
    public void checkEngine() {
      System.out.println("This is a " + size + "WA " + type + " engine");
    }
  }


  static void main() {
    Engine petrolEngine = new PetrolEngine(3.2);
    Car car = new Car(petrolEngine, "Red", 4);

    car.getEngine().checkEngine();
    car.getEngine().startEngine();

    car.changeEngine(new ElectricEngine(1000));
    car.getEngine().checkEngine();
    car.getEngine().startEngine();
  }
}
