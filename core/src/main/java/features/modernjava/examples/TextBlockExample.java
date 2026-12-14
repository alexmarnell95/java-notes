package features.modernjava.examples;

/**
 * Text blocks: multi-line strings with automatic indentation stripping.
 */
public final class TextBlockExample {

    public static void main(String[] args) {
        String html = """
                <ul>
                  <li>%s</li>
                </ul>
                """.formatted("item");
        System.out.print(html);
    }
}
