package mujica.ds.obj;

import mujica.reflect.modifier.CodeHistory;
import mujica.reflect.modifier.ReferenceCode;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.Objects;

@CodeHistory(date = "2026/11/1")
@ReferenceCode(groupId = "cn.hutool", artifactId = "hutool-core", version = "5.8.47", fullyQualifiedName = "cn.hutool.core.builder.IDKey")
public class IdentityObjectSlot implements ObjectSlot, Cloneable, Serializable {

    Object object;

    public IdentityObjectSlot() {
        super();
    }

    public IdentityObjectSlot(Object object) {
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
        return System.identityHashCode(object); // null -> 0 is okay
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof IdentityObjectSlot && this.object == ((IdentityObjectSlot) obj).object;
    }

    @SuppressWarnings("MethodDoesntCallSuperMethod")
    @Override
    public Object clone() {
        return new IdentityObjectSlot(object);
    }

    @Override
    @NotNull
    public String toString() {
        return Objects.toString(object);
    }

    // SAA expected
}
