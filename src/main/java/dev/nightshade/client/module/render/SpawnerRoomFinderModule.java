package dev.nightshade.client.module.render;

import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import dev.nightshade.client.setting.ColorSetting;
import dev.nightshade.client.setting.NumberSetting;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Пошук завантажених порожнин, схожих на геометрію ванільної кімнати спавнера. */
public final class SpawnerRoomFinderModule extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 24, 8, 40, 8));
    private final ColorSetting candidateColor = add(new ColorSetting("Candidate color", 0xD8F0B24D));
    private final ColorSetting spawnerColor = add(new ColorSetting("Spawner color", 0xE66DDB9B));
    private final List<Candidate> candidates = new ArrayList<>();
    private Object scannedLevel;
    private Vec3 lastScan;
    private int delay;
    private int scanPhase;

    public SpawnerRoomFinderModule() {
        super("Spawner Room Finder", "Знаходить у завантажених чанках порожнини з ознаками ванільної кімнати спавнера.", Category.RENDER, 0);
        WorldRenderEvents.AFTER_ENTITIES.register(this::render);
    }

    @Override protected void onEnable(Minecraft client) {
        candidates.clear();
        scannedLevel = client.level;
        lastScan = null;
        delay = 0;
        scanPhase = 0;
    }

    @Override protected void onDisable(Minecraft client) {
        candidates.clear();
        scannedLevel = null;
        lastScan = null;
    }

    @Override protected void onTick(Minecraft client) {
        if (client.level == null || client.player == null) { candidates.clear(); return; }
        if (scannedLevel != client.level) {
            scannedLevel = client.level;
            candidates.clear();
            lastScan = null;
            delay = 0;
            scanPhase = 0;
        }
        if (delay-- > 0 && lastScan != null && lastScan.distanceToSqr(client.player.position()) < 16) return;
        delay = 40;
        lastScan = client.player.position();
        scan(client);
    }

    private void scan(Minecraft client) {
        candidates.clear();
        int radius = range.get().intValue();
        int centerX = client.player.blockPosition().getX();
        int centerY = client.player.blockPosition().getY();
        int centerZ = client.player.blockPosition().getZ();
        int minY = Math.max(client.level.getMinY() + 1, centerY - 32);
        int maxY = Math.min(client.level.getMaxY() - 4, centerY + 32);
        int xOffset = scanPhase & 1;
        int zOffset = (scanPhase >> 1) & 1;
        scanPhase = (scanPhase + 1) & 3;
        for (int x = centerX - radius + xOffset; x <= centerX + radius; x += 2) {
            for (int z = centerZ - radius + zOffset; z <= centerZ + radius; z += 2) {
                if ((x - centerX) * (x - centerX) + (z - centerZ) * (z - centerZ) > radius * radius) continue;
                for (int y = minY; y <= maxY; y++) {
                    BlockPos center = new BlockPos(x, y, z);
                    if (!client.level.isLoaded(center)) continue;
                    BlockState centerState = client.level.getBlockState(center);
                    if (!centerState.isAir() && !centerState.is(Blocks.SPAWNER)) continue;
                    Candidate candidate = inspect(client, center);
                    if (candidate != null) {
                        boolean duplicate = candidates.stream().anyMatch(existing ->
                                existing.center().getY() == candidate.center().getY()
                                        && existing.center().distSqr(candidate.center()) < 16);
                        if (duplicate) continue;
                        candidates.add(candidate);
                        if (candidates.size() >= 64) return;
                    }
                }
            }
        }
    }

    private Candidate inspect(Minecraft client, BlockPos center) {
        // Внутрішній об'єм класичного підземелля: 5×3×5 блоків повітря.
        for (int dx = -2; dx <= 2; dx++) for (int dy = 0; dy < 3; dy++) for (int dz = -2; dz <= 2; dz++) {
            BlockPos pos = center.offset(dx, dy, dz);
            if (!client.level.isLoaded(pos)) return null;
            BlockState state = client.level.getBlockState(pos);
            if (!state.isAir() && !(dx == 0 && dy == 0 && dz == 0 && state.is(Blocks.SPAWNER))) return null;
        }
        int stoneCount = 0, ceilingCount = 0;
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            BlockPos floor = center.offset(dx, -1, dz), ceiling = center.offset(dx, 3, dz);
            if (!client.level.isLoaded(floor) || !client.level.isLoaded(ceiling)) return null;
            if (isDungeonStone(client.level.getBlockState(floor))) stoneCount++;
            if (isDungeonStone(client.level.getBlockState(ceiling))) ceilingCount++;
        }
        if (stoneCount < 14) return null;
        if (ceilingCount < 8) return null;

        int wallCount = 0;
        for (int dy = 0; dy < 3; dy++) for (int edge = -2; edge <= 2; edge++) {
            BlockPos north = center.offset(edge, dy, -3), south = center.offset(edge, dy, 3);
            if (!client.level.isLoaded(north) || !client.level.isLoaded(south)) return null;
            if (isDungeonStone(client.level.getBlockState(north))) wallCount++;
            if (isDungeonStone(client.level.getBlockState(south))) wallCount++;
            if (edge != -2 && edge != 2) {
                BlockPos west = center.offset(-3, dy, edge), east = center.offset(3, dy, edge);
                if (!client.level.isLoaded(west) || !client.level.isLoaded(east)) return null;
                if (isDungeonStone(client.level.getBlockState(west))) wallCount++;
                if (isDungeonStone(client.level.getBlockState(east))) wallCount++;
            }
        }
        if (wallCount < 8) return null;
        boolean hasSpawner = client.level.getBlockState(center).is(Blocks.SPAWNER);
        return new Candidate(center.immutable(), hasSpawner);
    }

    private boolean isDungeonStone(BlockState state) {
        return state.is(Blocks.COBBLESTONE) || state.is(Blocks.MOSSY_COBBLESTONE);
    }

    private void render(WorldRenderContext context) {
        if (!enabled() || context.worldState() == null || context.worldState().cameraRenderState == null) return;
        Vec3 camera = context.worldState().cameraRenderState.pos;
        for (Candidate candidate : candidates) {
            BlockPos pos = candidate.center();
            int color = candidate.hasSpawner() ? spawnerColor.get() : candidateColor.get();
            WorldLines.box(context.consumers(), pos.getX() - 3 - camera.x, pos.getY() - 1 - camera.y, pos.getZ() - 3 - camera.z,
                    pos.getX() + 4 - camera.x, pos.getY() + 4 - camera.y, pos.getZ() + 4 - camera.z, color, 1.75f);
        }
    }

    private record Candidate(BlockPos center, boolean hasSpawner) { }
}
