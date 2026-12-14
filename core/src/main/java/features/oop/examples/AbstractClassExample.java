package features.oop.examples;

/**
 * Abstract class: a partly finished parent. It can have fields and normal methods, plus abstract methods
 * that each subclass must fill in. It can't be created with `new`.
 */
public final class AbstractClassExample {

    abstract static class Report {
        private final String title;

        protected Report(String title) {
            this.title = title;
        }

        abstract String body();              // each subclass decides the content

        String render() {                    // shared code that calls the abstract part
            return "== " + title + " ==\n" + body();
        }
    }

    static final class SalesReport extends Report {
        SalesReport() {
            super("Sales");
        }

        @Override
        String body() {
            return "Sold 42 units";
        }
    }

    public static void main(String[] args) {
        Report report = new SalesReport();
        System.out.println(report.render());
        // new Report("x");  <- doesn't compile: Report is abstract
    }
}
