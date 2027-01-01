package dev.nightshade.client.gui;

import dev.nightshade.client.config.ClientConfig;
import dev.nightshade.client.module.Category;
import dev.nightshade.client.module.Module;
import dev.nightshade.client.module.ModuleRegistry;
import dev.nightshade.client.setting.NumberSetting;
import dev.nightshade.client.setting.Setting;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Nightshade's compact glass-inspired ClickGUI.
 * The screen is intentionally drawn with vector primitives and Minecraft's
 * high-resolution UI font so it remains crisp at every GUI scale.
 */
public final class ClickGuiScreen extends Screen {
    private static final int W = 884;
    private static final int H = 520;
    private static final int SIDEBAR = 174;
    private static final int TOP = 54;
    private static final int VIOLET = 0xFFB66BFF;
    private static final int TEXT = 0xFFF1EAF8;
    private static final int MUTED = 0xFF95899F;
    private static final int PANEL = 0xE916121F;
    private final ModuleRegistry modules;
    private final ClientConfig config;
    private Category category = Category.RENDER;
    private Module selected;
    private Module binding;
    private String search = "";
    private int scroll;
    private boolean dragging;
    private double dragX, dragY;
    private int originX, originY;\n    private int offsetX, offsetY;

    public ClickGuiScreen(ModuleRegistry modules, ClientConfig config) {
        super(Component.literal("NIGHTSHADE"));
        this.modules = modules;
        this.config = config;
        selected = modules.in(Category.RENDER).stream().findFirst().orElse(null);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int x = Math.max(8, (width - W) / 2);
        int y = Math.max(8, (height - H) / 2);
        originX = x;
        originY = y;
        int w = Math.min(W, width - 16);
        int h = Math.min(H, height - 16);

        g.fill(0, 0, width, height, 0x6505000B);
        g.fill(x + 4, y + 6, x + w + 4, y + h + 6, 0x55000000);
        g.fill(x, y, x + w, y + h, PANEL);
        border(g, x, y, x + w, y + h, 0xFF4B2B60);
        g.fill(x, y, x + w, y + 58, 0xF21E1728);
        g.fill(x, y + 57, x + w, y + 59, 0xFF7138A4);

        // Brand and top navigation
        g.drawString(font, "✦", x + 20, y + 17, VIOLET, false);
        g.drawString(font, "NIGHTSHADE", x + 43, y + 12, TEXT, false);
        g.drawString(font, "CLIENT  /  1.0", x + 44, y + 29, MUTED, false);
        drawTopTab(g, x + 250, y + 19, "МОДУЛІ", true);
        drawTopTab(g, x + 355, y + 19, "HUD", false);
        drawTopTab(g, x + 430, y + 19, "КОНФІГИ", category == Category.CONFIG);
        drawTopTab(g, x + 545, y + 19, "ДИЗАЙН", false);
        g.drawString(font, "—   □   ×", x + w - 72, y + 20, MUTED, false);

        // Left navigation
        g.fill(x + 1, y + 59, x + SIDEBAR, y + h - 1, 0xB70E0B15);
        g.drawString(font, "НАВІГАЦІЯ", x + 19, y + 78, MUTED, false);
        drawNav(g, x, y, Category.RENDER, "◉", 104, mouseX, mouseY);
        drawNav(g, x, y, Category.PLAYER, "♙", 148, mouseX, mouseY);
        drawNav(g, x, y, Category.WORLD, "◇", 192, mouseX, mouseY);
        drawNav(g, x, y, Category.CONFIG, "▤", 248, mouseX, mouseY);

        g.fill(x + 15, y + h - 88, x + SIDEBAR - 14, y + h - 18, 0xFF1B1424);
        border(g, x + 15, y + h - 88, x + SIDEBAR - 14, y + h - 18, 0xFF382445);
        g.drawString(font, "●", x + 27, y + h - 69, 0xFF8DDB9B, false);
        g.drawString(font, "Minecraft 1.21.11", x + 42, y + h - 69, TEXT, false);
        g.drawString(font, "Fabric  ·  ONLINE", x + 27, y + h - 48, 0xFFB9A5D0, false);
        g.drawString(font, "VIOLET  ♡", x + 27, y + h - 31, VIOLET, false);

        if (category == Category.CONFIG) {
            drawProfiles(g, x, y, w, h);
        } else {
            drawModules(g, x, y, w, mouseX, mouseY);
            drawSettings(g, x, y, w, h);
        }

        g.drawString(font, "NIGHTSHADE  •  GRAPHITE / VIOLET", x + SIDEBAR + 20, y + h - 17, 0xFF786B83, false);
        super.render(g, mouseX, mouseY, delta);
    }

    private void drawTopTab(GuiGraphics g, int x, int y, String label, boolean active) {
        if (active) {
            g.fill(x - 10, y - 8, x + font.width(label) + 12, y + 17, 0xFF39234D);
            border(g, x - 10, y - 8, x + font.width(label) + 12, y + 17, 0xFF9B54D2);
        }
        g.drawString(font, label, x, y, active ? TEXT : MUTED, false);
    }

    private void drawNav(GuiGraphics g, int x, int y, Category item, String icon, int offset, int mx, int my) {
        boolean active = category == item;
        int left = x + 12, top = y + offset;
        if (active) {
            g.fill(left, top - 8, x + SIDEBAR - 12, top + 21, 0xFF39234D);
            g.fill(left, top - 8, left + 3, top + 21, VIOLET);
            border(g, left, top - 8, x + SIDEBAR - 12, top + 21, 0xFF75429A);
        } else if (mx >= left && mx <= x + SIDEBAR - 12 && my >= top - 8 && my <= top + 21) {
            g.fill(left, top - 8, x + SIDEBAR - 12, top + 21, 0xFF211A2C);
        }
        g.drawString(font, icon, x + 27, top, active ? VIOLET : MUTED, false);
        g.drawString(font, item.title(), x + 51, top, active ? TEXT : 0xFFBDB3C8, false);
        if (item != Category.CONFIG) {
            int count = modules.in(item).size();
            g.drawString(font, String.valueOf(count), x + SIDEBAR - 37, top, MUTED, false);
        }
    }

    private void drawModules(GuiGraphics g, int x, int y, int w, int mx, int my) {
        int left = x + SIDEBAR + 18;
        int right = x + w - 258;
        g.drawString(font, category.title(), left, y + 78, TEXT, false);
        g.drawString(font, category == Category.RENDER ? "ВІЗУАЛІЗАЦІЯ СВІТУ ТА ОБ'ЄКТІВ"
                : category == Category.PLAYER ? "ІНСТРУМЕНТИ ГРАВЦЯ" : "СВІТОВІ ІНСТРУМЕНТИ", left, y + 96, MUTED, false);
        g.fill(left, y + 117, right, y + 145, 0xFF17121F);
        border(g, left, y + 117, right, y + 145, 0xFF4B315E);
        g.drawString(font, "⌕  " + (search.isEmpty() ? "Пошук модулів..." : search), left + 10, y + 126, search.isEmpty() ? MUTED : TEXT, false);

        List<Module> visible = modules.in(category).stream().filter(m -> search.isEmpty()
                || m.name().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))
                || m.description().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))).toList();
        int cardW = (right - left - 12) / 2;
        int cardY = y + 158;
        for (int i = 0; i < visible.size(); i++) {
            Module module = visible.get(i);
            int col = i % 2, row = i / 2 - scroll;
            int cx = left + col * (cardW + 12);
            int cy = cardY + row * 66;
            if (cy < cardY - 66 || cy > y + 414) continue;
            boolean active = module.enabled();
            boolean chosen = module == selected;
            g.fill(cx, cy, cx + cardW, cy + 56, chosen ? 0xFF2D1D3C : 0xFF1A1521);
            border(g, cx, cy, cx + cardW, cy + 56, chosen ? 0xFFB56AF2 : active ? 0xFF75429A : 0xFF382B43);
            g.drawString(font, iconFor(module), cx + 10, cy + 12, VIOLET, false);
            g.drawString(font, module.name(), cx + 32, cy + 8, TEXT, false);
            g.drawString(font, module.description(), cx + 32, cy + 25, MUTED, false);
            g.fill(cx + cardW - 42, cy + 10, cx + cardW - 13, cy + 27, active ? 0xFF8F42C7 : 0xFF37303E);
            g.fill(cx + cardW - (active ? 26 : 39), cy + 12, cx + cardW - (active ? 15 : 28), cy + 25, active ? 0xFFFFFFFF : 0xFF92889A);
            g.drawString(font, "⚙", cx + cardW - 24, cy + 35, chosen ? VIOLET : MUTED, false);
        }
        if (category == Category.WORLD && visible.isEmpty()) {
            g.drawString(font, "Світові модулі готуються до наступного етапу.", left + 12, cardY + 14, MUTED, false);
            g.drawString(font, "Тут з'являться інструменти аналізу блоків та оточення.", left + 12, cardY + 32, MUTED, false);
        }
    }

    private String iconFor(Module module) {
        String name = module.name().toLowerCase(Locale.ROOT);
        if (name.contains("esp") || name.contains("highlight")) return "◉";
        if (name.contains("tracer") || name.contains("breadcrumb")) return "⌁";
        if (name.contains("bright")) return "☼";
        if (name.contains("eat") || name.contains("tool") || name.contains("respawn")) return "♙";
        return "◇";
    }

    private void drawSettings(GuiGraphics g, int x, int y, int w, int h) {
        int left = x + w - 244, top = y + 72, right = x + w - 16, bottom = y + h - 39;
        g.fill(left, top, right, bottom, 0xFF17121F);
        border(g, left, top, right, bottom, 0xFF56336B);
        if (selected == null || selected.category() != category) {
            g.drawString(font, "ОБЕРИ МОДУЛЬ", left + 14, top + 18, TEXT, false);
            g.drawString(font, "Параметри з'являться тут.", left + 14, top + 39, MUTED, false);
            return;
        }
        g.drawString(font, selected.name(), left + 14, top + 16, TEXT, false);
        g.drawString(font, selected.enabled() ? "● АКТИВНИЙ" : "○ ВИМКНЕНО", left + 14, top + 35,
                selected.enabled() ? 0xFFB77BEB : MUTED, false);
        g.fill(left + 12, top + 56, right - 12, top + 57, 0xFF493052);
        int row = top + 70;
        g.drawString(font, "НАЛАШТУВАННЯ", left + 14, row, VIOLET, false);
        row += 24;
        for (Setting<?> setting : selected.settings()) {
            if (row > bottom - 42) break;
            g.drawString(font, setting.name(), left + 14, row, 0xFFD9D0E1, false);
            String value = setting.serialize();
            if (value.length() > 20) value = value.substring(0, 17) + "...";
            g.drawString(font, value, left + 14, row + 14, VIOLET, false);
            g.fill(left + 14, row + 32, right - 14, row + 33, 0xFF34263F);
            row += 48;
        }
        g.drawString(font, binding == selected ? "НАТИСНИ КЛАВІШУ..." : "ПКМ: KEYBIND  •  СЕРЕДНЯ: ВИБІР",
                left + 12, bottom - 20, MUTED, false);
    }

    private void drawProfiles(GuiGraphics g, int x, int y, int w, int h) {
        int left = x + SIDEBAR + 24;
        g.drawString(font, "Профілі конфігурації", left, y + 82, TEXT, false);
        g.drawString(font, "Окремі набори модулів та параметрів", left, y + 101, MUTED, false);
        int row = y + 135;
        for (String profile : config.profiles()) {
            g.fill(left, row, x + w - 24, row + 42, profile.equals(config.activeProfile()) ? 0xFF352344 : 0xFF1A1521);
            border(g, left, row, x + w - 24, row + 42, profile.equals(config.activeProfile()) ? 0xFF9B58C8 : 0xFF403048);
            g.drawString(font, profile, left + 14, row + 8, TEXT, false);
            g.drawString(font, profile.equals(config.activeProfile()) ? "АКТИВНИЙ" : "НАТИСНИ, ЩОБ ЗАВАНТАЖИТИ",
                    left + 14, row + 24, MUTED, false);
            row += 52;
        }
    }

    private void border(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        g.fill(x1, y1, x2, y1 + 1, color);
        g.fill(x1, y2 - 1, x2, y2, color);
        g.fill(x1, y1, x1 + 1, y2, color);
        g.fill(x2 - 1, y1, x2, y2, color);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int x = originX, y = originY, button = event.button(), w = Math.min(W, width - 16);
        if (button == 0 && my >= y && my < y + 58 && mx >= x && mx < x + w) {
            dragging = true; dragX = mx - x; dragY = my - y; return true;
        }
        if (mx >= x + 12 && mx <= x + SIDEBAR - 12) {
            if (my >= y + 96 && my < y + 132) { category = Category.RENDER; selected = modules.in(category).stream().findFirst().orElse(null); return true; }
            if (my >= y + 140 && my < y + 176) { category = Category.PLAYER; selected = modules.in(category).stream().findFirst().orElse(null); return true; }
            if (my >= y + 184 && my < y + 220) { category = Category.WORLD; selected = null; return true; }
            if (my >= y + 240 && my < y + 278) { category = Category.CONFIG; return true; }
        }
        if (category == Category.CONFIG) {
            int row = y + 135;
            for (String profile : config.profiles()) {
                if (my >= row && my < row + 42 && button == 0) {
                    if (config.switchProfile(profile, modules, Minecraft.getInstance())) selected = modules.in(category).stream().findFirst().orElse(null);
                    return true;
                }
                row += 52;
            }
            return true;
        }
        int left = x + SIDEBAR + 18, right = x + w - 258, cardW = (right - left - 12) / 2;
        List<Module> visible = modules.in(category).stream().filter(m -> search.isEmpty()
                || m.name().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))
                || m.description().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))).toList();
        int cardY = y + 158;
        for (int i = 0; i < visible.size(); i++) {
            Module module = visible.get(i);
            int cx = left + (i % 2) * (cardW + 12), cy = cardY + (i / 2 - scroll) * 66;
            if (mx >= cx && mx <= cx + cardW && my >= cy && my <= cy + 56) {
                selected = module;
                if (button == 1) { binding = module; return true; }
                if (button == 2) return true;
                try { module.toggle(Minecraft.getInstance()); config.capture(modules); config.save(); }
                catch (RuntimeException ignored) { }
                return true;
            }
        }
        if (selected != null && mx >= x + w - 244 && my >= y + 140) {
            int row = y + 166;
            for (Setting<?> setting : selected.settings()) {
                if (my >= row && my < row + 44) {
                    if (setting instanceof NumberSetting number && button == 1) number.reverse();
                    else setting.cycle();
                    config.capture(modules); config.save(); return true;
                }
                row += 48;
            }
        }
        return true;
    }

    @Override public boolean mouseDragged(MouseButtonEvent event, double mouseX, double mouseY) {
        if (dragging) return true;
        return super.mouseDragged(event, mouseX, mouseY);
    }
    @Override public boolean mouseReleased(MouseButtonEvent event) { if (dragging) config.guiPosition(offsetX, offsetY); dragging = false; return super.mouseReleased(event); }
    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (mouseX < originX + SIDEBAR + 450) scroll = Math.max(0, Math.min(8, scroll + (vertical < 0 ? 1 : -1)));
        else config.opacity(config.opacity() + (vertical > 0 ? 0.03 : -0.03));
        return true;
    }
    @Override public boolean keyPressed(KeyEvent event) {
        if (binding != null) {
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) { binding = null; return true; }
            if (event.key() == GLFW.GLFW_KEY_BACKSPACE) binding.keyCode(0); else binding.keyCode(event.key());
            binding = null; config.capture(modules); config.save(); return true;
        }
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) { onClose(); return true; }
        if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) search = search.substring(0, search.length() - 1);
        else if (event.key() >= GLFW.GLFW_KEY_A && event.key() <= GLFW.GLFW_KEY_Z) search += (char) (event.key() + 32);
        else if (event.key() == GLFW.GLFW_KEY_SPACE) search += " ";
        return true;
    }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() { config.save(); super.onClose(); }
}
