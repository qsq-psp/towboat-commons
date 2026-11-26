package mujica.json.provided.netty;

import io.netty.handler.codec.http.cookie.Cookie;
import io.netty.handler.codec.http.cookie.CookieHeaderNames;
import io.netty.handler.codec.http.cookie.DefaultCookie;
import mujica.json.handler.JsonHandler;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

/**
 * Created on 2026/10/30.
 */
public class CookieTransformer implements JsonContextTransformer<Cookie> {

    public static final CookieTransformer INSTANCE = new CookieTransformer();

    @Override
    public void transform(Cookie in, @NotNull JsonHandler out, JsonContext context) {
        out.openObject();
        {
            out.key("name");
            out.stringValue(in.name());
            out.key("value");
            out.stringValue(in.value());
            out.key("wrap");
            out.booleanValue(in.wrap());
        }
        {
            String string = in.domain();
            if (string != null) {
                out.key("domain");
                out.stringValue(string);
            }
            string = in.path();
            if (string != null) {
                out.key("path");
                out.stringValue(string);
            }
        }
        {
            out.key("maxAge");
            out.numberValue(in.maxAge());
            out.key("secure");
            out.booleanValue(in.isSecure());
            out.key("httpOnly");
            out.booleanValue(in.isHttpOnly());
        }
        if (in instanceof DefaultCookie) {
            DefaultCookie defaultCookie = (DefaultCookie) in;
            CookieHeaderNames.SameSite sameSite = defaultCookie.sameSite();
            if (sameSite != null) {
                out.key("sameSite");
                out.stringValue(sameSite.name());
            }
        }
        out.closeObject();
    }
}
