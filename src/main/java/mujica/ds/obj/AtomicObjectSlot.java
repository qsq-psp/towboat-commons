package mujica.ds.obj;

import mujica.ds.slot.SlotArrayAllocator;
import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReferenceArray;

@CodeHistory(date = "2026/11/2")
public class AtomicObjectSlot extends AtomicReference<Object> implements ObjectSlot {

    private static final long serialVersionUID = 0x5F6B81B8C9F1D579L;

    @Override
    public Object getObject() {
        return get();
    }

    @Override
    public void setObject(Object object) {
        set(object);
    }

    @NotNull
    @Override
    public Object updateObject(@NotNull Object newValue) {
        return getAndSet(newValue);
    }

    @CodeHistory(date = "2026/11/3")
    public static class SAA implements SlotArrayAllocator<AtomicObjectSlot, AtomicReferenceArray<Object>> {

        public SAA() {
            super();
        }

        @NotNull
        @Override
        public AtomicObjectSlot newSlot() {
            return new AtomicObjectSlot();
        }

        @Override
        public void move(@NotNull AtomicObjectSlot src, @NotNull AtomicObjectSlot dst) {
            dst.setObject(src.getObject());
        }

        @NotNull
        @Override
        public AtomicReferenceArray<Object> newArray(int length) {
            return new AtomicReferenceArray<>(length);
        }

        @Override
        public void load(@NotNull AtomicReferenceArray<Object> array, int index, @NotNull AtomicObjectSlot slot) {
            slot.setObject(array.get(index));
        }

        @Override
        public void store(@NotNull AtomicReferenceArray<Object> array, int index, @NotNull AtomicObjectSlot slot) {
            array.set(index, slot.getObject());
        }
    }
}
