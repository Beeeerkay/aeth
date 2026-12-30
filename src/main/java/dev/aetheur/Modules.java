package dev.aetheur;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class Modules {
    public static class Module {
        public final String name, category, info;
        public boolean on;
        public float anim;
        final Consumer<LocalPlayer> tick, off;
        Module(String n, String c, String i, Consumer<LocalPlayer> t, Consumer<LocalPlayer> o) {
            name = n; category = c; info = i; tick = t; off = o;
        }
        public void toggle() {
            on = !on;
            LocalPlayer p = Minecraft.getInstance().player;
            if (!on && p != null) off.accept(p);
            Aetheur.save();
        }
    }

    public static final List<Module> ALL = new ArrayList<>();

    static Module add(String n, String c, String i, Consumer<LocalPlayer> t, Consumer<LocalPlayer> o) {
        Module m = new Module(n, c, i, t, o);
        ALL.add(m);
        return m;
    }

    public static final Module ESP = add("ESP", "Visual", "See mobs and players through walls", p -> {}, p -> {});

    static {
        add("Fullbright", "Visual", "See in the dark",
            p -> p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 420, 0, false, false, false)),
            p -> p.removeEffect(MobEffects.NIGHT_VISION));
        add("AutoSprint", "Movement", "Always sprint when walking forward",
            p -> { if (p.input.forwardImpulse > 0 && !p.horizontalCollision && !p.isShiftKeyDown()) p.setSprinting(true); },
            p -> p.setSprinting(false));
        add("Flight", "Movement", "Double tap jump to fly",
            p -> p.getAbilities().mayfly = true,
            p -> {
                if (!p.isCreative() && !p.isSpectator()) {
                    p.getAbilities().mayfly = false;
                    p.getAbilities().flying = false;
                }
            });
        add("Speed", "Movement", "Faster ground movement", p -> {
            float f = p.input.forwardImpulse, s = p.input.leftImpulse;
            if (!p.onGround() || (f == 0 && s == 0)) return;
            double r = Math.toRadians(p.getYRot()), v = 0.4 / Math.max(1, Math.hypot(f, s));
            p.setDeltaMovement((-Math.sin(r) * f + Math.cos(r) * s) * v, p.getDeltaMovement().y,
                               (Math.cos(r) * f + Math.sin(r) * s) * v);
        }, p -> {});
        add("Step", "Movement", "Walk up full blocks",
            p -> p.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(1.0),
            p -> p.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(0.6));
        add("AutoRespawn", "Player", "Respawn instantly", p -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen instanceof DeathScreen) { p.respawn(); mc.setScreen(null); }
        }, p -> {});
    }
}
