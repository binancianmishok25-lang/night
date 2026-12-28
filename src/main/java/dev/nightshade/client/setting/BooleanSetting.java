package dev.nightshade.client.setting;

public final class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, boolean value) { super(name, value); }
    @Override public void cycle() { set(!get()); }
    @Override public String serialize() { return Boolean.toString(get()); }
    @Override public void deserialize(String value) { set(Boolean.parseBoolean(value)); }
}
