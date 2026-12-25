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
    private static final String[] ICONS = {"▦", "▣", "☺", "◉", "✉"};
    private static int cat = 0;
    private final List<Mod> mods = new ArrayList<>();
    private final long opened = System.currentTimeMillis();
    private double scroll, target;
    private String query = "";
    private int x, y, w, h;
    private static final int SIDE = 108, ROW = 28;
    private static final String DESCS = "Licznik FPS=Klatki na sekundę;Koordynaty=Pozycja XYZ;Kierunek=Strona świata;Zegar=Aktualna godzina;Ping=Opóźnienie serwera;CPS=Kliknięcia na sekundę;Klawisze WASD=Wciśnięte klawisze;Trwałość przedmiotu=Stan narzędzia;Trwałość zbroi=Stan pancerza;Pamięć RAM=Zużycie pamięci;Spotify=Aktualny utwór;Dzień gry=Numer dnia;Prędkość=Bloki na sekundę;Poziom światła=Jasność w miejscu;Auto sprint=Biegnij bez klawisza;Zoom (C)=Przybliżenie pod C;Cień tekstu=Cień napisów HUD;Tło HUD=Tło pod napisami;Tęczowy kolor=Zmienne kolory;Dynamic Island=Wyspa u góry;Intro=Animacja startowa;Czas sesji=Jak długo grasz;Totemy=Liczba totemów;Strzały=Liczba strzał;Kropka celownika=Punkt na środku";

    private static String desc(String name) {
        for (String d : DESCS.split(";")) if (d.startsWith(name + "=")) return d.substring(name.length() + 1);
        return "Ustawienie gry";
    }

    public MenuScreen() {
        super(Component.literal("fluid"));
        Options o = Minecraft.getInstance().options;
        String[] own = "Licznik FPS,Koordynaty,Kierunek,Zegar,Ping,CPS,Klawisze WASD,Trwałość przedmiotu,Trwałość zbroi,Pamięć RAM,Spotify,Dzień gry,Prędkość,Poziom światła,Auto sprint,Zoom (C),Cień tekstu,Tło HUD,Tęczowy kolor,(róg HUD w Wygląd),Dynamic Island,Intro,Czas sesji,Totemy,Strzały,Kropka celownika".split(",");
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
        String q = query.toLowerCase();
        return mods.stream().filter(m -> (cat == 0 || m.cat.equals(CATS[cat])) && m.name.toLowerCase().contains(q)).toList();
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
        w = Math.min(440, width - 16);
        h = Math.min(260, height - 16);
        x = (width - w) / 2;
        y = (height - h) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        float t = Math.min(1f, (System.currentTimeMillis() - opened) * Cfg.speed() / 450f);
        float ease = 1 - (float) Math.pow(1 - t, 5);
        scroll += (target - scroll) * Math.min(1f, delta * 0.45f);
        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 2f);
        g.pose().scale(0.92f + 0.08f * ease, 0.92f + 0.08f * ease);
        g.pose().translate(-width / 2f, -height / 2f);

        round(g, x, y, w, h, 0xF014151C);
        Drop.draw(g, x + 18, y + 9, 6);
        g.drawString(font, "fluid", x + 30, y + 11, 0xFFFFFFFF);
        g.drawString(font, "wersja 2.5", x + 30, y + 21, 0xFF6F7385);
        g.fill(x + SIDE, y + 8, x + SIDE + 1, y + h - 8, 0x18FFFFFF);
        g.drawString(font, "FUNKCJE", x + 10, y + 38, 0xFF6F7385);
        for (int i = 0; i < CATS.length; i++) item(g, mx, my, y + 50 + i * 19, ICONS[i] + "  " + CATS[i], i == cat);
        item(g, mx, my, y + 149, "⚙  Wygląd", false);

        int sy = y + h - 48;
        round(g, x + 6, sy, SIDE - 12, 42, Cfg.tint(0x28));
        g.enableScissor(x + 11, sy, x + SIDE - 11, sy + 20);
        String song = Spotify.song;
        int off = Math.max(0, font.width(song) - (SIDE - 22));
        int move = off == 0 ? 0 : (int) Math.min(off, Math.max(0, (System.currentTimeMillis() / 40) % (off + 60) - 30));
        g.drawString(font, song, x + 11 - move, sy + 7, 0xFFFFFFFF);
        g.disableScissor();
        String[] btn = {"⏮", "⏯", "⏭"};
        for (int i = 0; i < 3; i++) g.drawCenteredString(font, btn[i], x + 26 + i * 28, sy + 26,
            in(mx, my, x + 14 + i * 28, sy + 22, 24, 16) ? Cfg.accent() : 0xFFFFFFFF);

        int gx = x + SIDE + 10, cw = (w - SIDE - 26) / 2;
        g.drawString(font, CATS[cat], gx, y + 12, 0xFFFFFFFF);
        g.drawString(font, query.isEmpty() ? "Pisz, aby szukać ⌕" : query + "_", x + w - 110, y + 12, 0xFF6F7385);
        g.fill(gx, y + 28, x + w - 10, y + 29, 0x18FFFFFF);
        List<Mod> list = shown();
        g.enableScissor(gx, y + 32, x + w - 6, y + h - 8);
        for (int i = 0; i < list.size(); i++) {
            Mod m = list.get(i);
            int cx = gx + i % 2 * (cw + 6), cy = y + 32 + i / 2 * ROW - (int) scroll;
            if (in(mx, my, cx, cy, cw, ROW - 2)) round(g, cx, cy, cw, ROW - 2, 0x14FFFFFF);
            g.drawString(font, m.name, cx + 5, cy + 4, m.on() ? Cfg.accent() : 0xFFE8E9F0);
            g.drawString(font, desc(m.name), cx + 5, cy + 15, 0xFF6F7385);
            round(g, cx + cw - 9, cy + 6, 5, 5, m.on() ? Cfg.accent() : 0x30FFFFFF);
            g.fill(cx + 5, cy + ROW - 2, cx + cw - 5, cy + ROW - 1, 0x10FFFFFF);
        }
        g.disableScissor();
        g.pose().popMatrix();
    }

    private void item(GuiGraphics g, int mx, int my, int iy, String text, boolean active) {
        if (active) round(g, x + 6, iy, SIDE - 12, 17, Cfg.tint(0xB0));
        else if (in(mx, my, x + 6, iy, SIDE - 12, 17)) round(g, x + 6, iy, SIDE - 12, 17, 0x18FFFFFF);
        g.drawString(font, text, x + 13, iy + 5, active ? 0xFFFFFFFF : 0xFFC4C6D2);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        double mx = e.x(), my = e.y();
        for (int i = 0; i < CATS.length; i++)
            if (in(mx, my, x + 6, y + 50 + i * 19, SIDE - 12, 17)) { cat = i; scroll = target = 0; return true; }
        if (in(mx, my, x + 6, y + 149, SIDE - 12, 17)) { minecraft.setScreen(new LookScreen(this)); return true; }
        int[] keys = {0xB1, 0xB3, 0xB0};
        for (int i = 0; i < 3; i++)
            if (in(mx, my, x + 14 + i * 28, y + h - 26, 24, 16)) { Spotify.key(keys[i]); return true; }
        List<Mod> list = shown();
        int gx = x + SIDE + 10, cw = (w - SIDE - 26) / 2;
        for (int i = 0; i < list.size(); i++) {
            Mod m = list.get(i);
            if (in(mx, my, gx, y + 32, w - SIDE - 16, h - 40) && in(mx, my, gx + i % 2 * (cw + 6), y + 32 + i / 2 * ROW - (int) scroll, cw, ROW - 2)) {
                if (m.van == null) { Fluid.on[m.own] = !Fluid.on[m.own]; Fluid.save(); }
                else { m.van.set(!m.van.get()); Minecraft.getInstance().options.save(); }
                return true;
            }
        }
        return super.mouseClicked(e, dbl);
    }

    @Override
    public boolean charTyped(net.minecraft.client.input.CharacterEvent e) {
        if (query.length() < 16) query += e.codepointAsString();
        scroll = target = 0;
        return true;
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent e) {
        if (e.key() == 259 && !query.isEmpty()) { query = query.substring(0, query.length() - 1); return true; }
        return super.keyPressed(e);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int max = Math.max(0, (shown().size() + 1) / 2 * ROW - (h - 40));
        target = Math.max(0, Math.min(max, target - sy * ROW));
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
