package dev.nightshade.client.module.movement;

import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import net.minecraft.client.Minecraft;

public final class SprintModule extends Module {
    public SprintModule() { super("Sprint", "Автоматично спринтує, коли гравець рухається вперед.", Category.MOVEMENT, 0); }
    @Override protected void onTick(Minecraft client) {
        if (client.player == null) return;
        client.player.setSprinting(client.options.keyUp.isDown() && client.player.getFoodData().getFoodLevel() > 6);
    }
    @Override protected void onDisable(Minecraft client) {
        if (client.player != null && !client.options.keySprint.isDown()) client.player.setSprinting(false);
    }
}
