package dev.nightshade.client.module.movement;

import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import net.minecraft.client.Minecraft;

public final class NoClipModule extends Module {
    private boolean previousNoPhysics;
    public NoClipModule() {
        super("NoClip", "Вимикає локальну колізію гравця; сервер може відхилити переміщення.", Category.MOVEMENT, 0);
    }
    @Override protected void onEnable(Minecraft client) {
        if (client.player == null) return;
        previousNoPhysics = client.player.noPhysics;
        client.player.noPhysics = true;
    }
    @Override protected void onTick(Minecraft client) { if (client.player != null) client.player.noPhysics = true; }
    @Override protected void onDisable(Minecraft client) { if (client.player != null) client.player.noPhysics = previousNoPhysics; }
}
