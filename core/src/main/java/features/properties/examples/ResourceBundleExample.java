package features.properties.examples;

import java.text.MessageFormat;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * ResourceBundle: pick messages_<lang>.properties for a Locale, and fill in {0} with MessageFormat.
 *
 * The lookup goes: the requested locale, then the JVM's DEFAULT locale, then the base file (messages.properties).
 * That middle step surprises people: on a French computer, asking for Italian gives French. Setting the default
 * locale makes it predictable.
 *
 * MessageFormat formats numbers for the locale you give it (1,234 in English). In a pattern, a single quote is
 * special: write '' to get one. To print a number with no separators, use {0,number,#}.
 */
public final class ResourceBundleExample {

    public static void main(String[] args) {
        Locale.setDefault(Locale.ENGLISH);
        String base = "features.properties.messages";                       // dots, and no .properties
        for (Locale locale : List.of(Locale.ENGLISH, Locale.FRENCH, Locale.ITALIAN)) {
            ResourceBundle bundle = ResourceBundle.getBundle(base, locale);
            String pattern = bundle.getString("greeting");
            System.out.println(locale + ": " + new MessageFormat(pattern, locale).format(new Object[] {"Sam"}));
        }
        // en: Hello, Sam!
        // fr: Bonjour, Sam !
        // it: Hello, Sam!       (no Italian file, so the base file)

        Object[] big = {5_000_000};
        System.out.println(new MessageFormat("{0} views", Locale.ENGLISH).format(big));    // 5,000,000 views
        System.out.println(new MessageFormat("{0} views", Locale.GERMAN).format(big));     // 5.000.000 views
        System.out.println(new MessageFormat("{0,number,#} views", Locale.ENGLISH).format(big)); // 5000000 views
    }
}
