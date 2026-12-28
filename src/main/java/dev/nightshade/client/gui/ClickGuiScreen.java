package dev.nightshade.client.gui;

import dev.nightshade.client.config.ClientConfig;
import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import dev.nightshade.client.module.ModuleRegistry;
import dev.nightshade.client.setting.NumberSetting;
import dev.nightshade.client.setting.BlockSelectionSetting;
import dev.nightshade.client.module.render.BlockEspModule;
import dev.nightshade.client.setting.Setting;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

public final class ClickGuiScreen extends Screen {
    private static final int WIDTH = 350;
    private static final int HEADER = 29;
    private final ModuleRegistry modules;
    private final ClientConfig config;
    private Category category = Category.RENDER;
    private boolean dragging;
    private double dragX, dragY;
    private Module bindingModule;
    private Module expandedModule;
    private String searchQuery = "";
    private String selectedProfile;
    private String renameBuffer = "";
    private boolean renamingProfile;

    public ClickGuiScreen(ModuleRegistry modules, ClientConfig config) {
        super(Component.literal("NIGHTSHADE"));
        this.modules = modules;
        this.config = config;
        this.selectedProfile = config.activeProfile();
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        int x = config.guiX(), y = config.guiY();
        int height = Math.max(110, Math.min(480, this.height - y - 12));
        int alpha = (int) (config.opacity() * 255) << 24;
        graphics.fill(x, y, x + WIDTH, y + height, alpha | 0x17151D);
        graphics.fill(x, y, x + WIDTH, y + HEADER, 0xFF211A2C);
        graphics.fill(x, y + HEADER, x + 3, y + height, 0xFF9A5CFF);
        graphics.drawString(font, "NIGHTSHADE", x + 13, y + 9, 0xFFE9DFFF, false);
        graphics.drawString(font, "1.21.11 · " + modules.all().stream().filter(Module::enabled).count() + " активні", x + WIDTH - 142, y + 9, 0xFFAAA2B5, false);
        graphics.drawString(font, "Пошук  " + searchQuery + (searchQuery.isEmpty() ? "_" : ""), x + 13, y + 34, 0xFFC7B2E4, false);
        drawCategories(graphics, x, y);
        if (category == Category.CONFIG) {
            drawProfiles(graphics, x, y);
            graphics.drawString(font, "Профілі зберігаються окремо в config/nightshade.", x + 13, y + height - 15, 0xFF827B89, false);
            super.render(graphics, mouseX, mouseY, delta);
            return;
        }
        int rowY = y + 97;
        for (Module module : visibleModules()) {
            graphics.fill(x + 10, rowY, x + WIDTH - 10, rowY + 27, module.enabled() ? 0xFF30233F : 0xFF211F27);
            graphics.drawString(font, module.name(), x + 19, rowY + 5, module.enabled() ? 0xFFE8D8FF : 0xFFB5AFBC, false);
            String bind = module.keyCode() == 0 ? "NONE" : "KEY " + module.keyCode();
            graphics.drawString(font, bindingModule == module ? "PRESS KEY" : bind, x + WIDTH - 119, rowY + 5,
                    bindingModule == module ? 0xFFE8D8FF : 0xFF77727D, false);
            graphics.drawString(font, module.enabled() ? "ON" : "OFF", x + WIDTH - 42, rowY + 5,
                    module.enabled() ? 0xFFC394FF : 0xFF77727D, false);
            rowY += 32;
        }
        if (expandedModule != null && visibleModules().contains(expandedModule)) {
            rowY += 2;
            for (Setting<?> setting : expandedModule.settings()) {
                graphics.fill(x + 18, rowY, x + WIDTH - 18, rowY + 19, 0xFF26212C);
                graphics.drawString(font, setting.name(), x + 25, rowY + 5, 0xFFC8BBD5, false);
                String value = setting instanceof BlockSelectionSetting selected ? selected.size() + " blocks" : setting.serialize();
                graphics.drawString(font, value, x + WIDTH - 104, rowY + 5, 0xFFD9B8FF, false);
                rowY += 21;
            }
        }
        String footer = expandedModule instanceof BlockEspModule
                ? "Наведіться на блок: ЛКМ додає · ПКМ прибирає останній"
                : "ЛКМ: перемкнути · ПКМ: keybind · коліщатко: прозорість";
        graphics.drawString(font, footer, x + 13, y + height - 15, 0xFF827B89, false);
        super.render(graphics, mouseX, mouseY, delta);
    }

    private void drawCategories(GuiGraphics graphics, int x, int y) {
        int tabX = x + 13, tabY = y + 58;
        for (Category item : Category.values()) {
            graphics.drawString(font, item.title(), tabX, tabY, item == category ? 0xFFAF7BFF : 0xFF8A8491, false);
            tabX += font.width(item.title()) + 13;
            if (tabX > x + WIDTH - 50) { tabX = x + 13; tabY += 15; }
        }
    }

    private void drawProfiles(GuiGraphics graphics, int x, int y) {
        int top = y + 97;
        graphics.drawString(font, "Профіль: " + config.activeProfile(), x + 13, top, 0xFFE2D3F4, false);
        drawButton(graphics, x + 12, top + 17, x + 91, top + 39, "+ Створити");
        drawButton(graphics, x + 96, top + 17, x + 175, top + 39, "Назва");
        drawButton(graphics, x + 180, top + 17, x + 259, top + 39, "Експорт");
        drawButton(graphics, x + 264, top + 17, x + 338, top + 39, "Імпорт");
        graphics.drawString(font, renamingProfile ? "Нова назва: " + renameBuffer + "_"
                : "ЛКМ: завантажити · ПКМ: видалити · середня: вибрати", x + 13, top + 45,
                renamingProfile ? 0xFFC7A6F1 : 0xFF91899A, false);
        int rowY = top + 64;
        for (String profile : config.profiles()) {
            boolean active = profile.equals(config.activeProfile());
            graphics.fill(x + 12, rowY, x + 338, rowY + 24, active ? 0xFF352442 : 0xFF211F27);
            graphics.drawString(font, profile + (active ? "  АКТИВНИЙ" : ""), x + 21, rowY + 7,
                    profile.equals(selectedProfile) ? 0xFFD7B7FF : 0xFFB5AFBC, false);
            rowY += 28;
        }
    }

    private void drawButton(GuiGraphics graphics, int left, int top, int right, int bottom, String label) {
        graphics.fill(left, top, right, bottom, 0xFF30253C);
        graphics.drawString(font, label, left + 8, top + 7, 0xFFD8C3F0, false);
    }

    private void profileMessage(String message) {
        Minecraft.getInstance().gui.getChat().addMessage(Component.literal("[NIGHTSHADE] " + message));
    }

    private boolean clickProfiles(double mouseX, double mouseY, int button, int x, int y) {
        int top = y + 97;
        if (mouseY >= top + 17 && mouseY < top + 39) {
            if (mouseX >= x + 12 && mouseX < x + 91 && button == 0) {
                int index = 1;
                while (config.profiles().contains("profile-" + index)) index++;
                String name = "profile-" + index;
                if (config.createProfile(name, modules) && config.switchProfile(name, modules, Minecraft.getInstance())) {
                    selectedProfile = name;
                    profileMessage("Створено профіль " + name);
                }
                return true;
            }
            if (mouseX >= x + 96 && mouseX < x + 175 && button == 0) {
                if (selectedProfile.equals("default")) { profileMessage("Профіль default захищений від перейменування."); return true; }
                renamingProfile = true;
                renameBuffer = selectedProfile.equals("default") ? "" : selectedProfile;
                return true;
            }
            if (mouseX >= x + 180 && mouseX < x + 259 && button == 0) {
                Path destination = configExportDirectory().resolve(selectedProfile + ".json");
                profileMessage(config.exportProfile(selectedProfile, destination) ? "Експортовано в " + destination
                        : "Не вдалося експортувати профіль.");
                return true;
            }
            if (mouseX >= x + 264 && mouseX < x + 338 && button == 0) {
                importLatestProfile();
                return true;
            }
        }
        int rowY = top + 64;
        for (String profile : config.profiles()) {
            if (mouseX >= x + 12 && mouseX < x + 338 && mouseY >= rowY && mouseY < rowY + 24) {
                selectedProfile = profile;
                if (button == 1) {
                    profileMessage(config.deleteProfile(profile, modules, Minecraft.getInstance())
                            ? "Видалено профіль " + profile : "Профіль default не можна видалити.");
                    selectedProfile = config.activeProfile();
                } else if (button == 0 && config.switchProfile(profile, modules, Minecraft.getInstance())) {
                    profileMessage("Завантажено профіль " + profile);
                }
                return true;
            }
            rowY += 28;
        }
        return true;
    }

    private Path configExportDirectory() {
        return FabricLoader.getInstance().getConfigDir().resolve("nightshade").resolve("exports");
    }

    private void importLatestProfile() {
        Path directory = configExportDirectory();
        try {
            if (!Files.isDirectory(directory)) { profileMessage("Спочатку експортуйте профіль у цій сесії."); return; }
            Path source;
            try (var stream = Files.list(directory)) {
                source = stream.filter(path -> path.getFileName().toString().endsWith(".json"))
                        .max(java.util.Comparator.comparingLong(path -> path.toFile().lastModified())).orElse(null);
            }
            if (source == null) { profileMessage("Файлів експорту немає."); return; }
            int index = 1;
            while (config.profiles().contains("imported-" + index)) index++;
            String name = "imported-" + index;
            if (config.importProfile(name, source) && config.switchProfile(name, modules, Minecraft.getInstance())) {
                selectedProfile = name;
                profileMessage("Імпортовано " + source.getFileName() + " як " + name);
            } else profileMessage("Не вдалося імпортувати профіль.");
        } catch (IOException exception) {
            profileMessage("Помилка читання експорту: " + exception.getMessage());
        }
    }

    private Category categoryAt(double mouseX, double mouseY, int x, int y) {
        int tabX = x + 13, tabY = y + 58;
        for (Category item : Category.values()) {
            int tabWidth = font.width(item.title());
            if (mouseX >= tabX && mouseX <= tabX + tabWidth && mouseY >= tabY - 2 && mouseY <= tabY + 11) return item;
            tabX += tabWidth + 13;
            if (tabX > x + WIDTH - 50) { tabX = x + 13; tabY += 15; }
        }
        return null;
    }

    private java.util.List<Module> visibleModules() {
        String query = searchQuery.toLowerCase(java.util.Locale.ROOT);
        return modules.in(category).stream().filter(module -> query.isEmpty()
                || module.name().toLowerCase(java.util.Locale.ROOT).contains(query)
                || module.description().toLowerCase(java.util.Locale.ROOT).contains(query)).toList();
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x(), mouseY = event.y();
        int button = event.button();
        int x = config.guiX(), y = config.guiY();
        if (button == 1 && (mouseX < x || mouseX >= x + WIDTH || mouseY < y || mouseY >= y + 480)) { onClose(); return true; }
        if (button == 0 && mouseY >= y && mouseY < y + HEADER && mouseX >= x && mouseX < x + WIDTH) {
            dragging = true; dragX = mouseX - x; dragY = mouseY - y; return true;
        }
        Category clickedCategory = categoryAt(mouseX, mouseY, x, y);
        if (clickedCategory != null) { category = clickedCategory; return true; }
        if (category == Category.CONFIG) return clickProfiles(mouseX, mouseY, button, x, y);
        int rowY = y + 97;
        for (Module module : visibleModules()) {
            if (mouseX >= x + 10 && mouseX <= x + WIDTH - 10 && mouseY >= rowY && mouseY < rowY + 27) {
                if (button == 1) { bindingModule = module; return true; }
                if (button == 2) { expandedModule = expandedModule == module ? null : module; return true; }
                try { module.toggle(Minecraft.getInstance()); config.capture(modules); config.save(); }
                catch (RuntimeException exception) { Minecraft.getInstance().gui.getChat().addMessage(Component.literal("[NIGHTSHADE] " + exception.getMessage())); }
                return true;
            }
            rowY += 32;
        }
        if (expandedModule != null && visibleModules().contains(expandedModule)) {
            rowY += 2;
            for (Setting<?> setting : expandedModule.settings()) {
                if (mouseX >= x + 18 && mouseX <= x + WIDTH - 18 && mouseY >= rowY && mouseY < rowY + 19) {
                    if (setting instanceof BlockSelectionSetting && expandedModule instanceof BlockEspModule blockEsp) {
                        if (button == 0) {
                            Minecraft client = Minecraft.getInstance();
                            if (client.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit && client.level != null) {
                                profileMessage(blockEsp.capture(client.level.getBlockState(hit.getBlockPos()))
                                        ? "Блок додано до ESP." : "Блок уже вибраний або ціль не підходить.");
                            } else profileMessage("Наведіться на блок і натисніть його рядок у ClickGUI.");
                        } else if (button == 1) {
                            profileMessage(blockEsp.removeLastBlock() ? "Останній блок прибрано." : "Список блоків порожній.");
                        }
                    } else if (setting instanceof NumberSetting number && button == 1) number.reverse(); else setting.cycle();
                    config.capture(modules);
                    config.save();
                    return true;
                }
                rowY += 21;
            }
        }
        return true;
    }

    @Override public boolean mouseDragged(MouseButtonEvent event, double mouseX, double mouseY) {
        if (dragging) {
            config.guiPosition((int) Math.max(0, Math.min(width - WIDTH, mouseX - this.dragX)),
                    (int) Math.max(0, Math.min(height - 100, mouseY - this.dragY)));
            return true;
        }
        return super.mouseDragged(event, mouseX, mouseY);
    }

    @Override public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging) config.save();
        dragging = false;
        return super.mouseReleased(event);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        config.opacity(config.opacity() + (vertical > 0 ? 0.05 : -0.05));
        return true;
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() { config.save(); super.onClose(); }
    @Override public boolean keyPressed(KeyEvent event) {
        if (renamingProfile) {
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) { renamingProfile = false; return true; }
            if (event.key() == GLFW.GLFW_KEY_ENTER) {
                boolean renamed = config.renameProfile(selectedProfile, renameBuffer);
                if (renamed) {
                    selectedProfile = renameBuffer;
                    config.save();
                    profileMessage("Профіль перейменовано на " + renameBuffer);
                } else profileMessage("Не вдалося перейменувати профіль: default захищений; потрібне ім'я 1–32 символи A–Z, 0–9, _ або -.");
                renamingProfile = false;
                return true;
            }
            if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !renameBuffer.isEmpty()) {
                renameBuffer = renameBuffer.substring(0, renameBuffer.length() - 1);
                return true;
            }
            if (event.key() >= GLFW.GLFW_KEY_A && event.key() <= GLFW.GLFW_KEY_Z) {
                renameBuffer += (char) (event.key() + 32);
                return true;
            }
            if (event.key() >= GLFW.GLFW_KEY_0 && event.key() <= GLFW.GLFW_KEY_9) {
                renameBuffer += (char) event.key();
                return true;
            }
            if (event.key() == GLFW.GLFW_KEY_MINUS) { renameBuffer += "-"; return true; }
            if (event.key() == GLFW.GLFW_KEY_EQUAL && (event.modifiers() & GLFW.GLFW_MOD_SHIFT) != 0) {
                renameBuffer += "_";
                return true;
            }
            return true;
        }
        if (bindingModule != null) {
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) { bindingModule = null; return true; }
            if (event.key() == GLFW.GLFW_KEY_BACKSPACE) {
                bindingModule.keyCode(0);
                bindingModule = null;
                config.capture(modules);
                config.save();
                return true;
            }
            for (Module module : modules.all()) {
                if (module != bindingModule && module.keyCode() == event.key() && event.key() != 0) {
                    Minecraft.getInstance().gui.getChat().addMessage(Component.literal("[NIGHTSHADE] Ця клавіша вже призначена модулю " + module.name()));
                    bindingModule = null;
                    return true;
                }
            }
            bindingModule.keyCode(event.key());
            bindingModule = null;
            config.capture(modules);
            config.save();
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) { onClose(); return true; }
        if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
            searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_SPACE) { searchQuery += " "; return true; }
        if (event.key() >= GLFW.GLFW_KEY_A && event.key() <= GLFW.GLFW_KEY_Z) {
            searchQuery += (char) (event.key() + (event.modifiers() == 0 ? 32 : 0));
            return true;
        }
        return super.keyPressed(event);
    }
}
