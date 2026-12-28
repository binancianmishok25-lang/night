package dev.nightshade.client.module.render;

import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import dev.nightshade.client.setting.ColorSetting;
import dev.nightshade.client.setting.NumberSetting;
import dev.nightshade.client.setting.BooleanSetting;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.Vec3;

public final class TracersModule extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 96.0, 8.0, 256.0, 8.0));
    private final ColorSetting color = add(new ColorSetting("Color", 0xD89F70FF));
    private final BooleanSetting players = add(new BooleanSetting("Players", true));
    private final BooleanSetting mobs = add(new BooleanSetting("Mobs", true));
    private final BooleanSetting otherEntities = add(new BooleanSetting("Other entities", true));
    public TracersModule() {
        super("Tracers", "Малює окремі 3D лінії до гравців, мобів та інших сутностей.", Category.RENDER, 0);
        WorldRenderEvents.AFTER_ENTITIES.register(this::render);
    }
    private void render(WorldRenderContext context) {
        if (!enabled() || context.worldState() == null || context.worldState().cameraRenderState == null) return;
        Vec3 camera = context.worldState().cameraRenderState.pos;
        for (EntityRenderState state : context.worldState().entityRenderStates) {
            if (state.distanceToCameraSq > range.get() * range.get()) continue;
            boolean player = state.entityType == EntityType.PLAYER;
            boolean mob = !player && state.entityType.getCategory() != MobCategory.MISC;
            if (!(player && players.get()) && !(mob && mobs.get()) && !(!player && !mob && otherEntities.get())) continue;
            int lineColor = player ? color.get() : mob ? 0xD8FF8A45 : 0xD89F70FF;
            WorldLines.line(context.consumers(), 0, 0, 0,
                    state.x - camera.x, state.y + state.boundingBoxHeight * 0.75 - camera.y, state.z - camera.z,
                    lineColor, 1.25f);
        }
    }
}
