package mujica.json.provided.netty;

import io.netty.handler.ssl.ApplicationProtocolConfig;
import mujica.json.handler.JsonHandler;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Created on 2026/11/16.
 */
public class ApplicationProtocolConfigTransformer implements JsonContextTransformer<ApplicationProtocolConfig> {

    @Override
    public void transform(ApplicationProtocolConfig in, @NotNull JsonHandler out, JsonContext context) {
        out.openObject();
        {
            List<String> supportedProtocols = in.supportedProtocols();
            if (supportedProtocols != null) {
                out.key("supportedProtocols");
                out.arrayValue(supportedProtocols);
            }
        }
        {
            ApplicationProtocolConfig.Protocol protocol = in.protocol();
            if (protocol != null) {
                out.key("protocol");
                out.stringValue(protocol.name());
            }
        }
        {
            ApplicationProtocolConfig.SelectorFailureBehavior behavior = in.selectorFailureBehavior();
            if (behavior != null) {
                out.key("selectorFailureBehavior");
                out.stringValue(behavior.name());
            }
        }
        {
            ApplicationProtocolConfig.SelectedListenerFailureBehavior behavior = in.selectedListenerFailureBehavior();
            if (behavior != null) {
                out.key("selectedListenerFailureBehavior");
                out.stringValue(behavior.name());
            }
        }
        out.closeObject();
    }
}
