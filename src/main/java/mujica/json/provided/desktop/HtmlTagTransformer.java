package mujica.json.provided.desktop;

import mujica.json.handler.JsonHandler;
import mujica.json.handler.JsonStructure;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

import javax.swing.text.html.HTML;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Created on 2026/11/19.
 */
public class HtmlTagTransformer implements JsonContextTransformer<HTML.Tag>, JsonStructure {

    public static final HtmlTagTransformer INSTANCE = new HtmlTagTransformer();

    @Override
    public void transform(HTML.Tag in, @NotNull JsonHandler out, JsonContext context) {
        out.openObject();
        {
            out.key(DataFlavorTransformer.NAME);
            out.stringValue(in.toString());
            out.key("block");
            out.booleanValue(in.isBlock());
            out.key("break");
            out.booleanValue(in.breaksFlow());
            out.key("pre");
            out.booleanValue(in.isPreformatted());
        }
        out.closeObject();
    }

    @Override
    public void json(@NotNull JsonHandler jh) {
        jh.openArray();
        try {
            Class<HTML.Tag> clazz = HTML.Tag.class;
            for (Field field : clazz.getDeclaredFields()) {
                if ((field.getModifiers() & (Modifier.PUBLIC | Modifier.STATIC | Modifier.FINAL)) == (Modifier.PUBLIC | Modifier.STATIC | Modifier.FINAL) && clazz.equals(field.getType())) {
                    transform((HTML.Tag) field.get(null), jh, null);
                }
            }
        } catch (ReflectiveOperationException ignore) {} finally {
            jh.closeArray();
        }
    }
}
