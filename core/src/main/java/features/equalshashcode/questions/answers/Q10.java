package features.equalshashcode.questions.answers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Q10: Putting it together: a book catalogue.
 *
 * Identity = ISBN, so equals(), hashCode() and compareTo() all use only the ISBN. That keeps them
 * consistent with each other (Q2, Q8). Sorting for display (author, then title) is a separate
 * Comparator (Q9), because it's just one way of viewing the books, not what makes two books the same.
 *
 * Why a class, not a record: a record's equals() always compares EVERY component, so a typo in the title
 * would make two copies of the same book unequal. You can override equals() in a record, but that
 * surprises readers, who expect a record to be equal when all its fields are.
 *
 * Remember:
 * - Decide what IDENTITY means for your class first, then base equals, hashCode AND compareTo on exactly
 *   those fields.
 * - Natural order (Comparable) = identity. Display orders = Comparators.
 * - map.merge(key, 1, Integer::sum) is a neat way to count: it puts 1 if the key is missing, otherwise
 *   adds 1 to the current count.
 * - A HashMap keeps the FIRST key object it was given. A later equal key updates the value but doesn't
 *   replace the key, so the first title spelling is the one that's kept.
 */
public final class Q10 {

    static final class Book implements Comparable<Book> {
        private final String isbn;
        private final String title;
        private final String author;

        Book(String isbn, String title, String author) {
            this.isbn = Objects.requireNonNull(isbn);
            this.title = Objects.requireNonNull(title);
            this.author = Objects.requireNonNull(author);
        }

        String isbn() {
            return isbn;
        }

        String title() {
            return title;
        }

        String author() {
            return author;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Book other)) {
                return false;
            }
            return isbn.equals(other.isbn);
        }

        @Override
        public int hashCode() {
            return isbn.hashCode();
        }

        @Override
        public int compareTo(Book other) {
            return isbn.compareTo(other.isbn); // consistent with equals: 0 exactly when the ISBNs match
        }

        @Override
        public String toString() {
            return author + " - " + title + " [" + isbn + "]";
        }
    }

    static final Comparator<Book> BY_AUTHOR_THEN_TITLE =
            Comparator.comparing(Book::author).thenComparing(Book::title);

    public static void main(String[] args) {
        List<Book> scanned = List.of(
                new Book("978-0134685991", "Effective Java", "Joshua Bloch"),
                new Book("978-0321349606", "Java Concurrency in Practice", "Brian Goetz"),
                new Book("978-0134685991", "Effective Java 3rd Ed.", "Joshua Bloch"), // same ISBN, different title
                new Book("978-0596009205", "Head First Java", "Kathy Sierra"),
                new Book("978-0321349606", "Java Concurrency in Practice", "Brian Goetz"));

        Map<Book, Integer> copies = new HashMap<>();
        for (Book book : scanned) {
            copies.merge(book, 1, Integer::sum);
        }

        List<Book> unique = new ArrayList<>(copies.keySet());
        unique.sort(BY_AUTHOR_THEN_TITLE);
        for (Book book : unique) {
            System.out.println(copies.get(book) + " x " + book);
        }
    }
}
