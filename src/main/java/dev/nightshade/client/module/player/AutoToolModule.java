package dev.nightshade.client.module.player;

import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;

public final class AutoToolModule extends Module {
    private int previousSlot = -1;
    private int selectedToolSlot = -1;
    public AutoToolModule() { super("Auto Tool", "Під час ламання блока вибирає найшвидший інструмент на хотбарі.", Category.PLAYER, 0); }

    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null || !client.options.keyAttack.isDown()
                || !(client.hitResult instanceof BlockHitResult hit)) { restore(client); return; }
        var state = client.level.getBlockState(hit.getBlockPos());
        var inventory = client.player.getInventory();
        int bestSlot = inventory.getSelectedSlot();
        float bestSpeed = inventory.getItem(bestSlot).getDestroySpeed(state);
        for (int slot = 0; slot < 9; slot++) {
            float speed = inventory.getItem(slot).getDestroySpeed(state);
            if (speed > bestSpeed) { bestSpeed = speed; bestSlot = slot; }
        }
        if (bestSlot != inventory.getSelectedSlot()) {
            if (previousSlot < 0) previousSlot = inventory.getSelectedSlot();
            selectedToolSlot = bestSlot;
            inventory.setSelectedSlot(bestSlot);
        }
    }

    @Override protected void onDisable(Minecraft client) { restore(client); }
    private void restore(Minecraft client) {
        if (client.player != null && previousSlot >= 0 && client.player.getInventory().getSelectedSlot() == selectedToolSlot) {
            client.player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
        selectedToolSlot = -1;
    }
}
