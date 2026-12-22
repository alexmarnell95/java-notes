package features.streams.examples;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * groupingBy(key) splits elements into a Map<Key, List<Element>>. A second, "downstream", collector says
 * what to do with each group instead of making a List: count it, sum it, average it, map it...
 * groupingBy(key, TreeMap::new, downstream) also gives sorted keys.
 * partitioningBy(condition) is the yes/no version: the keys are always true and false.
 */
public final class GroupingExample {

    record Trip(String country, String mode, int km) {
    }

    public static void main(String[] args) {
        List<Trip> trips = List.of(new Trip("Spain", "train", 300), new Trip("Italy", "car", 100),
                new Trip("Spain", "car", 500), new Trip("Spain", "car", 40), new Trip("Italy", "train", 60));

        Map<String, List<Trip>> groups = trips.stream().collect(Collectors.groupingBy(Trip::country));
        System.out.println(groups.get("Italy").size());          // 2

        Map<String, Long> counts = trips.stream()
                .collect(Collectors.groupingBy(Trip::country, TreeMap::new, Collectors.counting()));
        System.out.println(counts);                              // {Italy=2, Spain=3}

        Map<String, List<Integer>> distances = trips.stream()
                .collect(Collectors.groupingBy(Trip::country, TreeMap::new,
                        Collectors.mapping(Trip::km, Collectors.toList()))); // each group: just the km
        System.out.println(distances);                           // {Italy=[100, 60], Spain=[300, 500, 40]}

        Map<String, Double> averages = trips.stream()
                .collect(Collectors.groupingBy(Trip::country, TreeMap::new, Collectors.averagingInt(Trip::km)));
        System.out.println(averages);                            // {Italy=80.0, Spain=280.0}

        Map<Boolean, List<Integer>> farOrNear = trips.stream()
                .collect(Collectors.partitioningBy(t -> t.km() >= 100, Collectors.mapping(Trip::km, Collectors.toList())));
        System.out.println(farOrNear);                           // {false=[40, 60], true=[300, 100, 500]}

        // Group within a group, then stream the result's entries to pick the biggest in each
        Map<String, Map<String, Integer>> kmByMode = trips.stream()
                .collect(Collectors.groupingBy(Trip::country, TreeMap::new,
                        Collectors.groupingBy(Trip::mode, Collectors.summingInt(Trip::km)))); // summingDouble also exists
        kmByMode.forEach((country, modes) -> {
            String top = modes.entrySet().stream()
                    .max(Map.Entry.comparingByValue())           // an Optional: empty if there were no entries
                    .map(Map.Entry::getKey)
                    .orElse("none");
            System.out.println(country + ": mostly by " + top);
        });
        // Italy: mostly by car
        // Spain: mostly by car

        // Two steps: work out one number from the map, then filter the map with it
        double average = averages.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);
        List<String> above = averages.entrySet().stream()
                .filter(e -> e.getValue() > average)
                .map(Map.Entry::getKey)
                .toList();
        System.out.println(above);                               // [Spain]
    }
}
