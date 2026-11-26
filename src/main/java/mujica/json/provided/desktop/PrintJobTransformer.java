package mujica.json.provided.desktop;

import mujica.json.handler.JsonHandler;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

/**
 * Created on 2026/11/15.
 */
public class PrintJobTransformer implements JsonContextTransformer<PrintJob> {

    @Override
    public void transform(PrintJob in, @NotNull JsonHandler out, JsonContext context) {
        out.openObject();
        {
            Dimension dimension = in.getPageDimension();
            if (dimension != null) {
                out.key("pageDimension");
                out.openObject();
                {
                    out.key("x");
                    out.numberValue(dimension.width);
                    out.key("y");
                    out.numberValue(dimension.height);
                }
                out.closeObject();
            }
        }
        {
            out.key("pageResolution");
            out.numberValue(in.getPageResolution());
            out.key("lastPageFirst");
            out.booleanValue(in.lastPageFirst());
        }
        out.closeObject();
    }
}
