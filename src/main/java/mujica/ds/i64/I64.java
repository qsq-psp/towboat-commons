package mujica.ds.i64;

import mujica.ds.slot.NodeAllocator1;
import mujica.ds.slot.NodeAllocator2;
import mujica.ds.slot.NodeAllocator3;
import mujica.reflect.modifier.CodeHistory;
import mujica.reflect.modifier.FieldOrder;
import mujica.text.number.Base16Appender;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;

@CodeHistory(date = "2023/11/29", project = "OSHI")
@CodeHistory(date = "2023/12/1", project = "Ultramarine", name = "LongQuantity")
@CodeHistory(date = "2023/12/6", project = "Ultramarine", name = "LongBox")
@CodeHistory(date = "2025/3/9", name = "PublicI64Slot")
@CodeHistory(date = "2026/7/1")
@FieldOrder("value") // only "value", not "long"
public class I64 implements I64Slot, Cloneable, Serializable {

    private static final long serialVersionUID = 0xb0ca00edf2e5e344L;

    /**
     * The reflected binary code (RBC), also known just as reflected binary
     * (RB) or Gray code after Frank Gray, is an ordering of the binary
     * numeral system such that two successive values differ in only one bit
     * (binary digit). The reflected binary code was originally designed to
     * prevent spurious output from electromechanical switches.
     */
    public static long binaryToGray(long x) {
        return (x >> 1) ^ x;
    }

    /**
     * A more efficient version for Gray codes 32 bits or fewer
     * through the use of SWAR (SIMD within a register) techniques.
     * It implements a parallel prefix XOR function.  The assignment
     * statements can be in any order.
     */
    public static long grayToBinary(long x) {
        x ^= x >> 32;
        x ^= x >> 16;
        x ^= x >> 8;
        x ^= x >> 4;
        x ^= x >> 2;
        x ^= x >> 1;
        return x;
    }

    public static long bitInterleave(long low, long high) {
        long value = 0L;
        int offset = 0;
        for (int shift = 0; shift < Long.SIZE / 2; shift++) {
            long mask = 1L << shift;
            if ((low & mask) != 0L) {
                value |= 1L << offset;
            }
            offset++;
            if ((high & mask) != 0L) {
                value |= 1L << offset;
            }
            offset++;
        }
        return value;
    }

    public static long maskPack(long mask, long unpacked) {
        long packed = 0L;
        int packedShift = 0;
        for (int unpackedShift = 0; unpackedShift < Integer.SIZE; unpackedShift++) {
            long bit = 1L << unpackedShift;
            if ((mask & bit) != 0L) {
                if ((unpacked & bit) != 0L) {
                    packed |= 1L << packedShift;
                }
                packedShift++;
            }
        }
        return packed;
    }

    public static long maskUnpack(long mask, long packed) {
        long unpacked = 0L;
        int packedShift = 0;
        for (int unpackedShift = 0; unpackedShift < Integer.SIZE; unpackedShift++) {
            long bit = 1L << unpackedShift;
            if ((mask & bit) != 0L) {
                if ((packed & (1L << packedShift)) != 0L) {
                    unpacked |= bit;
                }
                packedShift++;
            }
        }
        return unpacked;
    }

    long value;

    public I64() {
        super();
    }

    public I64(long value) {
        super();
        this.value = value;
    }

    @Override
    @NotNull
    public I64 clone() {
        return new I64();
    }

    @Override
    public long getI64() {
        return value;
    }

    @Override
    public void setI64(long newValue) {
        value = newValue;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(value);
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof I64 && this.value == ((I64) object).value;
    }

    static final Base16Appender APPENDER = new Base16Appender(false, true);

    @NotNull
    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder();
        sb.append('(');
        APPENDER.append(value, sb);
        return sb.append(')').toString();
    }

    @CodeHistory(date = "2026/7/21")
    public static class I64Node1 extends I64 {

        private static final long serialVersionUID = 0x211f9396194df282L;

        I64Node1 first;

        int tag;
    }

    @CodeHistory(date = "2026/8/2")
    public static class I64NodeAllocator1 implements NodeAllocator1<I64Node1> {

        public static final I64NodeAllocator1 INSTANCE = new I64NodeAllocator1();

        @NotNull
        private Object readResolve() {
            return INSTANCE;
        }

        @NotNull
        @Override
        public I64Node1 newNode() {
            return new I64Node1();
        }

        @Override
        public I64Node1[] newNodeArray(int length) {
            return new I64Node1[length];
        }

        @Override
        public int getTag(@NotNull I64Node1 self) {
            return self.tag;
        }

        @Override
        public void setTag(@NotNull I64Node1 self, int newTag) {
            self.tag = newTag;
        }

        @Override
        public I64Node1 getFirstLink(@NotNull I64Node1 self) {
            return self.first;
        }

        @Override
        public void setFirstLink(@NotNull I64Node1 self, I64Node1 node) {
            self.first = node;
        }
    }

    @CodeHistory(date = "2026/7/21")
    public static class I64Node2 extends I64 {

        private static final long serialVersionUID = 0x99fd2c85026ceed6L;

        I64Node2 first, second;

        int tag;
    }

    @CodeHistory(date = "2026/7/23")
    public static class I64NodeAllocator2 implements NodeAllocator2<I64Node2> {

        private static final long serialVersionUID = 0x278778012bcfe8c9L;

        public static final I64NodeAllocator2 INSTANCE = new I64NodeAllocator2();

        @NotNull
        private Object readResolve() {
            return INSTANCE;
        }

        @NotNull
        @Override
        public I64Node2 newNode() {
            return new I64Node2();
        }

        @Override
        public I64Node2[] newNodeArray(int length) {
            return new I64Node2[length];
        }

        @Override
        public int getTag(@NotNull I64Node2 self) {
            return self.tag;
        }

        @Override
        public void setTag(@NotNull I64Node2 self, int newTag) {
            self.tag = newTag;
        }

        @Override
        public I64Node2 getFirstLink(@NotNull I64Node2 self) {
            return self.first;
        }

        @Override
        public void setFirstLink(@NotNull I64Node2 self, I64Node2 node) {
            self.first = node;
        }

        @Override
        public I64Node2 getSecondLink(@NotNull I64Node2 self) {
            return self.second;
        }

        @Override
        public void setSecondLink(@NotNull I64Node2 self, I64Node2 node) {
            self.second = node;
        }
    }

    @CodeHistory(date = "2026/7/21")
    public static class I64Node3 extends I64 {

        private static final long serialVersionUID = 0x409c3ca230790e6eL;

        I64Node3 first, second, third;

        int tag;
    }

    @CodeHistory(date = "2026/8/5")
    public static class I64NodeAllocator3 implements NodeAllocator3<I64Node3> {

        public static final I64NodeAllocator3 INSTANCE = new I64NodeAllocator3();

        @NotNull
        private Object readResolve() {
            return INSTANCE;
        }

        @NotNull
        @Override
        public I64Node3 newNode() {
            return new I64Node3();
        }

        @Override
        public I64Node3[] newNodeArray(int length) {
            return new I64Node3[length];
        }

        @Override
        public int getTag(@NotNull I64Node3 self) {
            return self.tag;
        }

        @Override
        public void setTag(@NotNull I64Node3 self, int newTag) {
            self.tag = newTag;
        }

        @Override
        public I64Node3 getFirstLink(@NotNull I64Node3 self) {
            return self.first;
        }

        @Override
        public void setFirstLink(@NotNull I64Node3 self, I64Node3 node) {
            self.first = node;
        }

        @Override
        public I64Node3 getSecondLink(@NotNull I64Node3 self) {
            return self.second;
        }

        @Override
        public void setSecondLink(@NotNull I64Node3 self, I64Node3 node) {
            self.second = node;
        }

        @Override
        public I64Node3 getThirdLink(@NotNull I64Node3 self) {
            return self.third;
        }

        @Override
        public void setThirdLink(@NotNull I64Node3 self, I64Node3 node) {
            self.third = node;
        }
    }
}
