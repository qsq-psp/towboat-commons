package mujica.json.handler;

import io.netty.buffer.ByteBuf;
import mujica.ds.any.set.CollectionConstant;
import mujica.json.container.FastNumber;
import mujica.json.container.FastString;
import mujica.json.io.JsonWriter;
import mujica.reflect.modifier.CodeHistory;
import mujica.text.sanitizer.CharSequenceAppender;
import mujica.reflect.modifier.DirectSubclass;
import org.intellij.lang.annotations.MagicConstant;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigInteger;

@CodeHistory(date = "2022/6/4", project = "Ultramarine", name = "JsonConsumer")
@CodeHistory(date = "2025/10/12", name = "JsonConsumer")
@CodeHistory(date = "2026/1/4")
@DirectSubclass({JsonHandlerAdapter.class, JsonWriter.class}) // and NopFrame
public abstract class JsonHandler implements TypePreference {

    private static final Logger LOGGER = LoggerFactory.getLogger(JsonHandler.class);

    public boolean structureChecked() {
        return false;
    }

    public boolean duplicateKeyChecked() {
        return false;
    }

    public boolean supportsUndoKey() {
        return false;
    }

    @Override
    public int typePreference() {
        return 0;
    }

    public boolean testTypePreference(@MagicConstant(flagsFromClass = TypePreference.class) int flag) {
        return (typePreference() & flag) != 0;
    }

    public void openArray() { // startArray
        LOGGER.warn("openArray()");
    }

    public void closeArray() { // endArray
        LOGGER.warn("closeArray()");
    }

    public void openObject() { // startObject
        LOGGER.warn("openObject()");
    }

    public void closeObject() { // endObject
        LOGGER.warn("closeObject()");
    }

    public void key(@NotNull String key) {
        if (LOGGER.isWarnEnabled()) {
            LOGGER.warn("stringKey({})", CharSequenceAppender.Json.ESSENTIAL.stringify(key, (StringBuilder) null));
        }
    }

    public void key(@NotNull FastString key) {
        if (LOGGER.isWarnEnabled()) {
            LOGGER.warn("stringKey(fast\"{}\")", key.toString());
        }
    }

    public void simpleValue(@Nullable Object value) {
        if (LOGGER.isWarnEnabled()) {
            LOGGER.warn("objectValue({})", value);
        }
    }

    public void skippedValue() {
        simpleValue(CollectionConstant.UNDEFINED);
    }

    public void skippedValue(@NotNull ByteBuf value) {
        try {
            simpleValue(value);
        } finally {
            value.release();
        }
    }

    public void nullValue() {
        simpleValue(null);
    }

    public void booleanValue(boolean value) {
        simpleValue(value);
    }

    public void numberValue(int value) {
        simpleValue(value);
    }

    public void numberValue(long value) {
        simpleValue(value);
    }

    public void numberValue(float value) {
        simpleValue(value);
    }

    public void numberValue(double value) {
        simpleValue(value);
    }

    public void numberValue(@NotNull BigInteger value) {
        simpleValue(value);
    }

    public void numberValue(@NotNull FastNumber value) {
        simpleValue(value);
    }

    public void stringValue(@NotNull CharSequence value) {
        simpleValue(value.toString());
    }

    public void stringValue(@NotNull FastString value) {
        simpleValue(value.toString());
    }

    public void emptyArrayValue() {
        openArray();
        closeArray();
    }

    public void arrayValue(@NotNull boolean[] array) {
        openArray();
        for (boolean value : array) {
            booleanValue(value);
        }
        closeArray();
    }

    public void arrayValue(@NotNull int[] array) {
        openArray();
        for (int value : array) {
            numberValue(value);
        }
        closeArray();
    }

    public void arrayValue(@NotNull long[] array) {
        openArray();
        for (long value : array) {
            numberValue(value);
        }
        closeArray();
    }

    public void arrayValue(@NotNull float[] array) {
        openArray();
        for (float value : array) {
            numberValue(value);
        }
        closeArray();

    }

    public void arrayValue(@NotNull double[] array) {
        openArray();
        for (double value : array) {
            numberValue(value);
        }
        closeArray();
    }

    public void arrayValue(@NotNull String[] array) {
        openArray();
        for (String value : array) {
            stringValue(value);
        }
        closeArray();
    }

    public void arrayValue(@NotNull Object[] array) {
        openArray();
        for (Object value : array) {
            if (value == null) {
                nullValue();
            } else {
                stringValue(value.toString());
            }
        }
        closeArray();
    }

    public void arrayValue(@NotNull Iterable<?> array) {
        openArray();
        for (Object value : array) {
            if (value == null) {
                nullValue();
            } else {
                stringValue(value.toString());
            }
        }
        closeArray();
    }

    public void multipleDimensionArrayValue(@NotNull int[][] array) {
        openArray();
        for (int[] row : array) {
            arrayValue(row);
        }
        closeArray();
    }

    public void multipleDimensionArrayValue(@NotNull long[][] array) {
        openArray();
        for (long[] row : array) {
            arrayValue(row);
        }
        closeArray();
    }

    public void multipleDimensionArrayValue(@NotNull float[][] array) {
        openArray();
        for (float[] row : array) {
            arrayValue(row);
        }
        closeArray();
    }

    public void multipleDimensionArrayValue(@NotNull double[][] array) {
        openArray();
        for (double[] row : array) {
            arrayValue(row);
        }
        closeArray();
    }

    public void multipleDimensionArrayValue(@NotNull Object[] array) {
        openArray();
        for (Object value : array) {
            if (value == null) {
                nullValue();
            } else if (value instanceof Object[]) {
                multipleDimensionArrayValue((Object[]) value);
            } else {
                stringValue(value.toString());
            }
        }
        closeArray();
    }

    public void multipleDimensionArrayValue(@NotNull Iterable<?> array) {
        openArray();
        for (Object value : array) {
            if (value == null) {
                nullValue();
            } else if (value instanceof Iterable) {
                multipleDimensionArrayValue((Iterable<?>) value);
            } else {
                stringValue(value.toString());
            }
        }
        closeArray();
    }

    public void emptyObjectValue() {
        openObject();
        closeObject();
    }
}
