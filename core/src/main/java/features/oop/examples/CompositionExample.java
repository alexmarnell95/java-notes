package features.oop.examples;

/**
 * Composition: build a class out of other objects (HAS-A) and delegate work to them, instead of
 * extending. The parts can be swapped, even at runtime.
 *
 * Why not inheritance? DiskDocument and CloudDocument would each need their own class, an object could never
 * change from one to the other, and a second choice (encrypted or not) would double the number of classes.
 */
public final class CompositionExample {

    interface Storage {
        String save(String data);
    }

    static final class DiskStorage implements Storage {
        @Override
        public String save(String data) {
            return "saved to disk: " + data;
        }
    }

    static final class CloudStorage implements Storage {
        @Override
        public String save(String data) {
            return "uploaded to cloud: " + data;
        }
    }

    static final class Document {
        private final String title;
        private Storage storage;       // Document HAS-A Storage. Not final, so it can be swapped

        Document(String title, Storage storage) { // the part is passed in ("dependency injection")
            this.title = title;
            this.storage = storage;
        }

        String save() {
            return storage.save(title); // delegate the work to the part
        }

        void moveTo(Storage newStorage) {
            this.storage = newStorage;
        }
    }

    public static void main(String[] args) {
        Document notes = new Document("notes.txt", new DiskStorage());
        System.out.println(notes.save());   // saved to disk: notes.txt
        notes.moveTo(new CloudStorage());   // the same document, with a different part
        System.out.println(notes.save());   // uploaded to cloud: notes.txt
    }
}
