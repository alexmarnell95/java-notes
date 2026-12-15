package features.jit.questions.answers;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import support.Bench;

/**
 * Q3: Monomorphic, bimorphic and megamorphic calls.
 *
 * An interface or virtual call (shape.area()) could go to any implementation. The JIT PROFILES each call
 * site and records which classes it has actually seen:
 * - MONOMORPHIC (1 type): it inlines that class's method behind a cheap type check. As fast as a direct call.
 * - BIMORPHIC (2 types): inlines both, with an if/else on the type. Still fast.
 * - MEGAMORPHIC (3+ types, in C2): gives up and makes a real virtual call through the class's method
 *   table: a few nanoseconds, and NO inlining, so none of the optimisations that need it (Q2).
 * It's per CALL SITE, not per method: the same method can be fast at one site and slow at another.
 *
 * Here: one loop calls area() on 1,000 shapes, made from 1, 2, 3 or 4 different classes. The time per
 * call jumps between 2 and 3 types.
 *
 * What to do about it in hot code (only if a profiler shows it matters):
 * - Keep hot call sites seeing 1-2 types (separate loops or collections per type).
 * - Use a switch on a sealed type or an enum instead of virtual calls, so all the code is in one place.
 * - Don't wrap everything in lambdas/strategies in the very hottest paths.
 *
 * Remember:
 * - Call sites: 1 type = inlined, 2 = inlined with a type check, 3+ = a real virtual call and no inlining.
 * - It's the number of types seen at THAT call site that matters.
 * - Usually irrelevant; matters in the innermost loops of low-latency code.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class Q3 {

    interface Shape {
        double area();
    }

    record Square(double side) implements Shape {
        public double area() {
            return side * side;
        }
    }

    record Circle(double radius) implements Shape {
        public double area() {
            return 3.14159 * radius * radius;
        }
    }

    record Rectangle(double w, double h) implements Shape {
        public double area() {
            return w * h;
        }
    }

    record Triangle(double base, double height) implements Shape {
        public double area() {
            return 0.5 * base * height;
        }
    }

    static final int COUNT = 1_000;

    @Param({"1", "2", "3", "4"})
    public int types;

    Shape[] shapes;

    @Setup
    public void setUp() {
        shapes = new Shape[COUNT];
        for (int i = 0; i < COUNT; i++) {
            shapes[i] = switch (i % types) {
                case 0 -> new Square(i);
                case 1 -> new Circle(i);
                case 2 -> new Rectangle(i, 2);
                default -> new Triangle(i, 3);
            };
        }
    }

    @Benchmark
    @OperationsPerInvocation(COUNT)
    public double sumAreas() {
        double total = 0;
        for (Shape shape : shapes) {
            total += shape.area();                  // the call site being profiled
        }
        return total;
    }

    public static void main(String[] args) {
        Bench.run(Q3.class);
        // sumAreas   types=1   ~1-1.7 ns per call
        // sumAreas   types=2   ~1.1 ns
        // sumAreas   types=3   ~3.4 ns    megamorphic: a real virtual call, no inlining
        // sumAreas   types=4   ~3.6 ns
    }
}
