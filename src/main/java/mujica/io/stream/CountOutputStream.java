package mujica.io.stream;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;

@CodeHistory(date = "2026/10/24")
public class CountOutputStream extends FilterOutputStream {

    long count;

    public CountOutputStream(@NotNull OutputStream out) {
        super(out);
    }

    public long getCount() {
        return count;
    }

    @Override
    public void write(int octet) throws IOException {
        count++;
        super.write(octet);
    }

    @Override
    public void write(@NotNull byte[] data, int offset, int length) throws IOException {
        count += length;
        super.write(data, offset, length);
    }

    @NotNull
    public String toString() {
        return "CountOutputStream[" + count + "]";
    }
}
