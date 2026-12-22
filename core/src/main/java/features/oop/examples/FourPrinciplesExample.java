package features.oop.examples;

import java.util.List;

/**
 * The four principles of object-oriented programming in one small example:
 * 1. ENCAPSULATION: keep data private, and control access through methods.
 * 2. ABSTRACTION: show WHAT something does, and hide HOW.
 * 3. INHERITANCE: a subclass reuses and extends its parent.
 * 4. POLYMORPHISM: the same call does the right thing for each object's actual type.
 */
public final class FourPrinciplesExample {

    abstract static class Instrument {                    // 2. abstraction: play() says what, not how
        private final String owner;                       // 1. encapsulation: private, read-only from outside

        Instrument(String owner) {
            this.owner = owner;
        }

        String owner() {
            return owner;
        }

        abstract String play();
    }

    static final class Drum extends Instrument {          // 3. inheritance: gets owner() for free
        Drum(String owner) {
            super(owner);
        }

        @Override
        String play() {
            return "boom";
        }
    }

    static final class Flute extends Instrument {
        Flute(String owner) {
            super(owner);
        }

        @Override
        String play() {
            return "toot";
        }
    }

    public static void main(String[] args) {
        List<Instrument> band = List.of(new Drum("Ann"), new Flute("Ben"));
        for (Instrument instrument : band) {
            System.out.println(instrument.owner() + ": " + instrument.play()); // 4. polymorphism
        }
        // Ann: boom
        // Ben: toot
    }
}
