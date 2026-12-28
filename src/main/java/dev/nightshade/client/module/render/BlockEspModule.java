package dev.nightshade.client.module.render;

import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import dev.nightshade.client.setting.BlockSelectionSetting;
import dev.nightshade.client.setting.ColorSetting;
import dev.nightshade.client.setting.NumberSetting;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class BlockEspModule extends Module {
    private final BlockSelectionSetting blocks = add(new BlockSelectionSetting("Selected blocks"));
    private final NumberSetting range = add(new NumberSetting("Range", 24, 4, 48, 4));
    private final ColorSetting color = add(new ColorSetting("Color", 0xD69B68FF));
    private final List<BlockPos> matches = new ArrayList<>();
    private Object scanLevel;
    private int scanCooldown;

    public BlockEspModule() {
        super("Block ESP", "Підсвічує вибрані типи блоків у завантаженій околиці.", Category.RENDER, 0);
        WorldRenderEvents.AFTER_ENTITIES.register(this::render);
    }

    public boolean capture(BlockState state) {
        if (state == null || state.isAir()) return false;
        return blocks.add(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
    }

    public boolean removeLastBlock() { return blocks.removeLast(); }

    @Override protected void onEnable(Minecraft client) { matches.clear(); scanLevel = client.level; scanCooldown = 0; }
    @Override protected void onDisable(Minecraft client) { matches.clear(); scanLevel = null; }

    @Override protected void onTick(Minecraft client) {
        if (client.level == null || client.player == null || blocks.size() == 0) { matches.clear(); return; }
        if (scanLevel != client.level) { scanLevel = client.level; matches.clear(); scanCooldown = 0; }
        if (scanCooldown-- > 0) return;
        scanCooldown = 12;
        matches.clear();
        int radius = range.get().intValue();
        int vertical = Math.min(24, radius);
        BlockPos origin = client.player.blockPosition();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        outer:
        for (int x = origin.getX() - radius; x <= origin.getX() + radius; x++) {
            for (int z = origin.getZ() - radius; z <= origin.getZ() + radius; z++) {
                if ((x - origin.getX()) * (x - origin.getX()) + (z - origin.getZ()) * (z - origin.getZ()) > radius * radius) continue;
                for (int y = Math.max(client.level.getMinY(), origin.getY() - vertical);
                     y <= Math.min(client.level.getMaxY(), origin.getY() + vertical); y++) {
                    pos.set(x, y, z);
                    if (!client.level.isLoaded(pos)) continue;
                    BlockState state = client.level.getBlockState(pos);
                    if (blocks.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString())) {
                        matches.add(pos.immutable());
                        if (matches.size() >= 1200) break outer;
                    }
                }
            }
        }
    }

    private void render(WorldRenderContext context) {
        if (!enabled() || context.worldState() == null || context.worldState().cameraRenderState == null) return;
        Vec3 camera = context.worldState().cameraRenderState.pos;
        Minecraft client = Minecraft.getInstance();
        for (BlockPos pos : matches) {
            var shape = client.level.getBlockState(pos).getShape(client.level, pos);
            for (var box : shape.toAabbs()) WorldLines.box(context.consumers(),
                    pos.getX() + box.minX - camera.x, pos.getY() + box.minY - camera.y, pos.getZ() + box.minZ - camera.z,
                    pos.getX() + box.maxX - camera.x, pos.getY() + box.maxY - camera.y, pos.getZ() + box.maxZ - camera.z,
                    color.get(), 1.25f);
        }
    }
}
