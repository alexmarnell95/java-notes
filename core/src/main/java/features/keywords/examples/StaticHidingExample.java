package features.keywords.examples;

/**
 * Static methods aren't polymorphic. An instance method is chosen at run time from the actual OBJECT. A
 * static method is chosen at compile time from the VARIABLE'S type: the object is ignored (it can even be
 * null). A static method with the same name in a subclass HIDES the parent's one, rather than overriding it.
 */
public final class StaticHidingExample {

    static class Account {
        static String type() {
            return "account";
        }

        String describe() {
            return "I'm an account";
        }
    }

    static final class Isa extends Account {
        // @Override              <- compile error: static methods cannot be annotated with @Override
        static String type() {    // hides Account.type()
            return "isa";
        }

        @Override
        String describe() {       // overrides
            return "I'm an ISA";
        }
    }

    @SuppressWarnings("static")   // javac warns about calling static methods through a variable, for this reason
    public static void main(String[] args) {
        Account account = new Isa();
        System.out.println(account.describe());                 // I'm an ISA: the object decides
        System.out.println(account.type());                     // account: the variable's type decides
        System.out.println(Account.type() + " " + Isa.type());  // account isa: always call them like this
    }
}
