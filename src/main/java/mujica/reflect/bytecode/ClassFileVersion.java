package mujica.reflect.bytecode;

import mujica.reflect.modifier.CodeHistory;
import mujica.reflect.modifier.DataType;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;

@CodeHistory(date = "2026/10/31")
class ClassFileVersion implements Comparable<ClassFileVersion>, Serializable {

    private static final long serialVersionUID = 0x85030B22F633E586L;

    @DataType("u16")
    int major;

    @DataType("u16")
    int minor;

    ClassFileVersion() {
        super();
    }

    @Override
    public int compareTo(@NotNull ClassFileVersion that) {
        final int sign = Integer.compare(this.major, that.major);
        if (sign != 0) {
            return sign;
        }
        return Integer.compare(this.minor, that.minor);
    }

    @Override
    public int hashCode() {
        return major * 31 + minor;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof ClassFileVersion) {
            ClassFileVersion that = (ClassFileVersion) obj;
            return this.major == that.major && this.minor == that.minor;
        } else {
            return false;
        }
    }

    @Override
    @NotNull
    public String toString() {
        return major + "." + minor;
    }
}
