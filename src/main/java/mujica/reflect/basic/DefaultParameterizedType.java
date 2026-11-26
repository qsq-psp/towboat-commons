package mujica.reflect.basic;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Objects;

@CodeHistory(date = "2026/11/26")
public class DefaultParameterizedType implements ParameterizedType, Serializable {

    private static final long serialVersionUID = 0xB00A1A772725A168L;

    @NotNull
    final Type[] actualTypeArguments;

    @NotNull
    final Class<?> rawType;

    @Nullable
    final Type ownerType;

    public DefaultParameterizedType(@NotNull Type[] actualTypeArguments, @NotNull Class<?> rawType, @Nullable Type ownerType) {
        super();
        this.actualTypeArguments = actualTypeArguments;
        this.rawType = rawType;
        this.ownerType = Objects.requireNonNullElse(ownerType, rawType.getDeclaringClass());
    }

    @Override
    public Type[] getActualTypeArguments() {
        return actualTypeArguments.clone();
    }

    @Override
    public Class<?> getRawType() {
        return rawType;
    }

    @Override
    @Nullable
    public Type getOwnerType() {
        return ownerType;
    }
}
