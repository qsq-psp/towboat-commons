package mujica.json.provided.xml;

import mujica.json.handler.JsonHandler;
import mujica.json.modifier.JsonEmpty;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import mujica.json.reflect.ReflectConfig;
import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.xml.sax.SAXParseException;

/**
 * Created on 2026/11/8.
 */
@CodeHistory(date = "2026/11/8")
public class SAXParseExceptionTransformer implements JsonContextTransformer<SAXParseException> {

    static<T extends Throwable> void transformThrowable(
            @NotNull T t, @NotNull JsonHandler out, @NotNull JsonContext context,
            @NotNull JsonContextTransformer<T> after) {
        if (context.addContainerObject(t)) {
            try {
                out.openObject();
                {
                    out.key("class");
                    out.stringValue(t.getClass().getName());
                    String message = t.getMessage();
                    if (message != null) {
                        out.key("message");
                        out.stringValue(message);
                    }
                    Throwable cause = t.getCause();
                    if (cause != null) {
                        out.key("cause");
                        transformThrowable(cause, out, context, (a, b, c) -> {});
                    }
                    Throwable[] suppressedArray = t.getSuppressed();
                    if (suppressedArray != null && suppressedArray.length != 0) {
                        out.key("suppressed");
                        out.openArray();
                        for (Throwable suppressed : suppressedArray) {
                            transformThrowable(suppressed, out, context, (a, b, c) -> {});
                        }
                        out.closeArray();
                    }
                }
                after.transform(t, out, context);
                out.closeObject();
            } finally {
                context.removeContainerObject(t);
            }
        } else if (context.any(((long) JsonEmpty.FROM_LOOP_OBJECT) << ReflectConfig.UNDEFINED_SHIFT)) {
            context.getLogger().debug("throwable loop to undefined");
            out.skippedValue();
        } else if (context.any(((long) JsonEmpty.FROM_LOOP_OBJECT) << ReflectConfig.NULL_SHIFT)) {
            context.getLogger().debug("throwable loop to null");
            out.nullValue();
        } else {
            throw new RuntimeException("throwable loop");
        }
    }

    static void transformExposed(@NotNull SAXParseException parseException,
                                 @NotNull JsonHandler out, @NotNull JsonContext context) {
        {
            String string = parseException.getPublicId();
            if (string != null) {
                out.key("publicId");
                out.stringValue(string);
            }
            string = parseException.getSystemId();
            if (string != null) {
                out.key("systemId");
                out.stringValue(string);
            }
        }
        {
            int number = parseException.getLineNumber();
            if (number != -1) {
                out.key("lineNumber");
                out.numberValue(number);
            }
            number = parseException.getColumnNumber();
            if (number != -1) {
                out.key("columnNumber");
                out.numberValue(number);
            }
        }
    }

    @Override
    public void transform(@NotNull SAXParseException parseException,
                          @NotNull JsonHandler out, @Nullable JsonContext context) {
        if (context == null) {
            context = new JsonContext();
        }
        transformThrowable(parseException, out, context, SAXParseExceptionTransformer::transformExposed);
    }
}
