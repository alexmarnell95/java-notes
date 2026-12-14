package features.oop.examples;

/**
 * Access modifiers: who can see a field, method or class.
 *
 *                     same class   same package   subclass (other pkg)   everywhere
 *   public                yes           yes               yes                yes
 *   protected             yes           yes               yes                no
 *   (none) = package      yes           yes               no                 no
 *   private               yes           no                no                 no
 *
 * Default to private, and only open things up when there's a reason.
 *
 * (One quirk: inside a single .java file, an outer class and its nested classes can see each other's
 * private members. Across files, the table holds.)
 */
public final class AccessModifiersExample {

    static class Example {
        public int visibleEverywhere;
        protected int visibleToSubclassesAndPackage;
        int visibleToPackage;          // no keyword = package-private
        private int visibleToThisClass;

        int sum() {
            return visibleEverywhere + visibleToSubclassesAndPackage + visibleToPackage + visibleToThisClass;
        }
    }

    public static void main(String[] args) {
        Example e = new Example();
        e.visibleEverywhere = 1;
        e.visibleToSubclassesAndPackage = 2; // OK: same package
        e.visibleToPackage = 3;              // OK: same package
        System.out.println(e.sum());         // 6
    }
}
