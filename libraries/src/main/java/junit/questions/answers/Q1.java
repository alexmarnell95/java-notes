package junit.questions.answers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import support.TestRunner;

/**
 * Q1: A first test.
 *
 * UNIT TEST: automated code that checks one small unit (a method or class) in isolation. It's fast,
 * repeatable, and needs no manual checking, so it can run on every build and catch regressions.
 *
 * JUnit 5+ (now version 6) has two parts:
 * - JUnit PLATFORM: finds and runs tests, and talks to IDEs and Gradle.
 * - JUnit JUPITER: the API you write tests with (@Test, Assertions...).
 *
 * ARRANGE, ACT, ASSERT: set up the objects and inputs, call the method being tested, then check the result.
 *
 * Remember:
 * - A test method is annotated @Test, returns void, and doesn't need to be public.
 * - assertEquals(EXPECTED, actual): the expected value comes FIRST, or the failure message reads backwards.
 * - Name tests after the behaviour, e.g. addsTwoPositiveNumbers, not test1.
 */
public final class Q1 {

    static final class Calculator {
        int add(int a, int b) {
            return a + b;
        }
    }

    @Test
    void addsTwoPositiveNumbers() {
        Calculator calculator = new Calculator();   // arrange

        int result = calculator.add(2, 3);          // act

        assertEquals(5, result);                    // assert
    }

    @Test
    void addsNegativeNumbers() {
        assertEquals(-5, new Calculator().add(-2, -3));
    }

    public static void main(String[] args) {
        TestRunner.run(Q1.class);
    }
}
