package algorithms.stack.questions.answers;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Q5: Evaluate a postfix expression.
 *
 * Read left to right. A NUMBER is pushed. An OPERATOR pops two numbers, applies itself, and pushes the
 * result. At the end, exactly one number is left: the answer.
 *
 *   "3 4 + 2 *":  push 3, push 4, "+" -> 7, push 2, "*" -> 14
 *
 * No brackets are needed because the ORDER of the tokens already says what happens first: an operator
 * always applies to the two values just before it. "3 4 + 2 *" is (3 + 4) * 2, and "3 4 2 * +" is
 * 3 + 4 * 2. The JVM's bytecode works exactly like this: iload, iload, iadd...
 *
 * Remember:
 * - Pop order matters: the FIRST pop is the RIGHT operand ("10 2 -" is 10 - 2, not 2 - 10).
 * - Infix "(3 + 4) * 2" can be converted to postfix with a stack (the "shunting-yard" algorithm).
 */
public final class Q5 {

    static long evaluate(String postfix) {
        Deque<Long> stack = new ArrayDeque<>();
        for (String token : postfix.trim().split("\\s+")) {
            switch (token) {
                case "+", "-", "*", "/" -> {
                    if (stack.size() < 2) {
                        throw new IllegalArgumentException("malformed expression: " + postfix);
                    }
                    long right = stack.pop();       // popped first = right-hand side
                    long left = stack.pop();
                    stack.push(switch (token) {
                        case "+" -> left + right;
                        case "-" -> left - right;
                        case "*" -> left * right;
                        default -> left / right;
                    });
                }
                default -> stack.push(Long.parseLong(token));
            }
        }
        if (stack.size() != 1) {
            throw new IllegalArgumentException("malformed expression: " + postfix);
        }
        return stack.pop();
    }

    public static void main(String[] args) {
        System.out.println(evaluate("3 4 + 2 *"));         // 14
        System.out.println(evaluate("3 4 2 * +"));         // 11
        System.out.println(evaluate("10 2 -"));            // 8
        System.out.println(evaluate("5 1 2 + 4 * + 3 -")); // 14
    }
}
