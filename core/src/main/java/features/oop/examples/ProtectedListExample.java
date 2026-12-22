package features.oop.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * Protecting a list field. Returning the list itself lets any caller change it and skip your rules, even
 * though the field is private and final. Return one of these instead:
 *   List.copyOf(list)                    a snapshot, frozen at this moment
 *   Collections.unmodifiableList(list)   a read-only view that shows later changes, and is cheap
 * Callers who try to change either get an UnsupportedOperationException.
 */
public final class ProtectedListExample {

    static final class Playlist {
        private final List<String> songs = new ArrayList<>();

        void add(String song) {                             // the only way in, so the rules always apply
            if (song == null || song.isBlank()) {
                throw new IllegalArgumentException("blank song");
            }
            if (songs.contains(song)) {
                throw new IllegalArgumentException("already added: " + song);
            }
            songs.add(song);
        }

        List<String> leakySongs() {
            return songs;                                   // bad: hands out the real list
        }

        List<String> songs() {
            return List.copyOf(songs);                      // good
        }
    }

    public static void main(String[] args) {
        Playlist playlist = new Playlist();
        playlist.add("Hello");
        try {
            playlist.add("Hello");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());             // already added: Hello
        }
        try {
            playlist.songs().add("sneaky");
        } catch (UnsupportedOperationException e) {
            System.out.println("can't change it");          // can't change it
        }
        playlist.leakySongs().add("");                      // skips every rule
        System.out.println(playlist.songs().size());        // 2: a blank song got in
    }
}
