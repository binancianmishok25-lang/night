package dev.nightshade.client.mixin;

import dev.nightshade.client.NightshadeClient;
import dev.nightshade.client.module.movement.FreecamModule;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "getCameraEntity", at = @At("RETURN"), cancellable = true)
    private void nightshade$useFreecamEntity(CallbackInfoReturnable<Entity> cir) {
        var module = NightshadeClient.modules().find("Freecam").orElse(null);
        if (module instanceof FreecamModule freecam && freecam.enabled() && freecam.cameraEntity() != null)
            cir.setReturnValue(freecam.cameraEntity());
    }
}
