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
public class HtmlAttributeTransformer implements JsonContextTransformer<HTML.Attribute>, JsonStructure {

    public static final HtmlAttributeTransformer INSTANCE = new HtmlAttributeTransformer();

    @Override
    public void transform(HTML.Attribute in, @NotNull JsonHandler out, JsonContext context) {
        out.stringValue(in.toString());
    }

    @Override
    public void json(@NotNull JsonHandler jh) {
        jh.openArray();
        try {
            Class<HTML.Attribute> clazz = HTML.Attribute.class;
            for (Field field : clazz.getDeclaredFields()) {
                if ((field.getModifiers() & (Modifier.PUBLIC | Modifier.STATIC | Modifier.FINAL)) == (Modifier.PUBLIC | Modifier.STATIC | Modifier.FINAL) && clazz.equals(field.getType())) {
                    transform((HTML.Attribute) field.get(null), jh, null);
                }
            }
        } catch (ReflectiveOperationException ignore) {} finally {
            jh.closeArray();
        }
    }
}
