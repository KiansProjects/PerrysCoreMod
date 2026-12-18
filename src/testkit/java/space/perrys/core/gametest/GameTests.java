package space.perrys.core.gametest;

import java.util.function.Consumer;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * Helpers for client game tests in a singleplayer world with one player.
 */
public final class GameTests {

    /** How far the eyes of a standing player are above their feet. */
    public static final double EYE_HEIGHT = 1.62;

    private GameTests() { }

    /**
     * Throws an {@link AssertionError} with the message unless the condition holds.
     */
    public static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /**
     * Runs checks in the overworld on the server thread; failures are rethrown on the test thread.
     */
    public static void step(TestSingleplayerContext singleplayer, Consumer<ServerLevel> action) {
        String failure = singleplayer.getServer().computeOnServer(server -> {
            try {
                action.accept(server.overworld());
                return null;
            } catch (AssertionError e) {
                return e.getMessage();
            }
        });
        if (failure != null) {
            throw new AssertionError(failure);
        }
    }

    /**
     * The player on the server (call on the server thread).
     */
    public static ServerPlayer player(ServerLevel level) {
        return level.getServer().getPlayerList().getPlayers().getFirst();
    }

    /**
     * Where the player stands.
     */
    public static BlockPos origin(TestSingleplayerContext singleplayer) {
        return singleplayer.getServer().computeOnServer(server -> player(server.overworld()).blockPosition());
    }

    /**
     * A {@code /fill} command for the box between both corners.
     */
    public static String fill(BlockPos from, BlockPos to, String block) {
        return "fill " + from.getX() + " " + from.getY() + " " + from.getZ() + " " + to.getX() + " " + to.getY() + " "
                + to.getZ() + " minecraft:" + block;
    }

    /**
     * Puts the item into the player's main hand.
     */
    public static void holdItem(TestSingleplayerContext singleplayer, ItemStack stack) {
        step(singleplayer, level -> player(level).setItemInHand(InteractionHand.MAIN_HAND, stack));
    }

    /**
     * Moves the player's feet to the given point and turns them.
     */
    public static void teleport(TestSingleplayerContext singleplayer, double x, double y, double z, float yaw,
            float pitch) {
        step(singleplayer, level -> {
            ServerPlayer player = player(level);
            level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack(),
                    "tp " + player.getScoreboardName() + " " + x + " " + y + " " + z + " " + yaw + " " + pitch);
        });
    }

    /**
     * Puts the player's eyes at the given point, looking at the target.
     */
    public static void camera(TestSingleplayerContext singleplayer, double x, double y, double z, double targetX,
            double targetY, double targetZ) {
        double dx = targetX - x;
        double dy = targetY - y;
        double dz = targetZ - z;
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        teleport(singleplayer, x, y - EYE_HEIGHT, z, yaw, pitch);
    }

    /**
     * Shows or hides the HUD (F1).
     */
    public static void hideHud(ClientGameTestContext context, boolean hidden) {
        if (context.computeOnClient(client -> client.gui.hud.isHidden()) != hidden) {
            context.getInput().pressKey(options -> options.keyToggleGui);
            context.waitTick();
        }
    }
}
