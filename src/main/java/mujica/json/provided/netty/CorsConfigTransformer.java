package mujica.json.provided.netty;

import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.cors.CorsConfig;
import mujica.json.handler.JsonHandler;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Created on 2026/10/26.
 */
public class CorsConfigTransformer implements JsonContextTransformer<CorsConfig> {

    public static final CorsConfigTransformer INSTANCE = new CorsConfigTransformer();

    @Override
    public void transform(CorsConfig in, @NotNull JsonHandler out, @Nullable JsonContext context) {
        out.openObject();
        {
            out.key("enabled");
            out.booleanValue(in.isCorsSupportEnabled());
            out.key("anyOrigin");
            out.booleanValue(in.isAnyOriginSupported());
            out.key("origins");
            out.arrayValue(in.origins());
            out.key("allowNullOrigin");
            out.booleanValue(in.isNullOriginAllowed());
            out.key("exposedHeaders");
            out.arrayValue(in.exposedHeaders());
            out.key("allowCredentials");
            out.booleanValue(in.isCredentialsAllowed());
            out.key("allowedRequestMethods");
            out.openArray();
            for (HttpMethod httpMethod : in.allowedRequestMethods()) {
                HttpMethodTransformer.INSTANCE.transform(httpMethod, out, context);
            }
            out.closeArray();
            out.key("allowedRequestHeaders");
            out.arrayValue(in.allowedRequestHeaders());
            out.key("shortCircuit");
            out.booleanValue(in.isShortCircuit());
        }
        out.closeObject();
    }
}
