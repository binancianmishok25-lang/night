package dev.nightshade.client.module.player;

import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import dev.nightshade.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;

public final class AutoEatModule extends Module {
    private final NumberSetting threshold = add(new NumberSetting("Food threshold", 16, 1, 20, 1));
    private boolean pressedUse;
    public AutoEatModule() { super("Auto Eat", "Тримає використання, доки вибрана їжа відновлює голод.", Category.PLAYER, 0); }
    @Override protected void onTick(Minecraft client) {
        if (client.player == null || client.screen != null) { release(client); return; }
        boolean foodSelected = client.player.getMainHandItem().get(DataComponents.FOOD) != null;
        boolean shouldEat = foodSelected && client.player.getFoodData().getFoodLevel() < threshold.get();
        if (shouldEat) {
            client.options.keyUse.setDown(true);
            pressedUse = true;
        } else release(client);
    }
    @Override protected void onDisable(Minecraft client) { release(client); }
    private void release(Minecraft client) {
        if (pressedUse) client.options.keyUse.setDown(false);
        pressedUse = false;
    }
}
