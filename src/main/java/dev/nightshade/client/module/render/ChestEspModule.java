package dev.nightshade.client.module.render;

import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import dev.nightshade.client.setting.ColorSetting;
import dev.nightshade.client.setting.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.Vec3;

public final class ChestEspModule extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 64, 8, 128, 8));
    private final ColorSetting color = add(new ColorSetting("Color", 0xE6F09B62));
    public ChestEspModule() {
        super("Chest ESP", "Малює окремі рамки навколо скринь і ендер-скринь.", Category.RENDER, 0);
        WorldRenderEvents.AFTER_ENTITIES.register(this::render);
    }
    private void render(WorldRenderContext context) {
        if (!enabled() || context.worldState() == null || context.worldState().cameraRenderState == null) return;
        Vec3 camera = context.worldState().cameraRenderState.pos;
        for (BlockEntityRenderState state : context.worldState().blockEntityRenderStates) {
            if (state.blockEntityType != BlockEntityType.CHEST && state.blockEntityType != BlockEntityType.TRAPPED_CHEST
                    && state.blockEntityType != BlockEntityType.ENDER_CHEST) continue;
            double x = state.blockPos.getX(), y = state.blockPos.getY(), z = state.blockPos.getZ();
            if (camera.distanceToSqr(x + 0.5, y + 0.5, z + 0.5) > range.get() * range.get()) continue;
            WorldLines.box(context.consumers(), x + 0.03 - camera.x, y + 0.03 - camera.y, z + 0.03 - camera.z,
                    x + 0.97 - camera.x, y + 0.97 - camera.y, z + 0.97 - camera.z, color.get(), 1.75f);
        }
    }
}
