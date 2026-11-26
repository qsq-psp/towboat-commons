package mujica.ds.i64;

import mujica.reflect.modifier.CodeHistory;

/**
 * Created on 2026/10/21.
 */
@CodeHistory(date = "2026/10/21")
public class S64ModuloS64Arithmetic {

    public final long modulo;

    public S64ModuloS64Arithmetic(long modulo) {
        super();
        if (modulo <= 1L) {
            throw new IllegalArgumentException();
        }
        this.modulo = modulo;
    }
}
