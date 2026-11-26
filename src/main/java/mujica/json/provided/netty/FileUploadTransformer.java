package mujica.json.provided.netty;

import io.netty.handler.codec.http.multipart.FileUpload;
import mujica.json.handler.JsonHandler;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

/**
 * Created on 2026/10/25.
 */
public class FileUploadTransformer implements JsonContextTransformer<FileUpload> {

    @Override
    public void transform(FileUpload in, @NotNull JsonHandler out, JsonContext context) {
        out.openObject();
        {
            out.key("filename");
            out.stringValue(in.getFilename());
            out.key("contentType");
            out.stringValue(in.getContentType());
            out.key("contentTransferEncoding");
            out.stringValue(in.getContentTransferEncoding());
        }
        out.closeObject();
    }
}
