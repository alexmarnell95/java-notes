package algorithms.stack.questions.answers;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;

/**
 * Q4: Balanced brackets.
 *
 * Push every OPENING bracket. On a CLOSING bracket, the most recent unmatched opener, the top of the
 * stack, must be its partner. Pop it and compare. At the end, the stack must be empty (no unclosed openers).
 * The stack works because nesting is LIFO: the last bracket opened must be the first one closed.
 *
 *   "([)]": push (, push [, then ")" arrives but the top is "[": mismatch.
 *   "((":   the stack ends with two unclosed openers: not balanced.
 *   "())":  ")" with an empty stack: not balanced.
 *
 * Remember:
 * - Three failure cases: wrong partner, closing with an empty stack, and leftover openers at the end.
 * - The same idea checks matching HTML/XML tags.
 */
public final class Q4 {

    private static final Map<Character, Character> PARTNER = Map.of(')', '(', ']', '[', '}', '{');

    static boolean isBalanced(String s) {
        Deque<Character> stack = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (c == '(' || c == '[' || c == '{') {
                stack.push(c);
            } else if (PARTNER.containsKey(c)) {
                if (stack.isEmpty() || stack.pop() != PARTNER.get(c)) {
                    return false;
                }
            }                                   // ignore other characters
        }
        return stack.isEmpty();
    }

    public static void main(String[] args) {
        for (String s : new String[] {"{[()]}", "list.get(map[key])", "([)]", "((", "())", ""}) {
            System.out.printf("%-20s %s%n", "\"" + s + "\"", isBalanced(s));
        }
        // true, true, false, false, false, true
    }
}
