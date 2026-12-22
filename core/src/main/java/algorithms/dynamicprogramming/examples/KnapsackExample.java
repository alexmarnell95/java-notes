package algorithms.dynamicprogramming.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * 0/1 knapsack: choose items to get the most value within a limit, each at most once.
 *
 * best[i][m] = the most fun from the first i activities with m minutes. For each one there are two choices:
 *   skip it   best[i-1][m]
 *   take it   best[i-1][m - its minutes] + its fun, if it fits
 * Looking at row i-1 is what stops an activity being used twice. O(items x limit).
 *
 * Greedy (best fun per minute first) can fail, because it may leave a gap nothing fits into. To see WHAT was chosen, walk back: if
 * best[i][m] differs from the row above, item i was taken.
 */
public final class KnapsackExample {

    record Activity(String name, int minutes, int fun) {
    }

    static List<String> plan(List<Activity> activities, int minutes) {
        int[][] best = new int[activities.size() + 1][minutes + 1];      // row 0: no activities, so no fun
        for (int i = 1; i <= activities.size(); i++) {
            Activity a = activities.get(i - 1);
            for (int m = 0; m <= minutes; m++) {
                best[i][m] = best[i - 1][m];                             // skip it
                if (a.minutes() <= m) {
                    best[i][m] = Math.max(best[i][m], best[i - 1][m - a.minutes()] + a.fun()); // or take it
                }
            }
        }
        List<String> chosen = new ArrayList<>();
        int m = minutes;
        for (int i = activities.size(); i > 0; i--) {
            if (best[i][m] != best[i - 1][m]) {                          // it made a difference, so it was taken
                chosen.add(activities.get(i - 1).name());
                m -= activities.get(i - 1).minutes();
            }
        }
        System.out.println("fun " + best[activities.size()][minutes]);
        return chosen;
    }

    public static void main(String[] args) {
        List<Activity> park = List.of(new Activity("coaster", 60, 100), new Activity("slide", 50, 80), new Activity("maze", 50, 75));
        System.out.println(plan(park, 100));     // fun 155, then [maze, slide]: greedy takes the coaster first, and nothing else fits
    }
}
