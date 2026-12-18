package space.perrys.core.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/**
 * Screenshots for a mod's wiki, taken by its client game tests. They are only taken by
 * {@code ./gradlew wikiScreenshots}, which sets {@value #PROPERTY} and copies the screenshots named
 * {@code wiki_*} to {@code wiki/}.
 */
public final class WikiScreenshots {

    /** The system property that turns the wiki screenshots on. */
    public static final String PROPERTY = "perrys.wikiScreenshots";

    private WikiScreenshots() { }

    /**
     * Whether this run takes the wiki screenshots.
     */
    public static boolean enabled() {
        return Boolean.getBoolean(PROPERTY);
    }

    /**
     * Takes a screenshot without HUD and toasts.
     */
    public static void shot(ClientGameTestContext context, String name) {
        shot(context, name, false);
    }

    /**
     * Takes a screenshot without toasts, with the HUD only if asked (for overlay messages). The HUD stays as it is
     * set here.
     */
    public static void shot(ClientGameTestContext context, String name, boolean hud) {
        boolean worldShot = context.computeOnClient(client -> client.gui.screen() == null);
        GameTests.hideHud(context, !hud);
        context.runOnClient(client -> client.gui.toastManager().clear());
        context.waitTicks(worldShot ? 10 : 3);
        context.takeScreenshot("wiki_" + name);
    }
}
