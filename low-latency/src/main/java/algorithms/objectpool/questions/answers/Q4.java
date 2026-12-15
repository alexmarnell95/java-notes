package algorithms.objectpool.questions.answers;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.infra.Blackhole;
import org.openjdk.jmh.profile.GCProfiler;
import support.Bench;

/**
 * Q4: When pooling isn't worth it.
 *
 * Allocating a SMALL object in the JVM is extremely cheap: a pointer bump in the thread's own allocation
 * buffer (TLAB), plus zeroing a few bytes. Short-lived objects die in the young generation, and a young
 * GC only touches LIVE objects, so dead ones cost almost nothing to collect. Escape analysis may even
 * remove the allocation completely (jit Q4). A pool adds its own work (bookkeeping, a likely cache miss
 * on the pooled object), and pooled objects are long-lived, so they move to the old generation, where
 * they make every young GC scan them for references.
 *
 * LARGE objects are different: allocating a 64 KB byte[] means zeroing 64 KB (and big arrays may skip the
 * TLAB, or with G1 become "humongous" objects when they're half a region or more). Reusing one avoids all
 * that.
 *
 * Results (with the GC profiler: allocated bytes per operation):
 *   allocateSmall   ~4.3 ns,   32 B/op        poolSmall   ~3.6 ns,  0 B/op     (about the same speed)
 *   allocateLarge   ~5.5 us,   65,552 B/op    poolLarge   ~4.0 ns,  0 B/op     (over 1,000 times faster)
 * So: pool BIG or EXPENSIVE-TO-CREATE things (buffers, connections, threads, parsers). For small objects,
 * pooling is about avoiding GC ACTIVITY (in a garbage-free system), not about speed per call. If you
 * already tolerate some GC, pooling small objects gains little and adds the bugs from Q2.
 *
 * Remember:
 * - Small allocations are nearly free per call; pooling them is for zero-GC systems, not speed.
 * - Pool large buffers and expensive resources: that's where pools clearly win.
 * - Pooled objects live long: they cost the GC something too (old generation, card scanning).
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class Q4 {

    static final class Small {
        long a;
        long b;
        int c;
    }

    final Q1.Pool<Small> smallPool = new Q1.Pool<>(16, Small::new);
    final Q1.Pool<byte[]> largePool = new Q1.Pool<>(4, () -> new byte[64 * 1024]);
    int counter;

    @Benchmark
    public void allocateSmall(Blackhole bh) {
        Small small = new Small();
        small.a = counter++;
        bh.consume(small);
    }

    @Benchmark
    public void poolSmall(Blackhole bh) {
        Small small = smallPool.acquire();
        small.a = counter++;
        bh.consume(small);
        smallPool.release(small);
    }

    @Benchmark
    public void allocateLarge(Blackhole bh) {
        byte[] buffer = new byte[64 * 1024];
        buffer[counter++ & 0xFFFF] = 1;
        bh.consume(buffer);
    }

    @Benchmark
    public void poolLarge(Blackhole bh) {
        byte[] buffer = largePool.acquire();
        buffer[counter++ & 0xFFFF] = 1;
        bh.consume(buffer);
        largePool.release(buffer);
    }

    public static void main(String[] args) {
        Bench.run(Q4.class, options -> options.addProfiler(GCProfiler.class));
        // allocateLarge   ~5,500 ns/op   allocated=65,552 B/op   (huge error: the GC runs during some iterations)
        // allocateSmall      ~4.3 ns/op   allocated=32 B/op
        // poolLarge          ~4.0 ns/op   allocated=0 B/op
        // poolSmall          ~3.6 ns/op   allocated=0 B/op
    }
}
