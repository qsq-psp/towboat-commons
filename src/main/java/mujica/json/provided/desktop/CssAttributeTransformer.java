package mujica.json.provided.desktop;

import mujica.json.handler.JsonHandler;
import mujica.json.handler.JsonStructure;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

import javax.swing.text.html.CSS;

/**
 * Created on 2026/11/19.
 */
public class CssAttributeTransformer implements JsonContextTransformer<CSS.Attribute>, JsonStructure {

    public static final CssAttributeTransformer INSTANCE = new CssAttributeTransformer();

    @Override
    public void transform(CSS.Attribute in, @NotNull JsonHandler out, JsonContext context) {
        out.openObject();
        {
            out.key(DataFlavorTransformer.NAME);
            out.stringValue(in.toString());
            out.key("default");
            out.stringValue(in.getDefaultValue());
            out.key("inherited");
            out.booleanValue(in.isInherited());
        }
        out.closeObject();
    }

    @Override
    public void json(@NotNull JsonHandler jh) {
        jh.openArray();
        for (CSS.Attribute attribute : CSS.getAllAttributeKeys()) {
            transform(attribute, jh, null);
        }
        jh.closeArray();
    }
}
