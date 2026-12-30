package dev.aetheur;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class Aetheur implements ClientModInitializer {
    static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("aetheur.txt"); }

    static void save() {
        try { Files.write(file(), Modules.ALL.stream().filter(m -> m.on).map(m -> m.name).toList()); }
        catch (Exception ignored) {}
    }

    public static int color(float hue) { return 0xFF000000 | Mth.hsvToRgb(Mth.positiveModulo(hue, 1f), 0.6f, 1f); }

    @Override
    public void onInitializeClient() {
        try {
            List<String> saved = Files.readAllLines(file());
            Modules.ALL.forEach(m -> m.on = saved.contains(m.name));
        } catch (Exception ignored) {}

        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "Open AETHEUR", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "AETHEUR"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) mc.setScreen(new ClickGui());
            if (mc.player != null)
                Modules.ALL.stream().filter(m -> m.on).forEach(m -> m.tick.accept(mc.player));
        });

        HudRenderCallback.EVENT.register((g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui || mc.screen instanceof ClickGui) return;
            float t = (System.currentTimeMillis() % 8000) / 8000f;
            g.drawString(mc.font, "AETHEUR", 6, 6, color(t));
            int y = 4;
            var active = Modules.ALL.stream().filter(m -> m.on)
                .sorted(Comparator.comparingInt((Modules.Module m) -> -mc.font.width(m.name))).toList();
            for (var m : active) {
                int w = mc.font.width(m.name), x = g.guiWidth() - w - 7, c = color(t + y / 300f);
                g.fill(x - 4, y, g.guiWidth() - 2, y + 12, 0xAA08080D);
                g.fill(g.guiWidth() - 2, y, g.guiWidth(), y + 12, c);
                g.drawString(mc.font, m.name, x, y + 2, c);
                y += 12;
            }
        });
    }
}
