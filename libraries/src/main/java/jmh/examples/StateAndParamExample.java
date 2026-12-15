package jmh.examples;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import support.Bench;

/**
 * Inputs built in @Setup, and the benchmark repeated for each @Param value.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class StateAndParamExample {

    @Param({"1000", "100000"})
    int size;

    Map<Integer, Integer> hashMap;
    Map<Integer, Integer> treeMap;
    int key;

    @Setup
    public void fill() {
        hashMap = new HashMap<>();
        treeMap = new TreeMap<>();
        for (int i = 0; i < size; i++) {
            hashMap.put(i, i);
            treeMap.put(i, i);
        }
        key = size / 2;
    }

    @Benchmark
    public Integer hashMapGet() {
        return hashMap.get(key);              // O(1)
    }

    @Benchmark
    public Integer treeMapGet() {
        return treeMap.get(key);              // O(log n): grows with size
    }

    public static void main(String[] args) {
        Bench.run(StateAndParamExample.class);
    }
}
