package algorithms.searching.examples;

import java.util.Arrays;

/**
 * Binary search on the ANSWER: there's no array, just a range of possible answers and a yes/no check. It works
 * when the check is MONOTONIC: once it changes from no to yes (or yes to no), it never changes back.
 *
 * Here: the slowest speed (pages an hour) that finishes all the books in time. If 5 works, 6 does too.
 */
public final class SearchOnAnswerExample {

    static boolean finishes(int[] books, int pagesPerHour, int hours) {
        long needed = 0;                                                   // long: the total could overflow an int
        for (int pages : books) {
            needed += (pages + pagesPerHour - 1) / pagesPerHour;           // division, rounded up
        }
        return needed <= hours;
    }

    static int slowestSpeed(int[] books, int hours) {
        if (hours < books.length) {
            throw new IllegalArgumentException("at least one hour per book is needed");
        }
        int low = 1;                                                       // the smallest possible answer
        int high = Arrays.stream(books).max().orElseThrow();               // surely enough: one hour per book
        int answer = high;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (finishes(books, mid, hours)) {
                answer = mid;                                              // works: remember it, and try slower
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return answer;
    }

    /** The biggest whole number whose cube is <= n: here "works" means try BIGGER. */
    static long cubeRoot(long n) {
        long low = 0;
        long high = 2_000_000;                                             // 2,097,152 cubed overflows a long
        long answer = 0;
        while (low <= high) {
            long mid = low + (high - low) / 2;
            if (mid == 0 || mid <= n / mid / mid) {                        // not mid * mid * mid <= n: avoids overflow
                answer = mid;
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return answer;
    }

    public static void main(String[] args) {
        System.out.println(slowestSpeed(new int[] {30, 11, 23, 4, 20}, 6)); // 23
        System.out.println(slowestSpeed(new int[] {30, 11, 23, 4, 20}, 5)); // 30
        System.out.println(cubeRoot(26) + " " + cubeRoot(27) + " " + cubeRoot(0)); // 2 3 0
    }
}
