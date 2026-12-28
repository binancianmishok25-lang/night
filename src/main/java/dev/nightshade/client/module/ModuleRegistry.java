package dev.nightshade.client.module;

import dev.nightshade.client.module.movement.SprintModule;
import dev.nightshade.client.module.movement.NoClipModule;
import dev.nightshade.client.module.movement.LongJumpModule;
import dev.nightshade.client.module.movement.FreecamModule;
import dev.nightshade.client.module.player.AutoEatModule;
import dev.nightshade.client.module.player.AutoRespawnModule;
import dev.nightshade.client.module.player.AutoToolModule;
import dev.nightshade.client.module.render.FullbrightModule;
import dev.nightshade.client.module.render.BlockHighlightModule;
import dev.nightshade.client.module.render.ChestEspModule;
import dev.nightshade.client.module.render.EntityEspModule;
import dev.nightshade.client.module.render.ItemEspModule;
import dev.nightshade.client.module.render.PlayerEspModule;
import dev.nightshade.client.module.render.StorageEspModule;
import dev.nightshade.client.module.render.TracersModule;
import dev.nightshade.client.module.render.BreadcrumbsModule;
import dev.nightshade.client.module.render.BlockEspModule;
import dev.nightshade.client.module.render.SpawnerRoomFinderModule;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;

public final class ModuleRegistry {
    private final List<Module> modules = new ArrayList<>();
    public ModuleRegistry() {
        register(new FullbrightModule());
        register(new BlockHighlightModule());
        register(new PlayerEspModule());
        register(new EntityEspModule());
        register(new StorageEspModule());
        register(new ChestEspModule());
        register(new ItemEspModule());
        register(new TracersModule());
        register(new BreadcrumbsModule());
        register(new BlockEspModule());
        register(new SpawnerRoomFinderModule());
        register(new SprintModule());
        register(new NoClipModule());
        register(new LongJumpModule());
        register(new FreecamModule());
        register(new AutoEatModule());
        register(new AutoRespawnModule());
        register(new AutoToolModule());
    }
    private void register(Module module) { modules.add(module); }
    public List<Module> all() { return List.copyOf(modules); }
    public List<Module> in(Category category) { return modules.stream().filter(m -> m.category() == category).toList(); }
    public Optional<Module> find(String name) { return modules.stream().filter(m -> m.name().equalsIgnoreCase(name)).findFirst(); }
    public void tick(Minecraft client) {
        for (Module module : modules) try { module.tick(client); }
        catch (RuntimeException exception) {
            try { module.setEnabled(false, client); } catch (RuntimeException ignored) { }
            NightshadeModules.reportFailure(module, exception);
        }
    }
}
