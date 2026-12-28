package dev.nightshade.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.nightshade.client.module.Module;
import dev.nightshade.client.module.ModuleRegistry;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;

public final class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private transient Path path;
    private transient Path basePath;
    private transient String activeProfile = "default";
    private double opacity = 0.94;
    private int guiX = 28;
    private int guiY = 28;
    private Map<String, ModuleState> modules = new HashMap<>();

    public ClientConfig(Path path) {
        this.path = path;
        this.basePath = path;
        Path activeFile = profilesDirectory().getParent().resolve("active-profile.txt");
        try {
            if (Files.isRegularFile(activeFile)) {
                String savedName = Files.readString(activeFile).trim();
                if (validName(savedName) && (savedName.equals("default") || Files.isRegularFile(profilePath(savedName)))) {
                    activeProfile = savedName;
                    this.path = profilePath(savedName);
                }
            }
        } catch (IOException exception) {
            System.err.println("[NIGHTSHADE] Не вдалося прочитати активний профіль: " + exception.getMessage());
        }
    }
    public String activeProfile() { return activeProfile; }
    public double opacity() { return opacity; }
    public void opacity(double value) { opacity = Math.max(0.55, Math.min(1.0, value)); save(); }
    public int guiX() { return guiX; }
    public int guiY() { return guiY; }
    public void guiPosition(int x, int y) { guiX = x; guiY = y; }

    public void load(ModuleRegistry registry, Minecraft client) {
        for (Module module : registry.all()) if (module.enabled()) {
            try { module.setEnabled(false, client); } catch (RuntimeException ignored) { }
        }
        if (Files.exists(path)) {
            try {
                ClientConfig saved = GSON.fromJson(Files.readString(path), ClientConfig.class);
                if (saved != null) {
                    opacity = Math.max(0.55, Math.min(1.0, saved.opacity));
                    guiX = saved.guiX;
                    guiY = saved.guiY;
                    if (saved.modules != null) modules.putAll(saved.modules);
                }
            } catch (IOException | RuntimeException exception) {
                System.err.println("[NIGHTSHADE] Некоректний конфіг: " + exception.getMessage());
            }
        }
        for (Module module : registry.all()) {
            ModuleState state = modules.get(module.name());
            if (state == null) continue;
            module.keyCode(state.keyCode);
            if (state.settings != null) for (var setting : module.settings()) {
                String value = state.settings.get(setting.name());
                if (value != null) setting.deserialize(value);
            }
            if (state.enabled) try { module.setEnabled(true, client); } catch (RuntimeException ignored) { }
        }
    }

    public void capture(ModuleRegistry registry) {
        for (Module module : registry.all()) {
            ModuleState state = new ModuleState(module.enabled(), module.keyCode());
            for (var setting : module.settings()) state.settings.put(setting.name(), setting.serialize());
            modules.put(module.name(), state);
        }
    }

    public void save() {
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(this));
            persistActiveProfile();
        } catch (IOException exception) {
            System.err.println("[NIGHTSHADE] Не вдалося зберегти конфігурацію: " + exception.getMessage());
        }
    }

    private void persistActiveProfile() {
        Path marker = profilesDirectory().getParent().resolve("active-profile.txt");
        try {
            Files.createDirectories(marker.getParent());
            Files.writeString(marker, activeProfile);
        } catch (IOException exception) {
            System.err.println("[NIGHTSHADE] Не вдалося зберегти активний профіль: " + exception.getMessage());
        }
    }

    public List<String> profiles() {
        List<String> names = new ArrayList<>();
        names.add("default");
        Path directory = profilesDirectory();
        if (Files.isDirectory(directory)) try (var files = Files.list(directory)) {
            files.filter(file -> file.getFileName().toString().endsWith(".json"))
                    .map(file -> file.getFileName().toString().replaceFirst("\\.json$", ""))
                    .filter(ClientConfig::validName).filter(name -> !name.equals("default"))
                    .forEach(names::add);
        } catch (IOException exception) {
            System.err.println("[NIGHTSHADE] Не вдалося прочитати профілі: " + exception.getMessage());
        }
        names.sort(Comparator.comparing(name -> name.equals("default") ? "" : name.toLowerCase(java.util.Locale.ROOT)));
        return List.copyOf(names);
    }

    public boolean switchProfile(String name, ModuleRegistry registry, Minecraft client) {
        if (!validName(name)) return false;
        Path target = profilePath(name);
        if (!name.equals("default") && !Files.isRegularFile(target)) return false;
        save();
        activeProfile = name;
        path = target;
        modules.clear();
        load(registry, client);
        persistActiveProfile();
        return true;
    }

    public boolean createProfile(String name, ModuleRegistry registry) {
        if (!validName(name) || name.equals("default") || Files.exists(profilePath(name))) return false;
        capture(registry);
        try {
            Files.createDirectories(profilesDirectory());
            Files.writeString(profilePath(name), GSON.toJson(this));
            return true;
        } catch (IOException exception) {
            System.err.println("[NIGHTSHADE] Не вдалося створити профіль: " + exception.getMessage());
            return false;
        }
    }

    public boolean renameProfile(String oldName, String newName) {
        if (!validName(oldName) || oldName.equals("default") || !validName(newName) || newName.equals("default")) return false;
        Path oldPath = profilePath(oldName), newPath = profilePath(newName);
        if (!Files.isRegularFile(oldPath) || Files.exists(newPath)) return false;
        try {
            Files.move(oldPath, newPath);
            if (activeProfile.equals(oldName)) { activeProfile = newName; path = newPath; persistActiveProfile(); }
            return true;
        } catch (IOException exception) {
            System.err.println("[NIGHTSHADE] Не вдалося перейменувати профіль: " + exception.getMessage());
            return false;
        }
    }

    public boolean deleteProfile(String name, ModuleRegistry registry, Minecraft client) {
        if (!validName(name) || name.equals("default")) return false;
        if (activeProfile.equals(name) && !switchProfile("default", registry, client)) return false;
        try { return Files.deleteIfExists(profilePath(name)); }
        catch (IOException exception) {
            System.err.println("[NIGHTSHADE] Не вдалося видалити профіль: " + exception.getMessage());
            return false;
        }
    }

    public boolean exportProfile(String name, Path destination) {
        if (!validName(name)) return false;
        try {
            Files.createDirectories(destination.toAbsolutePath().getParent());
            Files.copy(profilePath(name), destination, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException exception) {
            System.err.println("[NIGHTSHADE] Не вдалося експортувати профіль: " + exception.getMessage());
            return false;
        }
    }

    public boolean importProfile(String name, Path source) {
        if (!validName(name) || name.equals("default") || !Files.isRegularFile(source) || Files.exists(profilePath(name))) return false;
        try {
            ClientConfig imported = GSON.fromJson(Files.readString(source), ClientConfig.class);
            if (imported == null || imported.modules == null) return false;
            Files.createDirectories(profilesDirectory());
            Files.writeString(profilePath(name), GSON.toJson(imported));
            return true;
        } catch (IOException | RuntimeException exception) {
            System.err.println("[NIGHTSHADE] Не вдалося імпортувати профіль: " + exception.getMessage());
            return false;
        }
    }

    private Path profilesDirectory() { return basePath.getParent().resolve("nightshade").resolve("profiles"); }
    private Path profilePath(String name) { return name.equals("default") ? basePath : profilesDirectory().resolve(name + ".json"); }
    private static boolean validName(String name) { return name != null && name.matches("[A-Za-z0-9_-]{1,32}"); }

    private static final class ModuleState {
        boolean enabled;
        int keyCode;
        Map<String, String> settings = new HashMap<>();
        ModuleState(boolean enabled, int keyCode) { this.enabled = enabled; this.keyCode = keyCode; }
    }
}
