package dev.nitrofps;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class NitroFps implements ClientModInitializer {
    public static final String ID = "nitrofps";

    private static final int BG = 0xB0101018;
    private static final int ACCENT = 0xFFFF6B1A;
    private static final int TEXT = 0xFFE8E8F0;
    private static final int DIM = 0xFF8A8A9A;

    private static boolean hudVisible = true;
    private static int preset = 0;

    private static KeyMapping toggleHud, cyclePreset, boostNow;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        toggleHud = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.nitrofps.toggle_hud", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, cat));
        cyclePreset = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.nitrofps.cycle_preset", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, cat));
        boostNow = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.nitrofps.max_boost", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, cat));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (toggleHud.consumeClick()) hudVisible = !hudVisible;
            while (cyclePreset.consumeClick()) setPreset((preset + 1) % Presets.NAMES.length);
            while (boostNow.consumeClick()) setPreset(Presets.NAMES.length - 1);
        });

        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS,
                Identifier.fromNamespaceAndPath(ID, "hud"),
                (GuiGraphics g, net.minecraft.client.DeltaTracker dt) -> render(g));
    }

    private static void setPreset(int p) {
        preset = p;
        Presets.apply(p);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null)
            mc.player.displayClientMessage(Component.literal("NitroFPS: " + Presets.NAMES[p]), true);
    }

    private static int fpsColor(int fps) {
        return fps >= 120 ? 0xFF4DFF88 : fps >= 60 ? 0xFFFFD84D : 0xFFFF5555;
    }

    private static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (!hudVisible || mc.player == null || mc.options.hideGui) return;

        int fps = mc.getFps();
        int ping = 0;
        if (mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) ping = info.getLatency();
        }
        String xyz = String.format("%d  %d  %d", (int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ());

        int x = 6, y = 6, w = 118, h = 48;
        g.fill(x, y, x + w, y + h, BG);
        g.fill(x, y, x + 2, y + h, ACCENT);

        g.drawString(mc.font, fps + " FPS", x + 8, y + 5, fpsColor(fps), true);
        g.drawString(mc.font, ping + " ms", x + 66, y + 5, TEXT, true);
        g.drawString(mc.font, xyz, x + 8, y + 18, TEXT, true);
        g.drawString(mc.font, "MODE", x + 8, y + 32, DIM, false);
        g.drawString(mc.font, Presets.NAMES[preset].toUpperCase(), x + 40, y + 32, ACCENT, true);
    }
        }
