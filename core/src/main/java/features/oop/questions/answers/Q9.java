package features.oop.questions.answers;

import java.util.Objects;

/**
 * Q9: Composition over inheritance.
 *
 * A car HAS-AN engine, so Car holds an Engine field and delegates starting to it. This is composition.
 *
 * Why not PetrolCar extends Car / ElectricCar extends Car?
 * - An object's class is fixed when it's created, so converting a petrol car would mean building a new
 *   object. With composition it's just replaceEngine().
 * - A hybrid would need to extend both PetrolCar and ElectricCar, and Java doesn't allow that. With
 *   composition it's just another Engine implementation.
 * - Each new kind of engine would need another Car subclass, and the number of subclasses grows quickly
 *   as features combine (PetrolConvertible, ElectricConvertible...).
 *
 * Remember:
 * - "is-a" -> inheritance. "has-a" -> composition.
 * - "Favour composition over inheritance" (Effective Java). Inheritance ties a subclass to the details
 *   of how its parent works, so changes to the parent can break subclasses. This is called the
 *   "fragile base class" problem.
 * - Composition plus an interface means behaviour can be swapped at runtime, and each piece is easy to
 *   test on its own.
 */
public final class Q9 {

    interface Engine {
        String start();
    }

    static final class PetrolEngine implements Engine {
        @Override
        public String start() {
            return "petrol engine: vroom";
        }
    }

    static final class ElectricEngine implements Engine {
        @Override
        public String start() {
            return "electric engine: whirr";
        }
    }

    static final class Car {
        private final String model;
        private Engine engine; // composition: Car has an Engine

        Car(String model, Engine engine) {
            this.model = Objects.requireNonNull(model);
            this.engine = Objects.requireNonNull(engine);
        }

        public String start() {
            return model + " started with " + engine.start(); // delegation: Car hands the work to its Engine
        }

        public void replaceEngine(Engine newEngine) {
            this.engine = Objects.requireNonNull(newEngine);
        }
    }

    public static void main(String[] args) {
        Car car = new Car("Mini", new PetrolEngine());
        System.out.println(car.start());

        car.replaceEngine(new ElectricEngine()); // same car, new behaviour
        System.out.println(car.start());
    }
}
