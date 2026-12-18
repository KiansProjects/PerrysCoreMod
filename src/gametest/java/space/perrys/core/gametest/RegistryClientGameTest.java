package space.perrys.core.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import static space.perrys.core.gametest.GameTests.check;

/**
 * Content from a {@link space.perrys.core.registry.ModRegistry} is registered, placeable and in its creative tabs;
 * the game test helpers work.
 */
public class RegistryClientGameTest implements FabricClientGameTest {

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            context.waitTicks(20);
            BlockPos origin = GameTests.origin(singleplayer);
            BlockPos pos = origin.offset(2, 0, 0);

            GameTests.step(singleplayer, level -> {
                check(BuiltInRegistries.ITEM.getKey(TestContent.WIDGET).toString().equals("perryscore_test:widget"),
                        "item id");
                check(TestContent.WIDGET.getDefaultMaxStackSize() == 4, "item properties");
                check(BuiltInRegistries.ITEM.getValue(TestContent.REGISTRY.id("block")) instanceof BlockItem item
                        && item.getBlock() == TestContent.BLOCK, "block item");
                check(TestContent.HIDDEN_BLOCK.asItem() == Items.AIR, "noItem() registered an item");
                check(TestContent.REGISTRY.id("counter").equals(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(
                        TestContent.COUNTER)), "data component id");
                check(BuiltInRegistries.MENU.getKey(TestContent.MENU).getPath().equals("menu"), "menu id");

                ItemStack stack = new ItemStack(TestContent.WIDGET);
                stack.set(TestContent.COUNTER, 3);
                check(stack.get(TestContent.COUNTER) == 3, "data component value");

                level.setBlockAndUpdate(pos, TestContent.BLOCK.defaultBlockState());
                check(level.getBlockState(pos).is(TestContent.BLOCK), "block placed");
            });

            GameTests.holdItem(singleplayer, new ItemStack(TestContent.WIDGET));
            GameTests.step(singleplayer, level -> check(GameTests.player(level).getItemInHand(InteractionHand.MAIN_HAND)
                    .is(TestContent.WIDGET), "holdItem"));

            boolean inTabs = context.computeOnClient(client -> {
                CreativeModeTabs.tryRebuildTabContents(client.level.enabledFeatures(), true, client.level
                        .registryAccess());
                return BuiltInRegistries.CREATIVE_MODE_TAB.getValue(CreativeModeTabs.INGREDIENTS).contains(
                        new ItemStack(TestContent.WIDGET))
                        && BuiltInRegistries.CREATIVE_MODE_TAB.getValue(CreativeModeTabs.BUILDING_BLOCKS).contains(
                                new ItemStack(TestContent.BLOCK));
            });
            check(inTabs, "items missing from their creative tabs");

            singleplayer.getServer().runCommand(GameTests.fill(origin.offset(-1, 0, 3), origin.offset(1, 0, 3),
                    "stone"));
            GameTests.step(singleplayer, level -> check(level.getBlockState(origin.offset(1, 0, 3)).is(Blocks.STONE),
                    "fill"));

            // The camera looks from above straight down onto the block.
            GameTests.camera(singleplayer, pos.getX() + 0.5, pos.getY() + 4, pos.getZ() + 0.5, pos.getX() + 0.5,
                    pos.getY() + 0.5, pos.getZ() + 0.5);
            context.waitTicks(5);
            float pitch = context.computeOnClient(client -> client.player.getXRot());
            check(pitch > 89, "camera pitch " + pitch);

            if (WikiScreenshots.enabled()) {
                WikiScreenshots.shot(context, "block");
                GameTests.hideHud(context, false);
            }
        }
    }
}
