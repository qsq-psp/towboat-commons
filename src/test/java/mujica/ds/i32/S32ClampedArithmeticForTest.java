package mujica.ds.i32;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

@CodeHistory(date = "2025/3/7", name = "BaselineClampedMath")
@CodeHistory(date = "2026/11/14")
public class S32ClampedArithmeticForTest extends S32ClampedArithmetic {

    public static int cast(long value) {
        if (value > Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        if (value < Integer.MIN_VALUE) {
            return Integer.MIN_VALUE;
        }
        return (int) value;
    }

    @Override
    public void negate(@NotNull S32 in, @NotNull S32 out) {
        out.value = cast(- (long) in.value);
    }

    @Override
    public void absolute(@NotNull S32 in, @NotNull S32 out) {
        out.value = cast(Math.abs((long) in.value));
    }

    @Override
    public void increase(@NotNull S32 in, @NotNull S32 out) {
        out.value = cast(((long) in.value) + 1L);
    }

    @Override
    public void decrease(@NotNull S32 in, @NotNull S32 out) {
        out.value = cast(((long) in.value) - 1L);
    }

    @Override
    public void add(@NotNull S32 left, @NotNull S32 right, @NotNull S32 out) {
        out.value = cast(((long) left.value) + ((long) right.value));
    }

    @Override
    public void subtract(@NotNull S32 left, @NotNull S32 right, @NotNull S32 out) {
        out.value = cast(((long) left.value) - ((long) right.value));
    }

    @Override
    public void multiply(@NotNull S32 left, @NotNull S32 right, @NotNull S32 out) {
        out.value = cast(((long) left.value) * ((long) right.value));
    }

    @Override
    public void square(@NotNull S32 in, @NotNull S32 out) {
        final long value = in.value;
        out.value = cast(value * value);
    }

    @Override
    public void triangle(@NotNull S32 in, @NotNull S32 out) {
        final long value = in.value;
        out.value = cast(value * (value + 1L) / 2L);
    }
}
