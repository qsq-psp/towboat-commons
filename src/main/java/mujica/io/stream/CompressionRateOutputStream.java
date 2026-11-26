package mujica.io.stream;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.util.Optional;
import java.util.zip.DeflaterOutputStream;

@CodeHistory(date = "2026/10/24")
public class CompressionRateOutputStream extends CountOutputStream {

    @NotNull
    final CountOutputStream compressedCountStream;

    CompressionRateOutputStream(@NotNull CountOutputStream compressedCountStream) {
        super(new DeflaterOutputStream(compressedCountStream));
        this.compressedCountStream = compressedCountStream;
    }

    public CompressionRateOutputStream() {
        this(new CountOutputStream(OutputStream.nullOutputStream()));
    }

    public long getCompressedCount() {
        return compressedCountStream.getCount();
    }

    public double getCompressionRate() {
        return ((double) getCompressedCount()) / getCount();
    }

    @NotNull
    public Optional<String> getCompressionRateString() {
        final double compressionRate = getCompressionRate();
        if (compressionRate > 0.0) {
            return Optional.of(String.format("%.2f%%", 100.0 * compressionRate));
        } else {
            return Optional.empty();
        }
    }

    public static double getCompressionRate(@NotNull byte[] data) {
        try (CompressionRateOutputStream os = new CompressionRateOutputStream()) {
            os.write(data);
            os.flush();
            os.close();
            return os.getCompressionRate();
        } catch (IOException e) {
            return Double.NaN;
        }
    }

    @NotNull
    public static Optional<String> getCompressionRateString(@NotNull byte[] data) {
        try (CompressionRateOutputStream os = new CompressionRateOutputStream()) {
            os.write(data);
            os.flush();
            os.close();
            return os.getCompressionRateString();
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    public static double getCompressionRate(@NotNull String string, @NotNull Charset charset) {
        try (CompressionRateOutputStream os = new CompressionRateOutputStream()) {
            Writer writer = new OutputStreamWriter(os, charset);
            writer.write(string);
            writer.flush();
            writer.close();
            return os.getCompressionRate();
        } catch (IOException e) {
            return Double.NaN;
        }
    }

    @NotNull
    public static Optional<String> getCompressionRateString(@NotNull String string, @NotNull Charset charset) {
        try (CompressionRateOutputStream os = new CompressionRateOutputStream()) {
            Writer writer = new OutputStreamWriter(os, charset);
            writer.write(string);
            writer.flush();
            writer.close();
            return os.getCompressionRateString();
        } catch (IOException e) {
            return Optional.empty();
        }
    }
}
