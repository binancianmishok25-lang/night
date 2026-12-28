package dev.nightshade.client.setting;

public final class NumberSetting extends Setting<Double> {
    private final double minimum;
    private final double maximum;
    private final double step;
    public NumberSetting(String name, double value, double minimum, double maximum, double step) {
        super(name, Math.max(minimum, Math.min(maximum, value)));
        this.minimum = minimum; this.maximum = maximum; this.step = step;
    }
    @Override public void set(Double value) { super.set(Math.max(minimum, Math.min(maximum, value))); }
    @Override public void cycle() { set(get() + step); }
    public void reverse() { set(get() - step); }
    @Override public String serialize() { return Double.toString(get()); }
    @Override public void deserialize(String value) { try { set(Double.parseDouble(value)); } catch (NumberFormatException ignored) { } }
}
