package features.properties.examples;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * ResourceBundle: pick messages_<lang>.properties for a Locale, and fill in {0} with MessageFormat.
 */
public final class ResourceBundleExample {

    public static void main(String[] args) {
        ResourceBundle fr = ResourceBundle.getBundle("features.properties.messages", Locale.FRENCH);
        System.out.println(MessageFormat.format(fr.getString("greeting"), "Alice")); // Bonjour, Alice !
    }
}
