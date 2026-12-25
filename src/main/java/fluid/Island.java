package fluid;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

/** Dynamic Island: teksty odświeżane 4 razy na sekundę, lewy Alt rozwija. */
public class Island {
    private static long last, refreshed;
    private static float width = 60, height = 16;
    static boolean pinned;
    private static int left, right, bottom;
    private static String top = "", more = "";

    static boolean click(double mx, double my) {
        if (mx < left || mx >= right || my < 4 || my >= bottom) return false;
        pinned = !pinned;
        return true;
    }

    static void render(GuiGraphics g, Minecraft mc) {
        var p = mc.player;
        long now = System.currentTimeMillis();
        if (now - refreshed > 250) {
            refreshed = now;
            var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(p.getUUID());
            top = mc.getFps() + " FPS  •  " + (info == null ? "offline" : info.getLatency() + " ms");
            String biome = mc.level.getBiome(p.blockPosition()).unwrapKey().map(k -> k.identifier().getPath()).orElse("?");
            more = (Cfg.flag(9) ? String.format("%.0f %.0f %.0f  ", p.getX(), p.getY(), p.getZ()) : "") + (Cfg.flag(10) ? biome : "");
            var item = p.getMainHandItem();
            if (Cfg.flag(12) && p.getHealth() <= 6) top = "❤ Mało życia!";
            else if (Cfg.flag(12) && item.isDamageableItem() && item.getMaxDamage() - item.getDamageValue() < 20) top = "⚠ Narzędzie zaraz pęknie";
        }
        boolean open = pinned || GLFW.glfwGetKey(mc.getWindow().handle(), GLFW.GLFW_KEY_LEFT_ALT) == GLFW.GLFW_PRESS;
        String song = Fluid.on[10] && Cfg.flag(11) ? Spotify.song : "";
        int wantW = mc.font.width(top) + 34;
        if (open) wantW = Math.max(wantW, Math.max(mc.font.width(more), mc.font.width(song)) + 24);
        float k = 1 - (float) Math.exp(-(now - last) * Cfg.speed() / 70.0);
        last = now;
        width += (wantW - width) * k;
        height += ((open ? (song.isEmpty() ? 30 : 42) : 16) - height) * k;

        int w = Math.round(width), h = Math.round(height), x = (g.guiWidth() - w) / 2;
        MenuScreen.round(g, x, 4, w, h, Cfg.panel(0x0A0A12));
        left = x;
        right = x + w;
        bottom = 4 + h;
        g.enableScissor(x, 4, x + w, 4 + h);
        int cx = g.guiWidth() / 2;
        Drop.draw(g, x + 8, 7, 3);
        g.drawCenteredString(mc.font, top, cx + 4, 8, 0xFFFFFFFF);
        g.drawCenteredString(mc.font, more, cx, 21, Cfg.accent());
        g.drawCenteredString(mc.font, song, cx, 33, 0xFF9DF0B0);
        g.disableScissor();
    }
}
