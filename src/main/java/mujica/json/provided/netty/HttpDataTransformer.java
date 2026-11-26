package mujica.json.provided.netty;

import io.netty.handler.codec.http.multipart.HttpData;
import mujica.json.handler.JsonHandler;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;

/**
 * Created on 2026/10/25.
 */
public class HttpDataTransformer implements JsonContextTransformer<HttpData> {

    @Override
    public void transform(HttpData in, @NotNull JsonHandler out, JsonContext context) {
        out.openObject();
        {
            out.key("maxSize");
            out.numberValue(in.getMaxSize());
            out.key("completed");
            out.booleanValue(in.isCompleted());
            out.key("length");
            out.numberValue(in.length());
            out.key("definedLength");
            out.numberValue(in.definedLength());
        }
        {
            Charset charset = in.getCharset();
            if (charset != null) {
                out.key("charset");
                out.stringValue(charset.name());
            }
        }
        {
            out.key("inMemory");
            out.booleanValue(in.isInMemory());
        }
        try {
            File file = in.getFile();
            out.key("file");
            out.stringValue(file.getPath());
        } catch (IOException ignore) {}
        out.closeObject();
    }
}
