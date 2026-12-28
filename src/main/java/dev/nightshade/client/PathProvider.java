package dev.nightshade.client;

import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Path;

final class PathProvider {
    private PathProvider() { }
    static Path configPath() { return FabricLoader.getInstance().getConfigDir().resolve("nightshade.json"); }
}
