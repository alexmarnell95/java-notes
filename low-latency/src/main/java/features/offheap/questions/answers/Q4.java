package features.offheap.questions.answers;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import support.Jvm;

/**
 * Q4: Memory-mapped files: sharing memory between processes.
 *
 * FileChannel.map(READ_WRITE, 0, size) maps a file into the process's address space. Reads and writes go
 * to the OS PAGE CACHE: no read()/write() system calls, no copying. Two processes that map the same file
 * see the SAME physical memory, so a write by one is visible to the other almost immediately: the fastest
 * way for two processes on one machine to talk (a few hundred ns).
 *
 * The same rules as threads apply (memory model): publish with release, read with acquire. Here the
 * parent writes each message's body, then does setRelease on a sequence number at offset 0. The child JVM
 * spins on getAcquire(sequence) and then reads the body. That's exactly how Chronicle Queue (appending to
 * mapped files) and Aeron's IPC (a mapped log buffer in /dev/shm) work.
 *
 * Persistence: the data lives in the FILE. When both processes exit, the OS still writes the dirty pages
 * to disk eventually (even if a process crashes; only a machine crash/power loss can lose them).
 * MappedByteBuffer.force() flushes to disk NOW (slow: only if you need durability at that point).
 * A mapping is released only when the buffer is garbage collected (like Q1), and on Windows the file
 * can't be deleted while it's mapped.
 *
 * Remember:
 * - Memory-mapped file = shared memory between processes, backed by a file, without system calls.
 * - Coordinate with release/acquire (VarHandle views), exactly as between threads.
 * - The OS persists it; force() if you need it on disk now. Chronicle Queue and Aeron are built on this.
 * - Every process must set the same byte order on its mapping. (Leave one side on the big-endian default
 *   and it reads nonsense: the sum here came out as 1328280415097585664 before map() set the order.)
 */
public final class Q4 {

    static final VarHandle LONGS = MethodHandles.byteBufferViewVarHandle(long[].class, ByteOrder.nativeOrder());
    static final int SEQUENCE = 0;              // offset of the "last message written" counter
    static final int BODY = 64;                 // messages start here, one 16-byte slot each: [seq][value]
    static final int MESSAGES = 1_000;

    static MappedByteBuffer map(Path file) throws IOException {
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE)) {
            MappedByteBuffer buffer = channel.map(FileChannel.MapMode.READ_WRITE, 0, BODY + MESSAGES * 16L);   // outlives the channel
            buffer.order(ByteOrder.nativeOrder());       // BOTH processes must use the same byte order (Q2)
            return buffer;
        }
    }

    static void reader(Path file) throws IOException {
        MappedByteBuffer shared = map(file);
        long sum = 0;
        for (long next = 1; next <= MESSAGES; next++) {
            while ((long) LONGS.getAcquire(shared, SEQUENCE) < next) {
                Thread.onSpinWait();
            }
            int slot = BODY + (int) (next - 1) * 16;
            sum += shared.getLong(slot + 8);
        }
        System.out.println("child JVM read " + MESSAGES + " messages through the mapped file, sum of values " + sum);
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length > 0) {
            reader(Path.of(args[0]));
            return;
        }
        Path file = Files.createTempFile("offheap-q4", ".dat");
        MappedByteBuffer shared = map(file);
        Thread child = new Thread(() -> Jvm.runAndCapture(Q4.class, List.of(), file.toString()).forEach(System.out::println));
        child.start();                                            // the reader is another PROCESS
        Thread.sleep(500);
        for (long seq = 1; seq <= MESSAGES; seq++) {
            int slot = BODY + (int) (seq - 1) * 16;
            shared.putLong(slot, seq);                            // 1. write the message body...
            shared.putLong(slot + 8, seq * 10);
            LONGS.setRelease(shared, SEQUENCE, seq);              // 2. ...then publish it
        }
        child.join();
        System.out.println("bytes in the file afterwards: " + Files.size(file) + ", last sequence "
                + (long) LONGS.getAcquire(shared, SEQUENCE));
        // child JVM read 1000 messages through the mapped file, sum of values 5005000
        // bytes in the file afterwards: 16064, last sequence 1000
        // (the temp file can't be deleted on Windows while it's mapped; it's cleaned up with the temp folder)
    }
}
