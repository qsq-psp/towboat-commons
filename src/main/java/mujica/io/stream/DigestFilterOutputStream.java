package mujica.io.stream;

import mujica.reflect.modifier.CodeHistory;
import mujica.reflect.modifier.ReferenceCode;

import org.jetbrains.annotations.NotNull;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.security.MessageDigest;

@CodeHistory(date = "2023/10/10", project = "Ultramarine")
@CodeHistory(date = "2025/3/11")
@ReferenceCode(groupId = "JDK", artifactId = "java.base", version = "12", fullyQualifiedName = "java.security.DigestOutputStream")
public class DigestFilterOutputStream extends FilterOutputStream implements DigestStream {

    @NotNull
    final MessageDigest digest;

    public DigestFilterOutputStream(@NotNull OutputStream out, @NotNull MessageDigest digest) {
        super(out);
        this.digest = digest;
    }

    @Override
    @NotNull
    public MessageDigest getDigest() {
        return digest;
    }

    @Override
    public void write(int octet) throws IOException {
        digest.update((byte) octet);
        out.write(octet); // in java.security.DigestOutputStream, write to inner stream first
    }

    /**
     * this.read(byte[]) is delegated to this.read(byte[], int, int), not in.read(byte[]) or in.read(byte[], int, int)
     */
    @Override
    public void write(@NotNull byte[] data, int offset, int length) throws IOException {
        digest.update(data, offset, length);
        out.write(data, offset, length);
    }

    @NotNull
    public String toString() {
        return "DigestFilterOutputStream[" + digest + "]";
    }
}
