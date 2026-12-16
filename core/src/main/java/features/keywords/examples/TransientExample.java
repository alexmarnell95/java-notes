package features.keywords.examples;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * transient: "don't serialise this field". When Java serialisation (ObjectOutputStream) writes the
 * object, transient fields are skipped, and after reading it back they hold their default value
 * (null, 0, false). The constructor is NOT run on deserialisation, so field initialisers don't run either.
 *
 * Use it for fields that:
 * - must not leave the process: passwords, tokens, keys
 * - can be recalculated: caches, derived values (recompute them lazily, as below)
 * - can't be serialised: threads, sockets, locks, loggers
 *
 * Java's built-in serialisation is rarely used for new code now (JSON with Jackson, or binary formats
 * such as SBE, are the usual choices), but transient still shows up in older code, in caches and
 * sessions, and in JDK classes such as ArrayList and HashMap.
 */
public final class TransientExample {

    static final class Session implements Serializable {
        private static final long serialVersionUID = 1L;

        private final String user;
        private transient String password;                 // never written out
        private transient int cachedHash;                  // recalculated when needed

        Session(String user, String password) {
            this.user = user;
            this.password = password;
        }

        int hash() {
            if (cachedHash == 0) {
                cachedHash = user.hashCode();              // recompute lazily after deserialisation
            }
            return cachedHash;
        }

        @Override
        public String toString() {
            return "Session{user=" + user + ", password=" + password + ", cachedHash=" + cachedHash + "}";
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Session session = new Session("alice", "secret");
        session.hash();
        System.out.println("before: " + session);

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(session);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            Session copy = (Session) in.readObject();
            System.out.println("after:  " + copy);
            copy.hash();
            System.out.println("hash() recalculated it: " + copy);
        }
        // before: Session{user=alice, password=secret, cachedHash=92903040}
        // after:  Session{user=alice, password=null, cachedHash=0}
        // hash() recalculated it: Session{user=alice, password=null, cachedHash=92903040}
    }
}
