package dev.nightshade.client.setting;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class SettingTest {
    @Test void numberSettingCyclesAndClamps() {
        NumberSetting setting = new NumberSetting("Range", 8, 2, 10, 2);
        setting.cycle();
        assertEquals(10.0, setting.get());
        setting.cycle();
        assertEquals(10.0, setting.get());
        setting.deserialize("999");
        assertEquals(10.0, setting.get());
        setting.reverse();
        assertEquals(8.0, setting.get());
    }

    @Test void colorSettingSerializesAndCycles() {
        ColorSetting setting = new ColorSetting("Color", 0xE6B579FF);
        String saved = setting.serialize();
        setting.cycle();
        assertNotEquals(saved, setting.serialize());
        setting.deserialize(saved);
        assertEquals(0xE6B579FF, setting.get());
    }

    @Test void blockSelectionPersistsMultipleVanillaBlocks() {
        BlockSelectionSetting selection = new BlockSelectionSetting("Selected blocks");
        assertTrue(selection.add("minecraft:diamond_ore"));
        assertTrue(selection.add("minecraft:spawner"));
        BlockSelectionSetting loaded = new BlockSelectionSetting("Selected blocks");
        loaded.deserialize(selection.serialize());
        assertTrue(loaded.contains("minecraft:diamond_ore"));
        assertTrue(loaded.contains("minecraft:spawner"));
        assertTrue(loaded.removeLast());
        assertFalse(loaded.contains("minecraft:spawner"));
    }
}
