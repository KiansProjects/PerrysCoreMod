package space.perrys.core.registry;

import net.minecraft.world.item.CreativeModeTabs;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModRegistryTest {

    @Test
    void idsAreInTheModNamespace() {
        ModRegistry registry = new ModRegistry("my_mod", CreativeModeTabs.TOOLS_AND_UTILITIES);
        assertEquals("my_mod", registry.modId());
        assertEquals("my_mod:wrench", registry.id("wrench").toString());
    }

    @Test
    void needsModIdAndTab() {
        assertThrows(NullPointerException.class, () -> new ModRegistry(null, CreativeModeTabs.TOOLS_AND_UTILITIES));
        assertThrows(NullPointerException.class, () -> new ModRegistry("my_mod", null));
    }
}
