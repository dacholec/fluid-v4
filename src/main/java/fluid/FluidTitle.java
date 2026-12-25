package fluid;

import com.mojang.realmsclient.RealmsMainScreen;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class FluidTitle extends Screen {
    private static final String[] NAMES = {"SINGLEPLAYER", "MULTIPLAYER", "REALMS", "OPTIONS", "QUIT GAME"};
    private static boolean introDone;
    private final float[] hover = new float[5];
    private long start = System.currentTimeMillis(), last = start;

    public FluidTitle() { super(Component.literal("Fluid")); }

    @Override
    public void added() {
        if (introDone) start = System.currentTimeMillis();
    }

    private static float ease(float t) {
        t = Math.max(0, Math.min(1, t));
        return 1 - (1 - t) * (1 - t) * (1 - t);
    }

    private boolean intro() { return !introDone && Fluid.on[21] && System.currentTimeMillis() - start < 2500; }

    private void big(GuiGraphics g, String s, float cx, float cy, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().scale(scale, scale);
        g.drawCenteredString(font, s, 0, -4, color);
        g.pose().popMatrix();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fillGradient(0, 0, width, height, 0xFF1D4E7A, Cfg.flag(8) ? 0xFF8CCBEA : 0xFF1D4E7A);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        long now = System.currentTimeMillis();
        float dt = Math.min(0.1f, (now - last) / 1000f);
        last = now;
        boolean in = intro();
        if (!in && !introDone) { introDone = true; start = now; }
        float time = (now - start) / 1000f;

        for (int i = 0; i < Cfg.drops(); i++) {
            int x = (i * 97 + 31) % Math.max(1, width);
            int len = 4 + i % 4 * 2;
            int y = (int) ((now / 1000.0 * (30 + i % 5 * 18) + i * 53) % (height + 30)) - 15;
            g.fill(x, y, x + 1, y + len, Cfg.tint(0x30));
            g.fill(x - 1, y + len, x + 2, y + len + 3, Cfg.tint(0x60));
        }

        int dr = 13;
        Drop.draw(g, width / 2 - font.width("F L U I D") * 2 - dr - 10, (int) ((in ? height / 2f : height * 0.22f) - dr * 1.8f + Math.sin(now / 600.0) * 3), dr);
        float a = ease(in ? time / 1.2f : 1);
        int alpha = Math.max(8, (int) (a * 255)) << 24;
        float ly = in ? height / 2f : height * 0.22f;
        big(g, "F L U I D", width / 2f + 1, ly + 1, 4f, (alpha >>> 26 << 24) | (Cfg.accent() & 0xFFFFFF));
        big(g, "F L U I D", width / 2f, ly, 4f, alpha | 0xE8E0FF);

        if (!in) for (int i = 0; i < 5; i++) {
            float e = ease((time * Cfg.speed() - i * 0.08f) / 0.6f);
            int y = by(i) + (int) ((1 - e) * 30);
            boolean over = over(mx, my, i);
            hover[i] += ((over ? 1 : 0) - hover[i]) * (1 - (float) Math.exp(-dt * 12));
            int grow = Math.round(hover[i] * 4);
            MenuScreen.round(g, width / 2 - 80 - grow, y, 160 + grow * 2, 22, ((int) (28 + hover[i] * 60) << 24) | (Cfg.accent() & 0xFFFFFF));
            if (e > 0.1f) g.drawCenteredString(font, NAMES[i], width / 2, y + 7, ((int) (e * 255) << 24) | 0xFFFFFF);
        }
        g.drawString(font, "Minecraft " + SharedConstants.getCurrentVersion().name() + "  •  Fluid 2.0", 8, height - 14, 0x90FFFFFF);
        g.drawString(font, "daszekk!", width - font.width("daszekk!") - 8, height - 14, 0x80C8B8FF);
    }

    private int by(int i) { return (int) (height * 0.38f) + i * 26; }

    private boolean over(double mx, double my, int i) {
        return Math.abs(mx - width / 2.0) < 80 && my >= by(i) && my < by(i) + 22;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        if (intro()) { introDone = true; start = System.currentTimeMillis(); return true; }
        for (int i = 0; i < 5; i++) {
            if (!over(e.x(), e.y(), i)) continue;
            switch (i) {
                case 0 -> minecraft.setScreen(new SelectWorldScreen(this));
                case 1 -> minecraft.setScreen(new JoinMultiplayerScreen(this));
                case 2 -> minecraft.setScreen(new RealmsMainScreen(this));
                case 3 -> minecraft.setScreen(new OptionsScreen(this, minecraft.options));
                default -> minecraft.stop();
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
