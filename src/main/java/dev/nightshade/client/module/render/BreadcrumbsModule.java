package dev.nightshade.client.module.render;

import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import dev.nightshade.client.setting.ColorSetting;
import dev.nightshade.client.setting.NumberSetting;
import java.util.ArrayDeque;
import java.util.Deque;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Записує та малює локальний слід гравця у поточному світі. */
public final class BreadcrumbsModule extends Module {
    private final NumberSetting maxPoints = add(new NumberSetting("Max points", 600.0, 40.0, 2000.0, 80.0));
    private final NumberSetting spacing = add(new NumberSetting("Point spacing", 0.5, 0.1, 4.0, 0.1));
    private final ColorSetting color = add(new ColorSetting("Color", 0xD89F70FF));
    private final Deque<Vec3> points = new ArrayDeque<>();
    private Object recordedLevel;

    public BreadcrumbsModule() {
        super("Breadcrumbs", "Записує шлях гравця та показує його фіолетовою лінією.", Category.RENDER, 0);
        WorldRenderEvents.AFTER_ENTITIES.register(this::render);
    }

    @Override protected void onEnable(Minecraft client) {
        points.clear();
        recordedLevel = client.level;
        if (client.player != null && client.level != null) points.add(client.player.position());
    }

    @Override protected void onDisable(Minecraft client) {
        points.clear();
        recordedLevel = null;
    }

    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null) {
            points.clear();
            recordedLevel = null;
            return;
        }
        if (recordedLevel != client.level) {
            points.clear();
            recordedLevel = client.level;
        }
        Vec3 position = client.player.position();
        Vec3 last = points.peekLast();
        if (last == null || last.distanceToSqr(position) >= spacing.get() * spacing.get()) {
            points.addLast(position);
            while (points.size() > maxPoints.get().intValue()) points.removeFirst();
        }
    }

    private void render(WorldRenderContext context) {
        if (!enabled() || context.worldState() == null || context.worldState().cameraRenderState == null || points.size() < 2) return;
        Vec3 camera = context.worldState().cameraRenderState.pos;
        Vec3 previous = null;
        for (Vec3 point : points) {
            if (previous != null) WorldLines.line(context.consumers(), previous.x - camera.x, previous.y - camera.y,
                    previous.z - camera.z, point.x - camera.x, point.y - camera.y, point.z - camera.z, color.get(), 1.5f);
            previous = point;
        }
    }
}
