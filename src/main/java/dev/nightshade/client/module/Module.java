package dev.nightshade.client.module;

import dev.nightshade.client.setting.Setting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

public abstract class Module {
    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;
    private int keyCode;
    protected Module(String name, String description, Category category, int keyCode) {
        this.name = name; this.description = description; this.category = category; this.keyCode = keyCode;
    }
    public final void setEnabled(boolean enabled, Minecraft client) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        try { if (enabled) onEnable(client); else onDisable(client); }
        catch (RuntimeException exception) {
            this.enabled = false;
            try { onDisable(client); } catch (RuntimeException ignored) { }
            throw exception;
        }
    }
    public final void toggle(Minecraft client) { setEnabled(!enabled, client); }
    public final void tick(Minecraft client) { if (enabled) onTick(client); }
    protected void onEnable(Minecraft client) { }
    protected void onDisable(Minecraft client) { }
    protected void onTick(Minecraft client) { }
    protected final <T extends Setting<?>> T add(T setting) { settings.add(setting); return setting; }
    public String name() { return name; }
    public String description() { return description; }
    public Category category() { return category; }
    public List<Setting<?>> settings() { return List.copyOf(settings); }
    public boolean enabled() { return enabled; }
    public int keyCode() { return keyCode; }
    public void keyCode(int keyCode) { this.keyCode = keyCode; }
}
