package features.exceptions.examples;

import java.util.List;

/**
 * Several catch blocks, and multi-catch with | for exceptions handled the same way.
 *
 * Java uses the FIRST catch block that matches, so put specific types before general ones. A
 * catch (Exception e) placed first would catch everything, and the compiler rejects the blocks after it:
 * "exception NumberFormatException has already been caught".
 */
public final class MultiCatchExample {

    static String initial(List<String> names, int position) {
        try {
            return "initial " + names.get(position).charAt(0);
        } catch (StringIndexOutOfBoundsException e) {   // specific first: a subclass of the next one
            return "empty name at " + position;
        } catch (IndexOutOfBoundsException e) {
            return "no name at " + position;
        } catch (NullPointerException | IllegalStateException e) { // multi-catch: the types must be unrelated
            return "nothing to read (" + e.getClass().getSimpleName() + ")";
        }
    }

    public static void main(String[] args) {
        System.out.println(initial(List.of("Ann", ""), 0));  // initial A
        System.out.println(initial(List.of("Ann", ""), 1));  // empty name at 1
        System.out.println(initial(List.of("Ann", ""), 7));  // no name at 7
        System.out.println(initial(null, 0));                // nothing to read (NullPointerException)
    }
}
