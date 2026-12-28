package dev.nightshade.client.module.movement;

import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import dev.nightshade.client.setting.BooleanSetting;
import dev.nightshade.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class FreecamModule extends Module {
    private final NumberSetting speed = add(new NumberSetting("Horizontal speed", 0.55, 0.1, 2.0, 0.15));
    private final NumberSetting verticalSpeed = add(new NumberSetting("Vertical speed", 0.45, 0.1, 2.0, 0.15));
    private final BooleanSetting collision = add(new BooleanSetting("Camera collision", true));
    private FreecamCamera camera;

    public FreecamModule() {
        super("Freecam", "Відокремлює камеру від нерухомого гравця; рух WASD, Space і Shift.", Category.MOVEMENT, 0);
    }
    public FreecamCamera cameraEntity() { return camera; }
    @Override protected void onEnable(Minecraft client) {
        if (client.player == null || client.level == null) return;
        camera = new FreecamCamera(client.level);
        camera.setPos(client.player.getX(), client.player.getY() + client.player.getEyeHeight(), client.player.getZ());
        camera.setYRot(client.player.getYRot());
        camera.setXRot(client.player.getXRot());
    }
    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null) return;
        if (camera == null || camera.level() != client.level) {
            camera = new FreecamCamera(client.level);
            camera.setPos(client.player.getX(), client.player.getY() + client.player.getEyeHeight(), client.player.getZ());
        }
        camera.setYRot(client.player.getYRot());
        camera.setXRot(client.player.getXRot());
        double forward = (client.options.keyUp.isDown() ? 1 : 0) - (client.options.keyDown.isDown() ? 1 : 0);
        double strafe = (client.options.keyRight.isDown() ? 1 : 0) - (client.options.keyLeft.isDown() ? 1 : 0);
        double yaw = Math.toRadians(camera.getYRot());
        double dx = -Math.sin(yaw) * forward + Math.cos(yaw) * strafe;
        double dz = Math.cos(yaw) * forward + Math.sin(yaw) * strafe;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length > 1) { dx /= length; dz /= length; }
        double dy = (client.options.keyJump.isDown() ? 1 : 0) - (client.options.keyShift.isDown() ? 1 : 0);
        Vec3 delta = new Vec3(dx * speed.get(), dy * verticalSpeed.get(), dz * speed.get());
        if (!collision.get() || client.level.noCollision(camera, camera.getBoundingBox().move(delta)))
            camera.setPos(camera.getX() + delta.x, camera.getY() + delta.y, camera.getZ() + delta.z);
    }
    @Override protected void onDisable(Minecraft client) { camera = null; }
}
