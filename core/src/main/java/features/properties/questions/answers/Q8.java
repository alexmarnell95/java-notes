package features.properties.questions.answers;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Q8: ResourceBundle for translations.
 *
 * ResourceBundle.getBundle("base.name", locale) picks the best matching file: messages_fr_CA, then
 * messages_fr, then the default locale's file, then the base messages.properties. A missing translation
 * falls back to the base file, which is what happens for German here.
 *
 * Remember:
 * - Name the files base_language[_COUNTRY].properties, and give the bundle name as a dotted classpath
 *   path, with no extension.
 * - Keep messages as patterns with {0}, {1} placeholders, and fill them with MessageFormat. MessageFormat
 *   also formats numbers and dates for the locale. A single quote ' is special in MessageFormat:
 *   write '' for a literal one.
 * - Since Java 9, bundle .properties files are read as UTF-8.
 * - Lookup also falls back to the JVM's DEFAULT locale before the base file. Tests can behave
 *   differently on machines with a different default locale.
 */
public final class Q8 {

    static String message(Locale locale, String key, Object... args) {
        ResourceBundle bundle = ResourceBundle.getBundle("features.properties.messages", locale);
        return new MessageFormat(bundle.getString(key), locale).format(args);
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.ENGLISH); // make the fallback predictable for this demo
        for (Locale locale : new Locale[] {Locale.ENGLISH, Locale.FRENCH, Locale.GERMAN}) {
            System.out.println(locale.getDisplayLanguage() + ": " + message(locale, "greeting", "Alice")
                    + " " + message(locale, "items", 1_234));
        }
    }
}
