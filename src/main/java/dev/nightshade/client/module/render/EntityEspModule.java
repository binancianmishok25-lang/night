package dev.nightshade.client.module.render;

import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import dev.nightshade.client.setting.ColorSetting;
import dev.nightshade.client.setting.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;

public final class EntityEspModule extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 64, 8, 128, 8));
    private final ColorSetting color = add(new ColorSetting("Color", 0xE67BCEFF));
    public EntityEspModule() {
        super("Entity ESP", "Малює 3D рамки навколо сутностей, крім гравців.", Category.RENDER, 0);
        WorldRenderEvents.AFTER_ENTITIES.register(this::render);
    }
    private void render(WorldRenderContext context) {
        if (!enabled() || context.worldState() == null || context.worldState().cameraRenderState == null) return;
        Vec3 camera = context.worldState().cameraRenderState.pos;
        for (EntityRenderState state : context.worldState().entityRenderStates) {
            if (state.entityType == EntityType.PLAYER || state.entityType == EntityType.ITEM
                    || state.distanceToCameraSq > range.get() * range.get()) continue;
            double half = state.boundingBoxWidth * 0.5;
            WorldLines.box(context.consumers(), state.x - half - camera.x, state.y - camera.y, state.z - half - camera.z,
                    state.x + half - camera.x, state.y + state.boundingBoxHeight - camera.y, state.z + half - camera.z,
                    color.get(), 1.25f);
        }
    }
}
