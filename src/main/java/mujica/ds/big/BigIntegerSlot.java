package mujica.ds.big;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.function.Supplier;

@CodeHistory(date = "2026/2/27", name = "BigConstants")
@CodeHistory(date = "2026/11/14")
public interface BigIntegerSlot {

    BigInteger HUNDRED = BigInteger.valueOf(100L);

    BigInteger MIN_INT = BigInteger.valueOf(Integer.MIN_VALUE);

    BigInteger MAX_INT = BigInteger.valueOf(Integer.MAX_VALUE);

    BigInteger MIN_LONG = BigInteger.valueOf(Long.MIN_VALUE);

    BigInteger MAX_LONG = BigInteger.valueOf(Long.MAX_VALUE);

    BigInteger COUNT_LONG = BigInteger.ONE.shiftLeft(Long.SIZE);

    BigInteger MAX_UNSIGNED_LONG = COUNT_LONG.subtract(BigInteger.ONE);

    @NotNull
    BigInteger getBigInteger();

    void setBigInteger(@NotNull BigInteger newValue);

    default void setBigInteger(@NotNull BigIntegerSlot newValueSlot) {
        setBigInteger(newValueSlot.getBigInteger());
    }

    default void setBigInteger(@NotNull Number newNumberValue) {
        if (newNumberValue instanceof BigInteger) {
            setBigInteger((BigInteger) newNumberValue);
        } else if (newNumberValue instanceof BigDecimal) {
            setBigInteger(((BigDecimal) newNumberValue).toBigIntegerExact());
        } else {
            setBigInteger(BigInteger.valueOf(newNumberValue.longValue()));
        }
    }

    default void setBigInteger(@NotNull Supplier<BigInteger> newValueSupplier) {
        setBigInteger(newValueSupplier.get());
    }

    @NotNull
    default BigInteger updateBigInteger(@NotNull BigInteger newValue) {
        final BigInteger oldValue = getBigInteger();
        setBigInteger(newValue);
        return oldValue;
    }
}
