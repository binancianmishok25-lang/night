package dev.nightshade.client.module.movement;

import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import dev.nightshade.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class LongJumpModule extends Module {
    private final NumberSetting horizontal = add(new NumberSetting("Horizontal", 0.85, 0.3, 1.6, 0.05));
    private final NumberSetting vertical = add(new NumberSetting("Vertical", 0.55, 0.25, 1.0, 0.05));
    private boolean launched;
    public LongJumpModule() { super("Long Jump", "Застосовує один імпульс стрибка після приземлення.", Category.MOVEMENT, 0); }
    @Override protected void onEnable(Minecraft client) { launched = false; launchIfGrounded(client); }
    @Override protected void onTick(Minecraft client) {
        if (client.player == null) { setEnabled(false, client); return; }
        if (!launched) launchIfGrounded(client);
        else if (client.player.onGround()) setEnabled(false, client);
    }
    private void launchIfGrounded(Minecraft client) {
        if (client.player == null || !client.player.onGround()) return;
        double yaw = Math.toRadians(client.player.getYRot());
        double x = -Math.sin(yaw) * horizontal.get();
        double z = Math.cos(yaw) * horizontal.get();
        client.player.setDeltaMovement(x, vertical.get(), z);
        launched = true;
    }
}
