package space.perrys.core.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Fluent builder that registers a block and, by default, a matching {@link BlockItem}. Started by
 * {@link ModRegistry#block}.
 *
 * @param <B>
 *     the block type
 */
public final class BlockBuilder<B extends Block> {

    private final Identifier id;
    private final Function<BlockBehaviour.Properties, B> factory;
    private final List<ResourceKey<CreativeModeTab>> creativeTabs = new ArrayList<>();
    private BlockBehaviour.Properties blockProperties = BlockBehaviour.Properties.of();
    private UnaryOperator<Item.Properties> itemProperties = UnaryOperator.identity();
    private boolean withItem = true;

    BlockBuilder(Identifier id, Function<BlockBehaviour.Properties, B> factory) {
        this.id = id;
        this.factory = factory;
    }

    /**
     * Uses a full copy of another block's properties as the starting point.
     */
    public BlockBuilder<B> copyOf(Block block) {
        this.blockProperties = BlockBehaviour.Properties.ofFullCopy(block);
        return this;
    }

    /**
     * Modifies the block properties.
     */
    public BlockBuilder<B> properties(UnaryOperator<BlockBehaviour.Properties> modifier) {
        this.blockProperties = modifier.apply(blockProperties);
        return this;
    }

    /**
     * Modifies the properties of the block item. Implies that an item is registered.
     */
    public BlockBuilder<B> item(UnaryOperator<Item.Properties> modifier) {
        this.withItem = true;
        this.itemProperties = modifier;
        return this;
    }

    /**
     * Registers the block without a block item.
     */
    public BlockBuilder<B> noItem() {
        this.withItem = false;
        return this;
    }

    /**
     * Adds the block item to the given creative mode tab.
     */
    public BlockBuilder<B> creativeTab(ResourceKey<CreativeModeTab> tab) {
        creativeTabs.add(tab);
        return this;
    }

    /**
     * Registers the block (and its item) and returns the block.
     */
    public B register() {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        B block = Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(blockProperties.setId(blockKey)));

        if (withItem) {
            ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
            Item.Properties properties = itemProperties.apply(new Item.Properties().setId(itemKey)
                    .useBlockDescriptionPrefix());
            BlockItem item = Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, properties));

            for (ResourceKey<CreativeModeTab> tab : creativeTabs) {
                CreativeModeTabEvents.modifyOutputEvent(tab).register(output -> output.accept(item));
            }
        } else if (!creativeTabs.isEmpty()) {
            throw new IllegalStateException("Block " + id + " has creative tabs but no item");
        }

        return block;
    }
}
