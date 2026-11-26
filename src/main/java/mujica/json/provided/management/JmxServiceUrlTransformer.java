package mujica.json.provided.management;

import mujica.json.handler.JsonHandler;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

import javax.management.remote.JMXServiceURL;

/**
 * Created on 2026/11/22.
 */
public class JmxServiceUrlTransformer implements JsonContextTransformer<JMXServiceURL> {

    public static final JmxServiceUrlTransformer INSTANCE = new JmxServiceUrlTransformer();

    @Override
    public void transform(JMXServiceURL in, @NotNull JsonHandler out, JsonContext context) {
        out.openObject();
        {
            out.key("protocol");
            out.stringValue(in.getProtocol()); // this is never null
            out.key("host");
            out.stringValue(in.getHost()); // this is never null
            out.key("port");
            out.numberValue(in.getPort()); // 0 if none
            out.key("path");
            out.stringValue(in.getURLPath()); // this is never null
        }
        out.closeObject();
    }
}
