package mujica.json.provided.netty;

import io.netty.handler.ssl.SslProvider;
import mujica.json.handler.JsonHandler;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

/**
 * Created on 2026/11/16.
 */
public class SslProviderTransformer implements JsonContextTransformer<SslProvider> {

    public static final SslProviderTransformer INSTANCE = new SslProviderTransformer();

    @Override
    public void transform(SslProvider in, @NotNull JsonHandler out, JsonContext context) {
        out.openObject();
        {
            out.key("name");
            out.stringValue(in.name());
            out.key("ALPN");
            out.booleanValue(SslProvider.isAlpnSupported(in));
            out.key("TLSv1.3");
            out.booleanValue(SslProvider.isTlsv13Supported(in));
        }
        out.closeObject();
    }
}
