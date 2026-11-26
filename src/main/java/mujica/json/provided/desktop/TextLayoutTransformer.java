package mujica.json.provided.desktop;

import mujica.json.handler.JsonHandler;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

import java.awt.font.TextLayout;

/**
 * Created on 2026/11/14.
 */
public class TextLayoutTransformer implements JsonContextTransformer<TextLayout> {

    public static final TextLayoutTransformer INSTANCE = new TextLayoutTransformer();

    @Override
    public void transform(TextLayout in, @NotNull JsonHandler out, JsonContext context) {
        out.openObject();
        {
            out.key("baseline");
            out.numberValue(in.getBaseline());
            out.key("getBaselineOffsets");
            out.arrayValue(in.getBaselineOffsets());
            out.key("advance");
            out.numberValue(in.getAdvance());
            out.key("visibleAdvance");
            out.numberValue(in.getVisibleAdvance());
            out.key("ascent");
            out.numberValue(in.getAscent());
            out.key("descent");
            out.numberValue(in.getDescent());
            out.key("leading");
            out.numberValue(in.getLeading());
            out.key("bounds");
            RectangleTransformer.INSTANCE.transform(in.getBounds(), out, context);
            out.key("leftToRight");
            out.booleanValue(in.isLeftToRight());
            out.key("vertical");
            out.booleanValue(in.isVertical());
            out.key("characterCount");
            out.numberValue(in.getCharacterCount());
        }
        out.closeObject();
    }
}
