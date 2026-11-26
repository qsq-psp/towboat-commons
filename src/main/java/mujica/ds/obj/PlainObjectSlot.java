package mujica.ds.obj;

import mujica.ds.slot.SlotArrayAllocator;
import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@CodeHistory(date = "2026/7/29")
public class PlainObjectSlot implements ObjectSlot { // OrdinaryObjectSlot, OOS

    Object object;

    public PlainObjectSlot() {
        super();
    }

    public PlainObjectSlot(Object object) {
        super();
        this.object = object;
    }

    @Override
    public Object getObject() {
        return object;
    }

    @Override
    public void setObject(Object object) {
        this.object = object;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(object);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof IdentityObjectSlot && Objects.equals(this.object, ((IdentityObjectSlot) obj).object);
    }

    @Override
    @NotNull
    public String toString() {
        return Objects.toString(object);
    }

    @CodeHistory(date = "2026/7/29")
    public static class SAA implements SlotArrayAllocator<PlainObjectSlot, Object[]> { // OrdinaryObjectSlotArrayAllocator, move out

        public static final Object[] EMPTY_ARRAY = new Object[0];

        public SAA() {
            super();
        }

        @NotNull
        @Override
        public PlainObjectSlot newSlot() {
            return new PlainObjectSlot();
        }

        @Override
        public void move(@NotNull PlainObjectSlot src, @NotNull PlainObjectSlot dst) {
            dst.setObject(src.getObject());
        }

        @NotNull
        @Override
        public Object[] newArray(int length) {
            if (length == 0) {
                return EMPTY_ARRAY;
            }
            return new Object[length];
        }

        @Override
        public void load(@NotNull Object[] array, int index, @NotNull PlainObjectSlot slot) {
            slot.setObject(array[index]);
        }

        @Override
        public void store(@NotNull Object[] array, int index, @NotNull PlainObjectSlot slot) {
            array[index] = slot.getObject();
        }

        @Override
        public Object[] cloneArray(@NotNull Object[] original) {
            if (original.length == 0) {
                return EMPTY_ARRAY;
            }
            return original.clone();
        }

        @Override
        @NotNull
        public String toString() {
            return "[dataType = Object, slotType = OrdinaryObjectSlot, arrayType = Object[]]";
        }
    }
}
