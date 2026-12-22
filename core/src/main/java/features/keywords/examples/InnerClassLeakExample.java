package features.keywords.examples;

import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * When an inner (non-static) class is right, and how it can leak memory.
 * - PageIterator reads the book's pages, so it NEEDS the outer object: an inner class.
 * - Bookmark only has its own data: static.
 * - LeakyBookmark uses the book's title, so it secretly keeps the whole Book alive.
 *
 * WeakReference is the test: it doesn't keep its object alive, so get() returns null once it's been
 * collected. (System.gc() is only a request, but it works reliably enough for a demo.)
 */
public final class InnerClassLeakExample {

    static final class Book implements Iterable<String> {
        private final String title;
        private final List<String> pages;
        private final byte[] scan = new byte[20_000_000];          // something big, to make a leak matter

        Book(String title, List<String> pages) {
            this.title = title;
            this.pages = pages;
        }

        @Override
        public Iterator<String> iterator() {                       // makes for (String page : book) work
            return new PageIterator();
        }

        private final class PageIterator implements Iterator<String> { // inner: uses `pages` directly
            private int next;

            @Override
            public boolean hasNext() {
                return next < pages.size();
            }

            @Override
            public String next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return pages.get(next++);
            }
        }

        static final class Bookmark {                              // static: no link to a Book
            final int page;

            Bookmark(int page) {
                this.page = page;
            }
        }

        final class LeakyBookmark {                                // inner: hidden reference to its Book
            @Override
            public String toString() {
                return "in " + title;
            }
        }
    }

    public static void main(String[] args) {
        Book book = new Book("Java", List.of("one", "two"));
        for (String page : book) {
            System.out.print(page + " ");                          // one two
        }
        System.out.println();

        WeakReference<Book> watcher = new WeakReference<>(book);
        Book.Bookmark bookmark = new Book.Bookmark(3);
        book = null;                                               // drop our only reference to the book
        System.gc();
        System.out.println("static: collected " + (watcher.get() == null) + ", page " + bookmark.page);  // static: collected true, page 3

        Book second = new Book("Go", List.of());
        WeakReference<Book> secondWatcher = new WeakReference<>(second);
        Book.LeakyBookmark leaky = second.new LeakyBookmark();     // note the syntax: outer.new Inner()
        second = null;
        System.gc();
        System.out.println("inner:  collected " + (secondWatcher.get() == null) + ", " + leaky); // inner:  collected false, in Go
    }
}
