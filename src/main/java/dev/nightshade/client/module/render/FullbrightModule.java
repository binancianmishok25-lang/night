package dev.nightshade.client.module.render;

import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import dev.nightshade.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class FullbrightModule extends Module {
    private double previousGamma;
    private final NumberSetting brightness = add(new NumberSetting("Brightness", 16.0, 1.0, 16.0, 1.0));
    public FullbrightModule() { super("Fullbright", "Підвищує яскравість клієнтського зображення.", Category.RENDER, 0); }
    @Override protected void onEnable(Minecraft client) { previousGamma = client.options.gamma().get(); client.options.gamma().set(brightness.get()); }
    @Override protected void onTick(Minecraft client) { client.options.gamma().set(brightness.get()); }
    @Override protected void onDisable(Minecraft client) { client.options.gamma().set(previousGamma); }
}
