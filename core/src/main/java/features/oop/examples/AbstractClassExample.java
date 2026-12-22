package features.oop.examples;

/**
 * Abstract class: a partly finished parent. It can have fields, constructors and normal methods, plus
 * abstract methods that each subclass must fill in. The one thing you can't do is create one with `new`.
 * Its constructor still matters: subclasses call it with super(...).
 */
public final class AbstractClassExample {

    abstract static class Subscription {
        private final String plan;

        protected Subscription(String plan) {
            this.plan = plan;
        }

        abstract double monthlyCost();       // no body: each subclass decides

        String summary() {                   // shared code that calls the abstract part
            return String.format("%s: %.2f a month, %.2f a year", plan, monthlyCost(), monthlyCost() * 12);
        }
    }

    static final class FlatRate extends Subscription {
        FlatRate() {
            super("Flat");
        }

        @Override
        double monthlyCost() {
            return 9.99;
        }
    }

    static final class PerUser extends Subscription {
        private final int users;

        PerUser(int users) {
            super("Per user");
            this.users = users;
        }

        @Override
        double monthlyCost() {
            return users * 2.5;
        }
    }

    public static void main(String[] args) {
        Subscription flat = new FlatRate();  // the variable's type can be abstract, the object's can't
        Subscription perUser = new PerUser(4);
        System.out.println(flat.summary());    // Flat: 9.99 a month, 119.88 a year
        System.out.println(perUser.summary()); // Per user: 10.00 a month, 120.00 a year
        // new Subscription("x");  <- doesn't compile: Subscription is abstract; cannot be instantiated
    }
}
