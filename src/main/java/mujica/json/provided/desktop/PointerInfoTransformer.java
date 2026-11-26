package mujica.json.provided.desktop;

import mujica.json.handler.JsonHandler;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

/**
 * Created on 2026/11/12.
 */
public class PointerInfoTransformer implements JsonContextTransformer<PointerInfo> {

    @Override
    public void transform(PointerInfo in, @NotNull JsonHandler out, JsonContext context) {
        out.openObject();
        {
            GraphicsDevice device = in.getDevice();
            if (device != null) {
                out.key("device");
                GraphicsDeviceTransformer.INSTANCE.transform(device, out, context);
            }
        }
        {
            Point location = in.getLocation();
            if (location != null) {
                out.key("location");
                out.openObject();
                {
                    out.key("x");
                    out.numberValue(location.x);
                    out.key("y");
                    out.numberValue(location.y);
                }
                out.closeObject();
            }
        }
        out.closeObject();
    }
}
