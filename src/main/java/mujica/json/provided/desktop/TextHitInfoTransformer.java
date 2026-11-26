package mujica.json.provided.desktop;

import mujica.json.handler.JsonHandler;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

import java.awt.font.TextHitInfo;

/**
 * Created on 2026/11/13.
 */
public class TextHitInfoTransformer implements JsonContextTransformer<TextHitInfo> {

    @Override
    public void transform(TextHitInfo in, @NotNull JsonHandler out, JsonContext context) {
        out.openObject();
        {
            out.key("charIndex");
            out.numberValue(in.getCharIndex());
            out.key("leadingEdge");
            out.booleanValue(in.isLeadingEdge());
        }
        out.closeObject();
    }
}
