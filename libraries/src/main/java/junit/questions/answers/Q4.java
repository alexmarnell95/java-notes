package junit.questions.answers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import support.TestRunner;

/**
 * Q4: Parameterized tests.
 *
 * @ParameterizedTest runs the same test once per set of arguments, and each run appears separately in
 * the report:
 *   @ValueSource(strings = {...})     one argument per run: strings, ints, longs, doubles...
 *   @CsvSource({"in, expected", ...}) several arguments per run, converted to the parameter types
 *   @MethodSource("name")             a static method returning Stream<Arguments>, for objects or
 *                                     computed cases
 *   (also @EnumSource, @NullAndEmptySource, @CsvFileSource)
 *
 * Use one when the SAME behaviour should hold for many inputs, especially boundary values. Keep separate
 * tests when the cases check DIFFERENT behaviour, because a parameterized test with if/else inside is
 * hard to read.
 *
 * Remember:
 * - name = "{0} -> {1}" makes the report readable. (JUnit 6 puts quotes around text arguments itself.)
 * - Always include the boundaries: 0, 1, -1, empty, max, just over and just under limits.
 */
public final class Q4 {

    static boolean isPalindrome(String s) {
        String clean = s.toLowerCase().replaceAll("[^a-z0-9]", "");
        return new StringBuilder(clean).reverse().toString().equals(clean);
    }

    static String grade(int score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("score out of range: " + score);
        }
        return score >= 70 ? "A" : score >= 50 ? "B" : "C";
    }

    @ParameterizedTest(name = "{0} is a palindrome")
    @ValueSource(strings = {"racecar", "A man, a plan, a canal: Panama", "", "x"})
    void palindromes(String input) {
        assertTrue(isPalindrome(input));
    }

    @ParameterizedTest(name = "{0} is not a palindrome")
    @ValueSource(strings = {"java", "ab"})
    void notPalindromes(String input) {
        assertFalse(isPalindrome(input));
    }

    @ParameterizedTest(name = "score {0} -> grade {1}")
    @CsvSource({"100, A", "70, A", "69, B", "50, B", "49, C", "0, C"})    // boundaries on both sides
    void grades(int score, String expected) {
        assertEquals(expected, grade(score));
    }

    static Stream<Arguments> wordCounts() {
        return Stream.of(
                Arguments.of("one", 1),
                Arguments.of("two words", 2),
                Arguments.of("  extra   spaces  here ", 3));
    }

    @ParameterizedTest(name = "{0} has {1} words")
    @MethodSource("wordCounts")
    void countsWords(String text, int expected) {
        assertEquals(expected, text.trim().split("\\s+").length);
    }

    public static void main(String[] args) {
        TestRunner.run(Q4.class);
    }
}
