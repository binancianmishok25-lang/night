package dev.nightshade.client.config;

import dev.nightshade.client.module.ModuleRegistry;
import dev.nightshade.client.setting.NumberSetting;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

final class ClientConfigProfileTest {
    @TempDir Path temporaryDirectory;

    @Test void profilesCanBeCreatedRenamedAndDeleted() {
        ModuleRegistry registry = new ModuleRegistry();
        ClientConfig config = new ClientConfig(temporaryDirectory.resolve("nightshade.json"));
        config.load(registry, null);
        assertTrue(config.createProfile("survival", registry));
        assertTrue(config.renameProfile("survival", "builder"));
        assertTrue(config.profiles().contains("builder"));
        assertTrue(config.deleteProfile("builder", registry, null));
        assertFalse(config.profiles().contains("builder"));
        assertFalse(config.deleteProfile("default", registry, null));
    }

    @Test void exportedProfileCanBeImportedUnderANewName() {
        ModuleRegistry registry = new ModuleRegistry();
        ClientConfig config = new ClientConfig(temporaryDirectory.resolve("nightshade.json"));
        config.load(registry, null);
        assertTrue(config.createProfile("source", registry));
        Path export = temporaryDirectory.resolve("exports").resolve("source.json");
        assertTrue(config.exportProfile("source", export));
        assertTrue(config.importProfile("copy", export));
        assertTrue(config.profiles().contains("copy"));
        assertFalse(config.importProfile("copy", export));
    }

    @Test void settingValuesSurviveSaveAndReload() {
        ModuleRegistry firstRegistry = new ModuleRegistry();
        NumberSetting setting = (NumberSetting) firstRegistry.find("Player ESP").orElseThrow().settings().getFirst();
        setting.set(144.0);
        ClientConfig first = new ClientConfig(temporaryDirectory.resolve("nightshade.json"));
        first.capture(firstRegistry);
        first.save();

        ModuleRegistry nextRegistry = new ModuleRegistry();
        ClientConfig next = new ClientConfig(temporaryDirectory.resolve("nightshade.json"));
        next.load(nextRegistry, null);
        NumberSetting loaded = (NumberSetting) nextRegistry.find("Player ESP").orElseThrow().settings().getFirst();
        assertEquals(144.0, loaded.get());
    }

    @Test void activeProfileSurvivesRestart() {
        ModuleRegistry registry = new ModuleRegistry();
        Path base = temporaryDirectory.resolve("nightshade.json");
        ClientConfig first = new ClientConfig(base);
        first.load(registry, null);
        assertTrue(first.createProfile("travel", registry));
        assertTrue(first.switchProfile("travel", registry, null));

        ClientConfig afterRestart = new ClientConfig(base);
        assertEquals("travel", afterRestart.activeProfile());
        afterRestart.load(new ModuleRegistry(), null);
    }
}
