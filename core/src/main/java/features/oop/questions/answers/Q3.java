package features.oop.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Q3: Protecting a list field.
 *
 * Making the field private isn't enough on its own. If getMembers() returned the real list, callers could
 * call add() or clear() on it directly and skip addMember()'s checks. So we copy on the way out (and on
 * the way in, for the same reason).
 *
 * Remember:
 * - A private field holding a mutable object (a List, Map, Date, array...) can still "leak". Returning it
 *   hands the caller a reference to the very same object, which they can then change.
 * - final only stops the field being pointed at a different list. It does NOT stop the list itself
 *   being changed.
 * - Copy on the way OUT: List.copyOf(list) returns an unmodifiable snapshot. Alternatively,
 *   Collections.unmodifiableList(list) returns a read-only VIEW that shows later changes.
 * - Copy on the way IN: if you store a list the caller gave you, they still hold a reference to it and
 *   can change it later. These are called defensive copies.
 */
public final class Q3 {

    static final class Team {
        private final String name;
        private final List<String> members = new ArrayList<>();

        Team(String name, List<String> initialMembers) {
            this.name = Objects.requireNonNull(name);
            for (String member : initialMembers) {
                addMember(member); // copies in, and runs the same checks as everyone else
            }
        }

        public void addMember(String member) {
            if (member == null || member.isBlank()) {
                throw new IllegalArgumentException("member name is required");
            }
            if (members.contains(member)) {
                throw new IllegalArgumentException(member + " is already in " + name);
            }
            members.add(member);
        }

        public List<String> getMembers() {
            return List.copyOf(members);
        }

        public String getName() {
            return name;
        }
    }

    public static void main(String[] args) {
        List<String> starters = new ArrayList<>(List.of("Alice", "Bob"));
        Team team = new Team("Platform", starters);

        starters.add("Mallory"); // changing the caller's list doesn't affect the team
        team.addMember("Carol");

        try {
            team.getMembers().add("Eve");
        } catch (UnsupportedOperationException e) {
            System.out.println("Can't modify the returned list");
        }
        System.out.println(team.getName() + ": " + team.getMembers()); // [Alice, Bob, Carol]
    }
}
