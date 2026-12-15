package features.oop.questions.attempts;

import java.util.HashSet;
import java.util.Set;

public class Q3 {
  static class Team{
    private final Set<String> members;

    public Team() {
      members = new HashSet<>();
    }

    public void addMember(String name) {
      members.add(name);
    }

    public Set<String> getMembers() {
      return members;
    }
  }

  static void main() {
    Team team = new Team();
    team.addMember("Bob");
    team.addMember("Simon");
    team.addMember("Peter");

    System.out.println(team.getMembers());
  }
}
