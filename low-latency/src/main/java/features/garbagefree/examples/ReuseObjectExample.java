package features.garbagefree.examples;

/**
 * Reuse one mutable object and one StringBuilder for every message instead of creating new ones.
 */
public final class ReuseObjectExample {

    static final class Quote {
        long bid;
        long ask;

        Quote set(long bid, long ask) {     // overwrite every field
            this.bid = bid;
            this.ask = ask;
            return this;
        }
    }

    private static final Quote QUOTE = new Quote();
    private static final StringBuilder TEXT = new StringBuilder(64);

    public static void main(String[] args) {
        for (int i = 0; i < 3; i++) {
            Quote quote = QUOTE.set(100 + i, 101 + i);           // no new Quote
            TEXT.setLength(0);                                    // no new StringBuilder
            TEXT.append(quote.bid).append(" / ").append(quote.ask);
            System.out.println(TEXT);                             // 100 / 101, 101 / 102, 102 / 103
        }
    }
}
