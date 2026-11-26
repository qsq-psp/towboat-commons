package mujica.json.provided.netty;

import io.netty.util.Version;
import mujica.json.handler.JsonHandler;
import mujica.json.handler.JsonStructure;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

@CodeHistory(date = "2022/3/25", project = "infrastructure", name = "NettyVersionValue")
@CodeHistory(date = "2026/5/25")
public class VersionTransformer implements JsonContextTransformer<Version>, JsonStructure {

    public static final VersionTransformer INSTANCE = new VersionTransformer();

    @Override
    public void transform(@NotNull Version version, @NotNull JsonHandler out, @Nullable JsonContext context) {
        out.openObject();
        {
            out.key("artifactId");
            out.stringValue(version.artifactId());
            out.key("artifactVersion");
            out.stringValue(version.artifactVersion());
            out.key("buildTime");
            out.numberValue(version.buildTimeMillis());
            out.key("commitTime");
            out.numberValue(version.commitTimeMillis());
            out.key("shortCommitHash");
            out.stringValue(version.shortCommitHash());
            out.key("longCommitHash");
            out.stringValue(version.longCommitHash());
            out.key("repositoryStatus");
            out.stringValue(version.repositoryStatus());
        }
        out.closeObject();
    }

    @Override
    public void json(@NotNull JsonHandler jh) {
        jh.openObject();
        for (Map.Entry<String, Version> entry : Version.identify().entrySet()) {
            jh.key(entry.getKey());
            transform(entry.getValue(), jh, null);
        }
        jh.closeObject();
    }
}
