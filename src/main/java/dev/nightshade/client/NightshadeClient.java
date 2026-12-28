package dev.nightshade.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nightshade.client.config.ClientConfig;
import dev.nightshade.client.gui.ClickGuiScreen;
import dev.nightshade.client.module.Module;
import dev.nightshade.client.module.ModuleRegistry;
import dev.nightshade.client.module.NightshadeModules;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class NightshadeClient implements ClientModInitializer {
    private static final ModuleRegistry MODULES = new ModuleRegistry();
    private static final ClientConfig CONFIG = new ClientConfig(PathProvider.configPath());
    private static final Set<Integer> PREVIOUS_KEYS = new HashSet<>();
    private KeyMapping openGui;

    @Override public void onInitializeClient() {
        NightshadeModules.bind(MODULES);
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("nightshade", "main"));
        openGui = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.nightshade.open_gui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) client.setScreen(new ClickGuiScreen(MODULES, CONFIG));
            Set<Integer> down = new HashSet<>();
            for (Module module : MODULES.all()) {
                int keyCode = module.keyCode();
                if (keyCode > 0 && InputConstants.isKeyDown(client.getWindow(), keyCode)) {
                    down.add(keyCode);
                    if (!PREVIOUS_KEYS.contains(keyCode)) {
                        try { module.toggle(client); CONFIG.capture(MODULES); CONFIG.save(); }
                        catch (RuntimeException ignored) { }
                    }
                }
            }
            PREVIOUS_KEYS.clear();
            PREVIOUS_KEYS.addAll(down);
            MODULES.tick(client);
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nightshade", "hud"), (graphics, deltaTracker) -> {
            Minecraft client = Minecraft.getInstance();
            if (client.player == null || client.options.hideGui) return;
            int y = 8;
            for (Module module : MODULES.all()) if (module.enabled()) {
                graphics.drawString(client.font, Component.literal(module.name()), 8, y, 0xFFC99AFF, true);
                y += 11;
            }
            String coords = String.format("XYZ %.1f / %.1f / %.1f", client.player.getX(), client.player.getY(), client.player.getZ());
            graphics.drawString(client.font, coords, 8, y + 3, 0xFFD2CDD7, true);
            y += 16;
            graphics.drawString(client.font, "FPS " + client.getFps(), 8, y, 0xFFB8A8CC, true);
            y += 11;
            var connection = client.getConnection();
            var playerInfo = connection == null ? null : connection.getPlayerInfo(client.player.getUUID());
            graphics.drawString(client.font, "Ping " + (playerInfo == null ? "—" : playerInfo.getLatency() + " ms"), 8, y, 0xFFB8A8CC, true);
            y += 11;
            var velocity = client.player.getDeltaMovement();
            double horizontalSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z) * 20.0;
            graphics.drawString(client.font, String.format("Speed %.2f m/s", horizontalSpeed), 8, y, 0xFFB8A8CC, true);
            y += 11;
            for (var effect : client.player.getActiveEffects()) {
                graphics.drawString(client.font, effect.getEffect().value().getDisplayName(), 8, y, 0xFFC9B1E8, true);
                y += 11;
            }
        });
        CONFIG.load(MODULES, Minecraft.getInstance());
    }

    public static ModuleRegistry modules() { return MODULES; }
    public static ClientConfig config() { return CONFIG; }
}
