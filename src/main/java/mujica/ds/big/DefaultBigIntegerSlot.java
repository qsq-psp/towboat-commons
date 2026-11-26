package mujica.ds.big;

import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;

/**
 * Created on 2026/11/15.
 */
public class DefaultBigIntegerSlot implements BigIntegerSlot {

    @NotNull
    public BigInteger value;

    public DefaultBigIntegerSlot(@NotNull BigInteger value) {
        super();
        this.value = value;
    }

    public DefaultBigIntegerSlot() {
        this(BigInteger.ZERO);
    }

    @NotNull
    @Override
    public BigInteger getBigInteger() {
        return value;
    }

    @Override
    public void setBigInteger(@NotNull BigInteger newValue) {
        value = newValue;
    }
}
