package dev.nightshade.client.setting;

import java.util.LinkedHashSet;
import java.util.Set;

/** Набір block id; блоки додаються або прибираються дією у ClickGUI. */
public final class BlockSelectionSetting extends Setting<String> {
    private final LinkedHashSet<String> selected = new LinkedHashSet<>();
    public BlockSelectionSetting(String name) { super(name, ""); }
    public boolean contains(String blockId) { return selected.contains(blockId); }
    public boolean add(String blockId) { boolean changed = selected.add(blockId); refresh(); return changed; }
    public boolean removeLast() {
        if (selected.isEmpty()) return false;
        String last = null;
        for (String id : selected) last = id;
        selected.remove(last);
        refresh();
        return true;
    }
    public int size() { return selected.size(); }
    public Set<String> values() { return Set.copyOf(selected); }
    @Override public void set(String value) { deserialize(value); }
    @Override public void cycle() { }
    @Override public String serialize() { return String.join(",", selected); }
    @Override public void deserialize(String value) {
        selected.clear();
        if (value != null) for (String id : value.split(","))
            if (id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) selected.add(id);
        refresh();
    }
    private void refresh() { super.set(serialize()); }
}
