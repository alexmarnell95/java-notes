package algorithms.stack.examples;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;

/**
 * Three classic uses of a stack. The common idea: the most RECENT unfinished thing is the one you need next. (Other
 * uses: undo, the back button, method calls, depth-first search.)
 */
public final class StackUsesExample {

    /** Matching pairs: push each opening tag. A closing tag must match the most recent one still open. */
    static boolean tagsMatch(List<String> tags) {
        Deque<String> open = new ArrayDeque<>();
        for (String tag : tags) {
            if (!tag.startsWith("/")) {
                open.push(tag);
            } else if (open.isEmpty() || !open.pop().equals(tag.substring(1))) {
                return false;                             // nothing to close, or the wrong one
            }
        }
        return open.isEmpty();                            // anything left was never closed
    }

    /**
     * Postfix: the operator comes after its values, so "2 5 +" is 2 + 5. Push values; an operator pops two and pushes the
     * result. The order of the tokens already says what to do first, so no brackets or precedence rules are needed.
     */
    static boolean evaluate(String postfix, Map<String, Boolean> variables) {
        Deque<Boolean> values = new ArrayDeque<>();
        for (String token : postfix.split(" ")) {
            if (token.equals("NOT") && !values.isEmpty()) {
                values.push(!values.pop());
            } else if (token.equals("AND") || token.equals("BUTNOT")) {
                if (values.size() < 2) {
                    throw new IllegalArgumentException("not enough values: " + postfix);
                }
                boolean right = values.pop();             // the RIGHT one comes off first: it matters for - and /
                boolean left = values.pop();
                values.push(token.equals("AND") ? left && right : left && !right);
            } else if (variables.containsKey(token)) {
                values.push(variables.get(token));
            } else {
                throw new IllegalArgumentException("unexpected " + token + ": " + postfix);
            }
        }
        if (values.size() != 1) {
            throw new IllegalArgumentException("values left over: " + postfix);
        }
        return values.pop();
    }

    /** Knows its biggest value in O(1): a second stack holds the biggest so far at each height. */
    static final class MaxStack {
        private final Deque<Integer> values = new ArrayDeque<>();
        private final Deque<Integer> maxes = new ArrayDeque<>();

        void push(int value) {
            values.push(value);
            maxes.push(maxes.isEmpty() ? value : Math.max(value, maxes.peek()));
        }

        int pop() {
            maxes.pop();                                  // both together, so they always have the same height
            return values.pop();
        }

        int max() {
            return maxes.peek();
        }
    }

    public static void main(String[] args) {
        System.out.println(tagsMatch(List.of("div", "b", "/b", "/div")));  // true
        System.out.println(tagsMatch(List.of("div", "b", "/div", "/b")));  // false: closed in the wrong order
        System.out.println(tagsMatch(List.of("div")));                     // false: never closed

        Map<String, Boolean> facts = Map.of("sunny", true, "windy", false);
        System.out.println(evaluate("sunny windy BUTNOT", facts));         // true
        System.out.println(evaluate("sunny windy NOT AND NOT", facts));    // false
        try {
            evaluate("sunny AND", facts);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());                            // not enough values: sunny AND
        }

        MaxStack stack = new MaxStack();
        for (int value : new int[] {3, 8, 5}) {
            stack.push(value);
            System.out.print(stack.max() + " ");                           // 3 8 8
        }
        stack.pop();
        stack.pop();
        System.out.println("then " + stack.max());                         // then 3
    }
}
