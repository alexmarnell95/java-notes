package features.oop.examples;

/**
 * Overloading: same method name, different parameters. Java picks the method at COMPILE time, from the
 * declared argument types. (Compare with overriding in InheritanceExample, which is picked at RUNTIME.)
 */
public final class OverloadingExample {

    static int add(int a, int b) {
        return a + b;
    }

    static double add(double a, double b) {
        return a + b;
    }

    static int add(int a, int b, int c) {
        return a + b + c;
    }

    public static void main(String[] args) {
        System.out.println(add(1, 2));       // add(int, int)       -> 3
        System.out.println(add(1.5, 2.5));   // add(double, double) -> 4.0
        System.out.println(add(1, 2, 3));    // add(int, int, int)  -> 6
    }
}
