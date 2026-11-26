package mujica.reflect.bytecode;

import mujica.reflect.modifier.CodeHistory;

@CodeHistory(date = "2026/11/9")
public enum CoalescePolicy {

    NONE, // do not coalesce field or method
    AVOID, // rename member to avoid same name field or same signature method
    THROW, // throw exception on same name field or same signature method
    COALESCE; // coalesce same name field or same signature method

    private static final long serialVersionUID = 0x82724219EE35387AL;
}
