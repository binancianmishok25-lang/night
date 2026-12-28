package dev.nightshade.client.module.player;

import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import net.minecraft.client.Minecraft;

public final class AutoRespawnModule extends Module {
    public AutoRespawnModule() { super("Auto Respawn", "Надсилає запит на відродження, коли гравець помер.", Category.PLAYER, 0); }
    @Override protected void onTick(Minecraft client) {
        if (client.player != null && client.player.isDeadOrDying()) client.player.respawn();
    }
}
