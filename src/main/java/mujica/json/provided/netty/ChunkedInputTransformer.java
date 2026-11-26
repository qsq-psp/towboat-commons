package mujica.json.provided.netty;

import io.netty.handler.stream.ChunkedFile;
import io.netty.handler.stream.ChunkedInput;
import io.netty.handler.stream.ChunkedNioFile;
import mujica.json.handler.JsonHandler;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

/**
 * Created on 2026/10/28.
 */
public class ChunkedInputTransformer implements JsonContextTransformer<ChunkedInput<?>> {

    public static final ChunkedInputTransformer INSTANCE = new ChunkedInputTransformer();

    @Override
    public void transform(ChunkedInput<?> in, @NotNull JsonHandler out, JsonContext context) {
        out.openObject();
        try {
            boolean end = in.isEndOfInput();
            out.key("isEndOfInput");
            out.booleanValue(end);
        } catch (Exception ignore) {}
        {
            out.key("length");
            out.numberValue(in.length());
            out.key("progress");
            out.numberValue(in.progress());
        }
        if (in instanceof ChunkedNioFile) {
            ChunkedNioFile chunkedNioFile = (ChunkedNioFile) in;
            out.key("startOffset");
            out.numberValue(chunkedNioFile.startOffset());
            out.key("endOffset");
            out.numberValue(chunkedNioFile.endOffset());
            out.key("currentOffset");
            out.numberValue(chunkedNioFile.currentOffset());
        } else if (in instanceof ChunkedFile) {
            ChunkedFile chunkedFile = (ChunkedFile) in;
            out.key("startOffset");
            out.numberValue(chunkedFile.startOffset());
            out.key("endOffset");
            out.numberValue(chunkedFile.endOffset());
            out.key("currentOffset");
            out.numberValue(chunkedFile.currentOffset());
        }
        out.closeObject();
    }
}
