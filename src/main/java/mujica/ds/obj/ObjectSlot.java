package mujica.ds.obj;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

@CodeHistory(date = "2026/11/1")
public interface ObjectSlot {

    Object getObject();

    void setObject(Object object);

    default void setObjectFrom(@NotNull ObjectSlot newValueSlot) {
        setObject(newValueSlot.getObject());
    }

    default void setObjectFrom(@NotNull Supplier<?> newValueSupplier) {
        setObject(newValueSupplier.get());
    }

    @NotNull
    default Object updateObject(@NotNull Object newValue) {
        final Object oldValue = getObject();
        setObject(newValue);
        return oldValue;
    }

    @NotNull
    default Object updateObjectFrom(@NotNull ObjectSlot newValueSlot) {
        return updateObject(newValueSlot.getObject());
    }

    @NotNull
    default Object updateObjectFrom(@NotNull Supplier<?> newValueSupplier) {
        return updateObject(newValueSupplier.get());
    }

    static void exchangeObject(@NotNull ObjectSlot a, @NotNull ObjectSlot b) {
        a.setObject(b.updateObject(a.getObject()));
    }
}
