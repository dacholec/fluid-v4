package fluid;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private record Mod(String cat, String name, int own, OptionInstance<Boolean> van) {
        boolean on() { return van == null ? Fluid.on[own] : van.get(); }
    }

    private static final String[] CATS = {"Wszystkie", "HUD", "Gracz", "Widok", "Czat"};
    private static int cat = 0;
    private final List<Mod> mods = new ArrayList<>();
    private final long opened = System.currentTimeMillis();
    private double scroll, target;
    private int x, y, w, h;

    public MenuScreen() {
        super(Component.literal("fluid"));
        Options o = Minecraft.getInstance().options;
        String[] own = "Licznik FPS,Koordynaty,Kierunek,Zegar,Ping,CPS,Klawisze WASD,Trwałość przedmiotu,Trwałość zbroi,Pamięć RAM,Spotify,Dzień gry,Prędkość,Poziom światła,Auto sprint,Zoom (C),Cień tekstu,Tło HUD,Tęczowy kolor,(róg HUD w Wygląd),Dynamic Island,Intro".split(",");
        for (int i = 0; i < own.length; i++) if (i != 19) mods.add(new Mod(i == 14 ? "Gracz" : i == 15 ? "Widok" : "HUD", own[i], i, null));
        add("Gracz", "Auto skok", o.autoJump());
        add("Gracz", "Kucanie przełączane", o.toggleCrouch());
        add("Widok", "Kołysanie widoku", o.bobView());
        add("Widok", "Cienie mobów", o.entityShadows());
        add("Widok", "VSync", o.enableVsync());
        add("Widok", "Bez błysków piorunów", o.hideLightningFlash());
        add("Widok", "Ciemny ekran startowy", o.darkMojangStudiosBackground());
        add("Widok", "Ikona zapisu", o.showAutosaveIndicator());
        add("Widok", "Mniej danych F3", o.reducedDebugInfo());
        add("Czat", "Napisy dźwięków", o.showSubtitles());
        add("Czat", "Kolory czatu", o.chatColors());
        add("Czat", "Linki na czacie", o.chatLinks());
        add("Czat", "Tło tylko czatu", o.backgroundForChatOnly());
    }

    private void add(String c, String n, OptionInstance<Boolean> v) { mods.add(new Mod(c, n, -1, v)); }

    private List<Mod> shown() {
        return mods.stream().filter(m -> cat == 0 || m.cat.equals(CATS[cat])).toList();
    }

    /** Szkło: cień, tafla z zaokrągleniem, jasna krawędź i połysk u góry. */
    static void round(GuiGraphics g, int x, int y, int w, int h, int c) {
        int r = Math.min(9, Math.min(w, h) / 2);
        slice(g, x - 1, y + 1, w + 2, h + 1, r + 1, 0x28000000, 0);
        slice(g, x, y, w, h, r, c, 0x50FFFFFF);
        g.fillGradient(x + r, y + 1, x + w - r, y + Math.max(2, h / 3), 0x22FFFFFF, 0x00FFFFFF);
    }

    private static void slice(GuiGraphics g, int x, int y, int w, int h, int r, int c, int edge) {
        for (int i = 0; i < h; i++) {
            int d = Math.min(i, h - 1 - i), cut = 0;
            if (d < r) cut = (int) Math.round(r - Math.sqrt(r * r - (r - d - 0.5) * (r - d - 0.5)));
            g.fill(x + cut, y + i, x + w - cut, y + i + 1, c);
            if (edge == 0) continue;
            int e = i < h / 2 ? edge : 0x20FFFFFF;
            if (i == 0 || i == h - 1) g.fill(x + cut, y + i, x + w - cut, y + i + 1, e);
            else {
                g.fill(x + cut, y + i, x + cut + 1, y + i + 1, e);
                g.fill(x + w - cut - 1, y + i, x + w - cut, y + i + 1, e);
            }
        }
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    protected void init() {
        w = Math.min(420, width - 20);
        h = Math.min(250, height - 20);
        x = (width - w) / 2;
        y = (height - h) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        float t = Math.min(1f, (System.currentTimeMillis() - opened) * Cfg.speed() / 250f);
        float ease = 1 - (1 - t) * (1 - t) * (1 - t);
        scroll += (target - scroll) * 0.25;
        g.pose().pushMatrix();
        g.pose().translate(0f, (1 - ease) * 40f);

        round(g, x, y, w, h, (Cfg.panel(0) >>> 1 & 0x7F000000) | 0x2A2A3A);
        g.drawString(font, "fluid client", x + 12, y + 12, Cfg.accent());
        for (int i = 0; i < CATS.length; i++) {
            int cy = y + 34 + i * 20;
            if (i == cat) round(g, x + 6, cy, 98, 18, Cfg.tint(0x50));
            else if (in(mx, my, x + 6, cy, 98, 18)) round(g, x + 6, cy, 98, 18, 0x20FFFFFF);
            g.drawString(font, CATS[i], x + 14, cy + 5, 0xFFFFFFFF);
        }

        g.drawString(font, "⚙ Wygląd", x + 14, y + 139, Cfg.accent());

        // karta Spotify
        int sy = y + h - 62;
        round(g, x + 6, sy, 98, 56, Cfg.tint(0x30));
        String song = Spotify.song;
        int off = Math.max(0, font.width(song) - 86);
        int move = off == 0 ? 0 : (int) Math.min(off, Math.max(0, (System.currentTimeMillis() / 40) % (off + 60) - 30));
        g.enableScissor(x + 12, sy, x + 98, sy + 24);
        g.drawString(font, song, x + 12 - move, sy + 8, 0xFFFFFFFF);
        g.disableScissor();
        String[] btn = {"⏮", "⏯", "⏭"};
        for (int i = 0; i < 3; i++) {
            round(g, x + 14 + i * 29, sy + 30, 24, 18, in(mx, my, x + 14 + i * 29, sy + 30, 24, 18) ? Cfg.tint(0x80) : 0x30FFFFFF);
            g.drawCenteredString(font, btn[i], x + 26 + i * 29, sy + 35, 0xFFFFFFFF);
        }

        int gx = x + 112, cw = (w - 124) / 2;
        List<Mod> list = shown();
        g.enableScissor(gx, y + 8, x + w - 6, y + h - 8);
        for (int i = 0; i < list.size(); i++) {
            Mod m = list.get(i);
            int cx = gx + i % 2 * (cw + 6), cy = y + 8 + i / 2 * 34 - (int) scroll;
            round(g, cx, cy, cw, 30, in(mx, my, cx, cy, cw, 30) ? 0x40FFFFFF : 0x18FFFFFF);
            g.drawString(font, m.name, cx + 8, cy + 6, m.on() ? Cfg.accent() : 0xFFFFFFFF);
            g.drawString(font, m.on() ? "włączone" : "wyłączone", cx + 8, cy + 18, 0xFF888899);
        }
        g.disableScissor();
        g.pose().popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        double mx = e.x(), my = e.y();
        for (int i = 0; i < CATS.length; i++)
            if (in(mx, my, x + 6, y + 34 + i * 20, 98, 18)) { cat = i; scroll = target = 0; return true; }
        if (in(mx, my, x + 6, y + 134, 98, 18)) { minecraft.setScreen(new LookScreen(this)); return true; }
        int[] keys = {0xB1, 0xB3, 0xB0};
        for (int i = 0; i < 3; i++)
            if (in(mx, my, x + 14 + i * 29, y + h - 32, 24, 18)) { Spotify.key(keys[i]); return true; }
        List<Mod> list = shown();
        int gx = x + 112, cw = (w - 124) / 2;
        for (int i = 0; i < list.size(); i++) {
            Mod m = list.get(i);
            if (in(mx, my, x, y + 8, w, h - 16) && in(mx, my, gx + i % 2 * (cw + 6), y + 8 + i / 2 * 34 - (int) scroll, cw, 30)) {
                if (m.van == null) { Fluid.on[m.own] = !Fluid.on[m.own]; Fluid.save(); }
                else { m.van.set(!m.van.get()); Minecraft.getInstance().options.save(); }
                return true;
            }
        }
        return super.mouseClicked(e, dbl);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int max = Math.max(0, (shown().size() + 1) / 2 * 34 - (h - 16));
        target = Math.max(0, Math.min(max, target - sy * 34));
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
