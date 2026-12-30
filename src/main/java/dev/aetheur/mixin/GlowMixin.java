package dev.aetheur.mixin;

import dev.aetheur.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class GlowMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void aetheur$glow(Entity e, CallbackInfoReturnable<Boolean> cir) {
        if (Modules.ESP.on && e instanceof LivingEntity) cir.setReturnValue(true);
    }
}
