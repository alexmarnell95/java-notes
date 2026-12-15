package features.garbagefree.questions.answers;

import java.nio.charset.StandardCharsets;
import support.Jvm;

/**
 * Q4: Text without Strings: numbers to ASCII bytes.
 *
 * Protocols such as FIX are ASCII text, and logs are text, so hot paths often need numbers as text. But
 * Long.toString allocates a String (and its byte[]), and Long.parseLong needs a String to read from.
 *
 * The garbage-free way: work on BYTES directly.
 * - Writing: produce the digits from the right (value % 10, value / 10) into a reusable byte[], ByteBuffer
 *   or Agrona buffer. Agrona's MutableDirectBuffer.putLongAscii does exactly this.
 * - Parsing: digit = b - '0'; value = value * 10 + digit, over a range of bytes.
 * No String ever exists, so nothing is allocated, and the bytes can go straight to a socket or file.
 *
 * Remember:
 * - Strings are immutable: every new piece of text allocates. Hot paths use byte[]/buffers instead.
 * - Digits: '0' + (value % 10) from the right; parsing: value * 10 + (b - '0').
 * - Agrona's buffers have putIntAscii/putLongAscii/parseLongAscii built in.
 */
public final class Q4 {

    /** Writes value as ASCII digits at offset; returns the number of bytes written. */
    static int putLongAscii(byte[] buffer, int offset, long value) {
        if (value == 0) {
            buffer[offset] = '0';
            return 1;
        }
        boolean negative = value < 0;
        long remaining = value;
        int digits = 0;
        for (long v = value; v != 0; v /= 10) {
            digits++;
        }
        int length = digits + (negative ? 1 : 0);
        int position = offset + length - 1;
        while (remaining != 0) {
            buffer[position--] = (byte) ('0' + Math.abs(remaining % 10));
            remaining /= 10;
        }
        if (negative) {
            buffer[offset] = '-';
        }
        return length;
    }

    /** Parses ASCII digits (with an optional leading '-') from buffer[offset, offset + length). */
    static long parseLongAscii(byte[] buffer, int offset, int length) {
        boolean negative = buffer[offset] == '-';
        long value = 0;
        for (int i = offset + (negative ? 1 : 0); i < offset + length; i++) {
            int digit = buffer[i] - '0';
            if (digit < 0 || digit > 9) {
                throw new NumberFormatException("not a digit at " + i);
            }
            value = value * 10 + digit;
        }
        return negative ? -value : value;
    }

    static long checksum;

    public static void main(String[] args) {
        byte[] buffer = new byte[32];
        int length = putLongAscii(buffer, 0, -1_234_567);
        System.out.println("written: " + new String(buffer, 0, length, StandardCharsets.US_ASCII)   // (a String only to print it)
                + ", parsed back: " + parseLongAscii(buffer, 0, length));

        for (int round = 0; round < 2; round++) {                  // round 0 warms up
            long before = Jvm.allocatedBytes();
            for (long price = 0; price < 1_000_000; price++) {
                String text = Long.toString(price * 7);
                checksum += Long.parseLong(text);
            }
            long stringBytes = Jvm.allocatedBytes() - before;

            before = Jvm.allocatedBytes();
            for (long price = 0; price < 1_000_000; price++) {
                int written = putLongAscii(buffer, 0, price * 7);
                checksum += parseLongAscii(buffer, 0, written);
            }
            long byteBytes = Jvm.allocatedBytes() - before;
            if (round == 1) {
                System.out.printf("Long.toString + parseLong: %,d bytes for 1,000,000 numbers%n", stringBytes);
                System.out.printf("ASCII bytes in a byte[]:   %,d bytes%n", byteBytes);
            }
        }
        // written: -1234567, parsed back: -1234567
        // Long.toString + parseLong: 35,010,000 bytes for 1,000,000 numbers   (~35 bytes per number)
        // ASCII bytes in a byte[]:   0 bytes
    }
}
