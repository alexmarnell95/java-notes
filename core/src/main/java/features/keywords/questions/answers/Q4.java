package features.keywords.questions.answers;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Q4: Static nested or inner class?
 *
 * - Song: a title and a length. It doesn't need to know which playlist it's in (the same song can be
 *   in many), so it should be a STATIC nested class (or a top-level class, or a record, which is
 *   implicitly static when nested).
 * - The iterator: it walks THIS playlist's songs, so it really needs the outer instance. An INNER class
 *   is right here (ArrayList's own iterator is an inner class for the same reason).
 *
 * The leak: an inner class that uses the outer object gets a hidden field, this$0, pointing at it
 * (see examples/StaticNestedClassExample). Keep one inner Song, and the WHOLE playlist (here with
 * 50 MB of cover art) stays reachable, so the GC can't free it. The demo holds a Song, drops the
 * playlist, runs the GC, and checks with a WeakReference whether the playlist was collected.
 * (System.gc() is only a request, but on a normal JVM it runs a full collection.)
 *
 * Remember:
 * - Nested class that doesn't need the outer object -> static. That's most of them.
 * - Inner (non-static) classes that use the outer object hold a hidden reference to it: a leak risk.
 * - Iterators and similar "views" of the outer object are the right place for inner classes.
 */
public final class Q4 {

    static final class Playlist implements Iterable<Playlist.Song> {
        private final String name;
        private final byte[] coverArt = new byte[50_000_000];
        private final List<Song> songs = new ArrayList<>();

        Playlist(String name) {
            this.name = name;
        }

        /** Doesn't need a Playlist: static. */
        static final class Song {
            final String title;
            final int seconds;

            Song(String title, int seconds) {
                this.title = title;
                this.seconds = seconds;
            }
        }

        /** The wrong choice: an inner Song that uses the playlist (to print its name). */
        final class InnerSong {
            final String title;

            InnerSong(String title) {
                this.title = title;
            }

            @Override
            public String toString() {
                return title + " (from " + name + ")";          // uses Playlist.this.name
            }
        }

        void add(Song song) {
            songs.add(song);
        }

        /** Needs THIS playlist's songs: an inner class is right. */
        private final class SongIterator implements Iterator<Song> {
            private int next;

            @Override
            public boolean hasNext() {
                return next < songs.size();
            }

            @Override
            public Song next() {
                return songs.get(next++);
            }
        }

        @Override
        public Iterator<Song> iterator() {
            return new SongIterator();
        }
    }

    static boolean collected(WeakReference<?> ref) throws InterruptedException {
        for (int i = 0; i < 5 && ref.get() != null; i++) {
            System.gc();
            Thread.sleep(20);
        }
        return ref.get() == null;
    }

    public static void main(String[] args) throws InterruptedException {
        Playlist mix = new Playlist("mix");
        mix.add(new Playlist.Song("Intro", 95));
        mix.add(new Playlist.Song("Outro", 120));
        for (Playlist.Song song : mix) {                       // uses the inner SongIterator
            System.out.println(song.title + " " + song.seconds + "s");
        }

        Playlist first = new Playlist("first");
        Playlist.Song kept = new Playlist.Song("Kept song", 200);
        first.add(kept);
        WeakReference<Playlist> firstRef = new WeakReference<>(first);
        first = null;                                          // only `kept` is still referenced
        System.out.println("keeping a static Song: playlist collected? " + collected(firstRef));

        Playlist second = new Playlist("second");
        Playlist.InnerSong keptInner = second.new InnerSong("Kept inner song");
        WeakReference<Playlist> secondRef = new WeakReference<>(second);
        second = null;
        System.out.println("keeping an inner Song:  playlist collected? " + collected(secondRef)
                + "   (" + keptInner + " still holds it)");
        // Intro 95s
        // Outro 120s
        // keeping a static Song: playlist collected? true
        // keeping an inner Song:  playlist collected? false   (Kept inner song (from second) still holds it)
    }
}
