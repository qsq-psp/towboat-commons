package mujica.reflect.basic;

import mujica.reflect.modifier.CodeHistory;
import mujica.reflect.modifier.Name;
import mujica.reflect.modifier.ReferencePage;
import org.jetbrains.annotations.NotNull;

import java.time.YearMonth;

@CodeHistory(date = "2026/10/31")
@ReferencePage(title = "Java SE releases & class file major versions", href = "https://docs.oracle.com/en/java/javase/27/docs/specs/jvms/jvms-1.html#jvms-1.2-220")
public class JavaVersion {

    final int index; // in java-version.xml

    @NotNull
    final String versionSE;

    final int versionMajor;

    @NotNull
    final YearMonth release;

    @Name(value = "long time support", language = "en")
    final boolean lts;

    @NotNull
    final String description;

    public JavaVersion(int index, @NotNull String versionSE, int versionMajor, @NotNull YearMonth release, boolean lts, @NotNull String description) {
        super();
        this.index = index;
        this.versionSE = versionSE;
        this.versionMajor = versionMajor;
        this.release = release;
        this.lts = lts;
        this.description = description;
    }

    @Override
    public String toString() {
        return "Java SE " + versionSE + ", major " + versionMajor + ", release " + release + (lts ? ", LTS, " : ", ") + description;
    }
}
