package mujica.ds.i32;

import mujica.ds.slot.NodeAllocator1;
import mujica.ds.slot.NodeAllocator2;
import mujica.ds.slot.NodeAllocator3;
import mujica.reflect.modifier.CodeHistory;
import mujica.reflect.modifier.FieldOrder;
import mujica.text.number.Base16Appender;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;

@CodeHistory(date = "2026/6/15")
@FieldOrder("value") // only "value", not "int"
public class I32 implements I32Slot, Cloneable, Serializable {

    private static final long serialVersionUID = 0x7a8d4e595e0c9e2eL;

    /**
     * The reflected binary code (RBC), also known just as reflected binary
     * (RB) or Gray code after Frank Gray, is an ordering of the binary
     * numeral system such that two successive values differ in only one bit
     * (binary digit). The reflected binary code was originally designed to
     * prevent spurious output from electromechanical switches.
     */
    public static int binaryToGray(int x) {
        return (x >> 1) ^ x;
    }

    /**
     * A more efficient version for Gray codes 32 bits or fewer
     * through the use of SWAR (SIMD within a register) techniques.
     * It implements a parallel prefix XOR function.  The assignment
     * statements can be in any order.
     */
    public static int grayToBinary(int x) {
        x ^= x >> 16;
        x ^= x >> 8;
        x ^= x >> 4;
        x ^= x >> 2;
        x ^= x >> 1;
        return x;
    }

    public static int bitInterleave(int low, int high) {
        int value = 0;
        int offset = 0;
        for (int shift = 0; shift < Integer.SIZE / 2; shift++) {
            int mask = 1 << shift;
            if ((low & mask) != 0) {
                value |= 1 << offset;
            }
            offset++;
            if ((high & mask) != 0) {
                value |= 1 << offset;
            }
            offset++;
        }
        return value;
    }

    public static int maskPack(int mask, int unpacked) {
        int packed = 0;
        int packedShift = 0;
        for (int unpackedShift = 0; unpackedShift < Integer.SIZE; unpackedShift++) {
            int bit = 1 << unpackedShift;
            if ((mask & bit) != 0) {
                if ((unpacked & bit) != 0) {
                    packed |= 1 << packedShift;
                }
                packedShift++;
            }
        }
        return packed;
    }

    public static int maskUnpack(int mask, int packed) {
        int unpacked = 0;
        int packedShift = 0;
        for (int unpackedShift = 0; unpackedShift < Integer.SIZE; unpackedShift++) {
            int bit = 1 << unpackedShift;
            if ((mask & bit) != 0) {
                if ((packed & (1 << packedShift)) != 0) {
                    unpacked |= bit;
                }
                packedShift++;
            }
        }
        return unpacked;
    }

    public static int nextSameBitCount(int value) {
        int index0 = 0;
        while (index0 < Integer.SIZE) {
            if ((value & (1 << index0)) != 0) {
                break;
            }
            index0++;
        }
        int index1 = index0 + 1;
        while (index1 < Integer.SIZE) {
            if ((value & (1 << index1)) == 0) {
                break;
            }
            index1++;
        }
        if (index1 < Integer.SIZE) {
            value &= -1 << index1;
            value |= 1 << index1;
            value |= (1 << (index1 - index0 - 1)) - 1;
        }
        return value;
    }

    public static int previousSameBitCount(int value) {
        int index0 = 0;
        while (index0 < Integer.SIZE) {
            if ((value & (1 << index0)) == 0) {
                break;
            }
            index0++;
        }
        int index1 = index0 + 1;
        while (index1 < Integer.SIZE) {
            if ((value & (1 << index1)) != 0) {
                break;
            }
            index1++;
        }
        if (index1 < Integer.SIZE) {
            if (index1 == Integer.SIZE - 1) {
                value = 0;
            } else {
                value &= -1 << (index1 + 1);
            }
            value |= (1 << index1) - (1 << (index1 - index0 - 1));
        }
        return value;
    }

    int value;

    public I32() {
        super();
    }

    public I32(int value) {
        super();
        this.value = value;
    }

    @SuppressWarnings("MethodDoesntCallSuperMethod")
    @Override
    @NotNull
    public I32 clone() {
        return new I32(value);
    }

    @Override
    public int getI32() {
        return value;
    }

    @Override
    public void setI32(int newValue) {
        value = newValue;
    }

    @Override
    public int hashCode() {
        return value;
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof I32 && this.value == ((I32) object).value;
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

    @CodeHistory(date = "2026/7/19")
    public static class I32Node1 extends I32 {

        private static final long serialVersionUID = 0xcae10142a563e541L;

        I32Node1 first;

        int tag;
    }

    @CodeHistory(date = "2026/8/1")
    public static class I32NodeAllocator1 implements NodeAllocator1<I32Node1> {

        public static final I32NodeAllocator1 INSTANCE = new I32NodeAllocator1();

        @NotNull
        private Object readResolve() {
            return INSTANCE;
        }

        @NotNull
        @Override
        public I32Node1 newNode() {
            return new I32Node1();
        }

        @Override
        public I32Node1[] newNodeArray(int length) {
            return new I32Node1[length];
        }

        @Override
        public int getTag(@NotNull I32Node1 self) {
            return self.tag;
        }

        @Override
        public void setTag(@NotNull I32Node1 self, int newTag) {
            self.tag = newTag;
        }

        @Override
        public I32Node1 getFirstLink(@NotNull I32Node1 self) {
            return self.first;
        }

        @Override
        public void setFirstLink(@NotNull I32Node1 self, I32Node1 node) {
            self.first = node;
        }
    }

    @CodeHistory(date = "2026/7/18")
    public static class I32Node2 extends I32 {

        private static final long serialVersionUID = 0x70e331e9b515d4ccL;

        I32Node2 first, second;

        int tag;
    }

    @CodeHistory(date = "2026/7/18")
    public static class I32NodeAllocator2 implements NodeAllocator2<I32Node2> {

        public static final I32NodeAllocator2 INSTANCE = new I32NodeAllocator2();

        @NotNull
        private Object readResolve() {
            return INSTANCE;
        }

        @NotNull
        @Override
        public I32Node2 newNode() {
            return new I32Node2();
        }

        @Override
        public I32Node2[] newNodeArray(int length) {
            return new I32Node2[length];
        }

        @Override
        public int getTag(@NotNull I32Node2 self) {
            return self.tag;
        }

        @Override
        public void setTag(@NotNull I32Node2 self, int newTag) {
            self.tag = newTag;
        }

        @Override
        public I32Node2 getFirstLink(@NotNull I32Node2 self) {
            return self.first;
        }

        @Override
        public void setFirstLink(@NotNull I32Node2 self, I32Node2 node) {
            self.first = node;
        }

        @Override
        public I32Node2 getSecondLink(@NotNull I32Node2 self) {
            return self.second;
        }

        @Override
        public void setSecondLink(@NotNull I32Node2 self, I32Node2 node) {
            self.second = node;
        }
    }

    @CodeHistory(date = "2026/7/19")
    public static class I32Node3 extends I32 {

        private static final long serialVersionUID = 0xd430272c312d9681L;

        I32Node3 first, second, third;

        int tag;
    }

    @CodeHistory(date = "2026/7/19")
    public static class I32NodeAllocator3 implements NodeAllocator3<I32Node3> {

        public static final I32NodeAllocator3 INSTANCE = new I32NodeAllocator3();

        @NotNull
        private Object readResolve() {
            return INSTANCE;
        }

        @NotNull
        @Override
        public I32Node3 newNode() {
            return new I32Node3();
        }

        @Override
        public I32Node3[] newNodeArray(int length) {
            return new I32Node3[length];
        }

        @Override
        public int getTag(@NotNull I32Node3 self) {
            return self.tag;
        }

        @Override
        public void setTag(@NotNull I32Node3 self, int newTag) {
            self.tag = newTag;
        }

        @Override
        public I32Node3 getFirstLink(@NotNull I32Node3 self) {
            return self.first;
        }

        @Override
        public void setFirstLink(@NotNull I32Node3 self, I32Node3 node) {
            self.first = node;
        }

        @Override
        public I32Node3 getSecondLink(@NotNull I32Node3 self) {
            return self.second;
        }

        @Override
        public void setSecondLink(@NotNull I32Node3 self, I32Node3 node) {
            self.second = node;
        }

        @Override
        public I32Node3 getThirdLink(@NotNull I32Node3 self) {
            return self.third;
        }

        @Override
        public void setThirdLink(@NotNull I32Node3 self, I32Node3 node) {
            self.third = node;
        }
    }
}
