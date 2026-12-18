package space.perrys.core.gametest;

import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import space.perrys.core.registry.ModRegistry;

/**
 * Content registered through a {@link ModRegistry}, as a mod would.
 */
public class TestContent implements ModInitializer {

    public static final ModRegistry REGISTRY = new ModRegistry("perryscore_test", CreativeModeTabs.INGREDIENTS);

    public static final Item WIDGET = REGISTRY.item("widget", Item::new, p -> p.stacksTo(4));
    public static final Block BLOCK = REGISTRY.block("block", Block::new)
            .properties(p -> p.strength(1.0f))
            .creativeTab(CreativeModeTabs.BUILDING_BLOCKS)
            .register();
    public static final Block HIDDEN_BLOCK = REGISTRY.block("hidden_block", Block::new).noItem().register();
    public static final DataComponentType<Integer> COUNTER = REGISTRY.dataComponent("counter",
            b -> b.persistent(Codec.INT));
    public static final MenuType<ChestMenu> MENU = REGISTRY.register(BuiltInRegistries.MENU, "menu",
            new MenuType<>(ChestMenu::oneRow, FeatureFlags.VANILLA_SET));

    @Override
    public void onInitialize() { }
}
