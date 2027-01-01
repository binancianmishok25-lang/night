package dev.nightshade.client.module;

import net.minecraft.client.Minecraft;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class ModuleLifecycleTest {
    @Test void enableAndDisableRunExactlyOnce() {
        Probe module = new Probe(false);
        module.setEnabled(true, null);
        module.setEnabled(true, null);
        module.tick(null);
        module.setEnabled(false, null);
        module.setEnabled(false, null);
        assertEquals(1, module.enabledCalls);
        assertEquals(1, module.disabledCalls);
        assertEquals(1, module.ticks);
        assertFalse(module.enabled());
    }

    @Test void failedEnableLeavesModuleDisabledAndCallsCleanup() {
        Probe module = new Probe(true);
        assertThrows(IllegalStateException.class, () -> module.setEnabled(true, null));
        assertFalse(module.enabled());
        assertEquals(1, module.disabledCalls);
    }

    private static final class Probe extends Module {
        int enabledCalls, disabledCalls, ticks;
        private final boolean failOnEnable;
        Probe(boolean failOnEnable) {
            super("Probe", "Lifecycle test module", Category.PLAYER, 0);
            this.failOnEnable = failOnEnable;
        }
        @Override protected void onEnable(Minecraft client) {
            enabledCalls++;
            if (failOnEnable) throw new IllegalStateException("expected test error");
        }
        @Override protected void onDisable(Minecraft client) { disabledCalls++; }
        @Override protected void onTick(Minecraft client) { ticks++; }
    }
}
