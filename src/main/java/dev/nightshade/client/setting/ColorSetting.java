package dev.nightshade.client.setting;

public final class ColorSetting extends Setting<Integer> {
    private static final int[] COLORS = {0xE6B579FF, 0xE678A7FF, 0xE67BCEFF, 0xE675D9FF, 0xE68D85FF};
    public ColorSetting(String name, int argb) { super(name, argb); }
    @Override public void cycle() {
        int current = 0;
        for (int i = 0; i < COLORS.length; i++) if (COLORS[i] == get()) { current = i; break; }
        set(COLORS[(current + 1) % COLORS.length]);
    }
    public int argb() { return get(); }
    @Override public String serialize() { return Integer.toUnsignedString(get()); }
    @Override public void deserialize(String value) { try { set((int) Long.parseLong(value)); } catch (NumberFormatException ignored) { } }
}
