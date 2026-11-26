package mujica.ds.big;

import mujica.ds.i32.list.CapacityPolicy;
import mujica.ds.slot.SlotArrayAllocator;
import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;

@CodeHistory(date = "2024/3/1", project = "Ultramarine", name = "BigIntegerArray")
@CodeHistory(date = "2026/11/17")
public class BigSlotArrayAllocator implements SlotArrayAllocator<DefaultBigIntegerSlot, BigInteger[]> {

    private static final long serialVersionUID = 0x066F8E1D22F450E3L;

    public static final BigSlotArrayAllocator INSTANCE = new BigSlotArrayAllocator();

    public static final BigInteger[] EMPTY_ARRAY = new BigInteger[0];

    public BigSlotArrayAllocator() {
        super();
    }

    @NotNull
    @Override
    public DefaultBigIntegerSlot newSlot() {
        return new DefaultBigIntegerSlot();
    }

    @Override
    public void move(@NotNull DefaultBigIntegerSlot src, @NotNull DefaultBigIntegerSlot dst) {
        dst.setBigInteger(src.getBigInteger());
    }

    @NotNull
    @Override
    public BigInteger[] newArray(int length) {
        if (length == 0) {
            return EMPTY_ARRAY;
        }
        return new BigInteger[length];
    }

    @Override
    public void load(@NotNull BigInteger[] array, int index, @NotNull DefaultBigIntegerSlot slot) {
        slot.setBigInteger(array[index]);
    }

    @Override
    public void store(@NotNull BigInteger[] array, int index, @NotNull DefaultBigIntegerSlot slot) {
        array[index] = slot.getBigInteger();
    }

    @Override
    public BigInteger[] cloneArray(@NotNull BigInteger[] original) {
        if (original.length == 0) {
            return EMPTY_ARRAY;
        }
        return original.clone();
    }

    @Override
    @NotNull
    public String toString() {
        return "[dataType = BigInteger, slotType = DefaultBigIntegerSlot, arrayType = BigInteger[]]";
    }

    @CodeHistory(date = "2026/11/24")
    public static class BigHashSAA extends BigSlotArrayAllocator implements SlotArrayAllocator.HashSAA<DefaultBigIntegerSlot, BigInteger[]> {

        private static final long serialVersionUID = 0x03C2D04F9CCE2141L;

        @NotNull
        final CapacityPolicy capacityPolicy;

        public BigHashSAA(@NotNull CapacityPolicy capacityPolicy) {
            super();
            this.capacityPolicy = capacityPolicy;
        }

        @NotNull
        @Override
        public CapacityPolicy getCapacityPolicy() {
            return capacityPolicy;
        }

        @Override
        public boolean slotEquals(@NotNull DefaultBigIntegerSlot left, @NotNull DefaultBigIntegerSlot right) {
            return left.value.equals(right.value);
        }

        @Override
        public int slotHash(@NotNull DefaultBigIntegerSlot slot) {
            return slot.value.hashCode();
        }

        @Override
        @NotNull
        public String toString() {
            return "[dataType = BigInteger, slotType = DefaultBigIntegerSlot, arrayType = BigInteger[], capacityPolicy = " + capacityPolicy + "]";
        }
    }
}
