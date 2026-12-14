package features.exceptions.questions.answers;

/**
 * Q3: Catching several exception types.
 *
 * Remember:
 * - Catch blocks are checked from top to bottom, and the first matching one wins. So specific
 *   exceptions must come before more general ones. If Exception came first, the later catches could
 *   never run, and the compiler rejects that as "exception has already been caught".
 * - Multi-catch: catch (A | B e) handles both the same way. A and B mustn't be subclass and superclass
 *   of each other.
 * - Catching NullPointerException or ArrayIndexOutOfBoundsException is only for demonstration here. In
 *   real code, check for them up front (if (array == null), index < length): they're bugs, not
 *   conditions to recover from.
 */
public final class Q3 {

    static String separateCatches(String[] values, int index) {
        try {
            return "value " + Integer.parseInt(values[index]);
        } catch (ArrayIndexOutOfBoundsException e) {
            return "no element at index " + index;
        } catch (NumberFormatException e) {
            return "not a number: " + values[index];
        } catch (NullPointerException e) {
            return "no array given";
        }
    }

    static String multiCatch(String[] values, int index) {
        try {
            return "value " + Integer.parseInt(values[index]);
        } catch (ArrayIndexOutOfBoundsException | NullPointerException e) { // handled the same way
            return "nothing to read (" + e.getClass().getSimpleName() + ")";
        } catch (NumberFormatException e) {
            return "not a number";
        }
    }

    public static void main(String[] args) {
        String[] values = {"1", "two"};
        System.out.println(separateCatches(values, 0));  // value 1
        System.out.println(separateCatches(values, 5));  // no element at index 5
        System.out.println(separateCatches(values, 1));  // not a number: two
        System.out.println(separateCatches(null, 0));    // no array given
        System.out.println(multiCatch(null, 0));         // nothing to read (NullPointerException)
    }
}
