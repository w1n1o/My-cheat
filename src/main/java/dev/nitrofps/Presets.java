
package dev.nitrofps;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.server.level.ParticleStatus;

public final class Presets {
    public static final String[] NAMES = {
        "Vanilla", "Balanced", "Boost", "Extreme"
    };

    private Presets() {}

    public static void apply(int p) {
        Minecraft mc = Minecraft.getInstance();
        Options o = mc.options;

        switch (p) {
            case 1 -> set(o, 10, 8, 0.75,
                ParticleStatus.DECREASED,
                GraphicsPreset.FANCY,
                CloudStatus.FAST, true, true, 2, false, 120);

            case 2 -> set(o, 8, 6, 0.5,
                ParticleStatus.MINIMAL,
                GraphicsPreset.FAST,
                CloudStatus.OFF, true, false, 0, false, 260);

            case 3 -> set(o, 6, 5, 0.3,
                ParticleStatus.MINIMAL,
                GraphicsPreset.FAST,
                CloudStatus.OFF, false, false, 0, false, 260);

            default -> set(o, 12, 12, 1.0,
                ParticleStatus.ALL,
                GraphicsPreset.FANCY,
                CloudStatus.FANCY, true, true, 2, true, 120);
        }

        o.save();

        if (mc.levelRenderer != null) {
            mc.levelRenderer.allChanged();
        }
    }

    private static void set(
        Options o,
        int render,
        int sim,
        double entity,
        ParticleStatus particles,
        GraphicsPreset gfx,
        CloudStatus clouds,
        boolean ao,
        boolean shadows,
        int blend,
        boolean vsync,
        int maxFps
    ) {
        o.applyGraphicsPreset(gfx);

        o.renderDistance().set(render);
        o.simulationDistance().set(sim);
        o.entityDistanceScaling().set(entity);
        o.particles().set(particles);
        o.cloudStatus().set(clouds);
        o.ambientOcclusion().set(ao);
        o.entityShadows().set(shadows);
        o.biomeBlendRadius().set(blend);
        o.enableVsync().set(vsync);
        o.framerateLimit().set(maxFps);
    }
}
