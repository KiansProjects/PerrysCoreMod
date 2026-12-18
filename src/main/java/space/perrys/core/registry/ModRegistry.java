package space.perrys.core.registry;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Registers the content of one mod in its namespace.
 *
 * <pre>{@code
 *
 * public static final ModRegistry REGISTRY = new ModRegistry("my_mod", CreativeModeTabs.TOOLS_AND_UTILITIES);
 *
 * public static final Item WRENCH = REGISTRY.item("wrench", Item::new, p -> p.stacksTo(1));
 * public static final MyBlock MY_BLOCK = REGISTRY.block("my_block", MyBlock::new)
 *         .properties(p -> p.strength(1.5f))
 *         .creativeTab(CreativeModeTabs.FUNCTIONAL_BLOCKS)
 *         .register();
 * }</pre>
 */
public final class ModRegistry {

    private final String modId;
    private final ResourceKey<CreativeModeTab> itemTab;

    /**
     * @param modId
     *     the namespace of everything registered here
     * @param itemTab
     *     the creative mode tab that {@link #item} adds items to
     */
    public ModRegistry(String modId, ResourceKey<CreativeModeTab> itemTab) {
        this.modId = Objects.requireNonNull(modId, "modId");
        this.itemTab = Objects.requireNonNull(itemTab, "itemTab");
    }

    public String modId() {
        return modId;
    }

    /**
     * An identifier in the mod namespace.
     */
    public Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(modId, path);
    }

    /**
     * Registers an item and adds it to the item tab.
     */
    public <I extends Item> I item(String name, Function<Item.Properties, I> factory,
            UnaryOperator<Item.Properties> properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        I item = Registry.register(BuiltInRegistries.ITEM, key,
                factory.apply(properties.apply(new Item.Properties().setId(key))));
        CreativeModeTabEvents.modifyOutputEvent(itemTab).register(output -> output.accept(item));
        return item;
    }

    /**
     * Registers an item with default properties and adds it to the item tab.
     */
    public <I extends Item> I item(String name, Function<Item.Properties, I> factory) {
        return item(name, factory, UnaryOperator.identity());
    }

    /**
     * Starts a builder for a block and, by default, its block item.
     */
    public <B extends Block> BlockBuilder<B> block(String name, Function<BlockBehaviour.Properties, B> factory) {
        return new BlockBuilder<>(id(name), Objects.requireNonNull(factory, "factory"));
    }

    /**
     * Registers a data component type, e.g. {@code dataComponent("drive", b -> b.persistent(CODEC)
     * .networkSynchronized(STREAM_CODEC))}.
     */
    public <T> DataComponentType<T> dataComponent(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return register(BuiltInRegistries.DATA_COMPONENT_TYPE, name, builder.apply(DataComponentType.builder())
                .build());
    }

    /**
     * Registers anything else (block entity types, menus, recipe serializers, ...).
     */
    public <T, V extends T> V register(Registry<T> registry, String name, V value) {
        return Registry.register(registry, id(name), value);
    }
}
