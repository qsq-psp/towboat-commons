package mujica.json.provided.desktop;

import mujica.json.handler.JsonHandler;
import mujica.json.reflect.JsonContext;
import mujica.json.reflect.JsonContextTransformer;
import org.jetbrains.annotations.NotNull;

import javax.sound.sampled.Mixer;

/**
 * Created on 2026/11/26.
 */
public class MixerInfoTransformer implements JsonContextTransformer<Mixer.Info> {

    @Override
    public void transform(Mixer.Info in, @NotNull JsonHandler out, JsonContext context) {
        // ...
    }
}
