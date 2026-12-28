package dev.nightshade.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class NightshadeModules {
    private static ModuleRegistry registry;
    private NightshadeModules() { }
    public static void bind(ModuleRegistry modules) { registry = modules; }
    public static ModuleRegistry registry() { return registry; }
    public static void reportFailure(Module module, RuntimeException exception) {
        Minecraft.getInstance().gui.getChat().addMessage(Component.literal("[NIGHTSHADE] " + module.name() + " вимкнено через помилку: " + exception.getMessage()));
    }
}
