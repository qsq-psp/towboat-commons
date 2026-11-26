package mujica.json.provided.netty;

import io.netty.channel.FileRegion;
import mujica.json.handler.JsonHandler;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

/**
 * Created on 2026/10/26.
 */
public class FileRegionTransformer implements JsonContextTransformer<FileRegion> {

    public static final FileRegionTransformer INSTANCE = new FileRegionTransformer();

    @Override
    public void transform(@NotNull FileRegion in, @NotNull JsonHandler out, JsonContext context) {
        out.openObject();
        {
            out.key("position");
            out.numberValue(in.position());
            out.key("transferred");
            out.numberValue(in.transferred());
            out.key("count");
            out.numberValue(in.count());
        }
        out.closeObject();
    }
}
