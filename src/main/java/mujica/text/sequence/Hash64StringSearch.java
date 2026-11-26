package mujica.text.sequence;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

@CodeHistory(date = "2026/5/11")
class Hash64StringSearch implements StringSearch {

    private static long power(long base, long exponent) {
        long product = base;
        for (int shift = Long.SIZE - 2 - Long.numberOfLeadingZeros(exponent); shift >= 0; shift--) {
            product = Math.multiplyExact(product, product);
            if ((exponent & (1L << shift)) != 0) {
                product = Math.multiplyExact(product, base);
            }
        }
        return product;
    }

    @NotNull
    final String pattern;

    final long multiplier;

    final long premultiplied;

    final long patternHash;

    public Hash64StringSearch(@NotNull String pattern, long multiplier) {
        super();
        if (pattern.isEmpty() || multiplier == 0L) {
            throw new IllegalArgumentException();
        }
        this.pattern = pattern;
        this.multiplier = multiplier;
        final int patternLength = pattern.length();
        this.premultiplied = power(multiplier, patternLength);
        long hash = 0L;
        for (int index = 0; index < patternLength; index++) {
            hash = hash * multiplier + pattern.charAt(index);
        }
        this.patternHash = hash;
    }

    @Override
    public int firstIndexOf(@NotNull CharSequence string) {
        final int patternLength = pattern.length();
        final int fullLength = string.length();
        long segmentHash = 0L;
        int index;
        for (index = 0; index < patternLength; index++) {
            segmentHash = segmentHash * multiplier + string.charAt(index);
        }
        while (true) {
            if (segmentHash == patternHash && CharSequence.compare(string.subSequence(index - patternLength, index), pattern) == 0) {
                return index;
            }
            if (index < fullLength) {
                segmentHash = segmentHash * multiplier + string.charAt(index) - premultiplied * string.charAt(index - patternLength);
                index++;
            } else {
                break;
            }
        }
        return -1;
    }
}
