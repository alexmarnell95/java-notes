package features.properties.examples;

import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turn raw strings into checked, typed values in one place. Create it at STARTUP: a typo then stops the program
 * at once with a clear message, instead of failing hours later in the middle of something.
 *
 * Every message should say which key, what was expected, and what it was.
 */
public final class TypedConfigExample {

    static final class PrinterConfig {
        private final Properties props;

        PrinterConfig(Properties props) {
            this.props = props;
        }

        String required(String key) {
            String value = props.getProperty(key);
            if (value == null || value.isBlank()) {
                throw new IllegalStateException("setting '" + key + "' is required");
            }
            return value.trim();
        }

        double number(String key, double defaultValue) {
            String value = props.getProperty(key);
            if (value == null) {
                return defaultValue;                         // missing is fine...
            }
            try {
                return Double.parseDouble(value.trim());
            } catch (NumberFormatException e) {              // ...but wrong isn't
                throw new IllegalStateException("setting '" + key + "' must be a number, was '" + value + "'", e);
            }
        }

        boolean yesOrNo(String key) {
            return switch (required(key)) {                  // Boolean.parseBoolean would turn any typo into false
                case "yes" -> true;
                case "no" -> false;
                case String other -> throw new IllegalStateException(
                        "setting '" + key + "' must be yes or no, was '" + other + "'");
            };
        }

        /** A number followed by a unit: "20g" or "3kg". Returned in grams. */
        long grams(String key) {
            String value = required(key);
            Matcher m = Pattern.compile("(\\d+)(g|kg)").matcher(value);  // group 1: digits, group 2: the unit
            if (!m.matches()) {
                throw new IllegalStateException("setting '" + key + "' must look like 20g or 3kg, was '" + value + "'");
            }
            long amount = Long.parseLong(m.group(1));
            return m.group(2).equals("kg") ? amount * 1_000 : amount;
        }
    }

    public static void main(String[] args) {
        Properties props = new Properties();
        props.setProperty("name", "Office");
        props.setProperty("paper.weight", "2kg");
        props.setProperty("colour", "maybe");
        props.setProperty("scale", "big");
        PrinterConfig config = new PrinterConfig(props);

        System.out.println(config.required("name") + " " + config.grams("paper.weight") + " " + config.number("margin", 1.5)); // Office 2000 1.5
        for (Runnable check : List.<Runnable>of(() -> config.required("ink"), () -> config.yesOrNo("colour"),
                () -> config.number("scale", 1))) {
            try {
                check.run();
            } catch (IllegalStateException e) {
                System.out.println(e.getMessage());
            }
        }
        // setting 'ink' is required
        // setting 'colour' must be yes or no, was 'maybe'
        // setting 'scale' must be a number, was 'big'
        System.out.println(Duration.ofMinutes(2).toSeconds() + " " + Duration.ofMillis(1_500)); // 120 PT1.5S: the type for a length of time
    }
}
