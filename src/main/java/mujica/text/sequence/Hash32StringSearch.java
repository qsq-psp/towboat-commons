package mujica.text.sequence;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

@CodeHistory(date = "2026/4/28")
class Hash32StringSearch implements StringSearch {

    private static int power(int base, int exponent) {
        int product = base;
        for (int shift = Integer.SIZE - 2 - Integer.numberOfLeadingZeros(exponent); shift >= 0; shift--) {
            product *= product;
            if ((exponent & (1 << shift)) != 0) {
                product *= base;
            }
        }
        return product;
    }

    @NotNull
    final String pattern;

    final int multiplier;

    final int premultiplied;

    final int patternHash;

    Hash32StringSearch(@NotNull String pattern, int multiplier) {
        super();
        if (pattern.isEmpty() || multiplier == 0) {
            throw new IllegalArgumentException();
        }
        this.pattern = pattern;
        this.multiplier = multiplier;
        final int patternLength = pattern.length();
        this.premultiplied = power(multiplier, patternLength);
        int hash = 0;
        for (int index = 0; index < patternLength; index++) {
            hash = hash * multiplier + pattern.charAt(index);
        }
        this.patternHash = hash;
    }

    @Override
    public int firstIndexOf(@NotNull CharSequence string) {
        final int patternLength = pattern.length();
        final int fullLength = string.length();
        int segmentHash = 0;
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
