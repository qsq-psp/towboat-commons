package mujica.json.provided.xml;

import mujica.json.handler.JsonHandler;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

import javax.xml.transform.SourceLocator;

/**
 * Created on 2026/11/23.
 */
public class SourceLocatorTransformer implements JsonContextTransformer<SourceLocator> {

    public static final SourceLocatorTransformer INSTANCE = new SourceLocatorTransformer();

    @Override
    public void transform(SourceLocator locator, @NotNull JsonHandler out, JsonContext context) {
        out.openObject();
        {
            String id = locator.getPublicId();
            if (id != null) {
                out.key(InputSourceTransformer.PUBLIC_ID);
                out.stringValue(locator.getPublicId());
            }
            id = locator.getSystemId();
            if (id != null) {
                out.key(InputSourceTransformer.SYSTEM_ID);
                out.stringValue(locator.getSystemId());
            }
        }
        {
            out.key(LocatorTransformer.LINE_NUMBER);
            out.numberValue(locator.getLineNumber());
            out.key(LocatorTransformer.COLUMN_NUMBER);
            out.numberValue(locator.getColumnNumber());
        }
        out.closeObject();
    }
}
