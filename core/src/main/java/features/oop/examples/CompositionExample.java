package features.oop.examples;

/**
 * Composition: build a class out of other objects (HAS-A) and delegate work to them, instead of
 * extending. The parts can be swapped, even at runtime.
 */
public final class CompositionExample {

    interface Storage {
        void save(String data);
    }

    static final class DiskStorage implements Storage {
        @Override
        public void save(String data) {
            System.out.println("Saved to disk: " + data);
        }
    }

    static final class CloudStorage implements Storage {
        @Override
        public void save(String data) {
            System.out.println("Uploaded to cloud: " + data);
        }
    }

    static final class Document {
        private final Storage storage; // Document HAS-A Storage

        Document(Storage storage) {    // the part is passed in ("dependency injection")
            this.storage = storage;
        }

        void save(String text) {
            storage.save(text);        // delegate the work to the part
        }
    }

    public static void main(String[] args) {
        new Document(new DiskStorage()).save("notes.txt");
        new Document(new CloudStorage()).save("notes.txt");
    }
}
