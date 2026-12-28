package dev.nightshade.client.module.render;

import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import dev.nightshade.client.setting.ColorSetting;
import dev.nightshade.client.setting.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.renderer.state.BlockOutlineRenderState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BlockHighlightModule extends Module {
    private final ColorSetting color = add(new ColorSetting("Color", 0xE675D9FF));
    private final NumberSetting range = add(new NumberSetting("Range", 8.0, 2.0, 32.0, 1.0));

    public BlockHighlightModule() {
        super("Block Highlight", "Змінює 3D-контур блока, на який наведено приціл.", Category.WORLD, 0);
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register(this::render);
    }

    private boolean render(WorldRenderContext context, BlockOutlineRenderState outline) {
        if (!enabled() || outline == null || outline.shape().isEmpty() || context.worldState() == null
                || context.worldState().cameraRenderState == null) return false;
        Vec3 camera = context.worldState().cameraRenderState.pos;
        if (camera.distanceToSqr(outline.pos().getX() + 0.5, outline.pos().getY() + 0.5,
                outline.pos().getZ() + 0.5) > range.get() * range.get()) return false;
        for (AABB local : outline.shape().toAabbs()) {
            WorldLines.box(context.consumers(), outline.pos().getX() + local.minX - camera.x,
                    outline.pos().getY() + local.minY - camera.y, outline.pos().getZ() + local.minZ - camera.z,
                    outline.pos().getX() + local.maxX - camera.x, outline.pos().getY() + local.maxY - camera.y,
                    outline.pos().getZ() + local.maxZ - camera.z, color.get(), 2.0f);
        }
        return true;
    }
}
