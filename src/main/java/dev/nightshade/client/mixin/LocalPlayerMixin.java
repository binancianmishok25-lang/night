package dev.nightshade.client.mixin;

import dev.nightshade.client.NightshadeClient;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
abstract class LocalPlayerMixin {
    @Inject(method = "aiStep", at = @At("HEAD"), cancellable = true)
    private void nightshade$freezeWhileFreecam(CallbackInfo ci) {
        if (NightshadeClient.modules().find("Freecam").map(module -> module.enabled()).orElse(false)) {
            ((LocalPlayer) (Object) this).setDeltaMovement(Vec3.ZERO);
            ci.cancel();
        }
    }
}
