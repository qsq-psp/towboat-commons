package mujica.json.provided.logging;

import mujica.json.handler.JsonHandler;
import mujica.json.handler.JsonStructure;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

import java.util.Enumeration;
import java.util.logging.LogManager;

/**
 * Created on 2026/11/26.
 */
public class LogManagerTransformer implements JsonContextTransformer<LogManager>, JsonStructure {

    public static final LogManagerTransformer INSTANCE = new LogManagerTransformer();

    @Override
    public void transform(LogManager in, @NotNull JsonHandler out, JsonContext context) {
        final Enumeration<String> enumeration = in.getLoggerNames();
        out.openArray();
        while (enumeration.hasMoreElements()) {
            out.stringValue(enumeration.nextElement());
        }
        out.closeArray();
    }

    @Override
    public void json(@NotNull JsonHandler jh) {
        transform(LogManager.getLogManager(), jh, null);
    }
}
