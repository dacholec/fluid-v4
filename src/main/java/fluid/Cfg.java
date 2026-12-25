package fluid;

import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class Cfg {
    public static final String[] NAMES = {"Motyw / akcent", "Krycie paneli", "Róg HUD", "Rozmiar HUD", "Jakość efektów",
        "Krople", "Animacje", "Tempo animacji", "Gradient tła", "Wyspa: koordynaty", "Wyspa: biom", "Wyspa: Spotify", "Wyspa: powiadomienia"};
    private static final String[][] LABELS = {
        {"Lawenda", "Ocean", "Mięta", "Róż", "Bursztyn", "Czerwień", "Błękit", "Biel", "Własny"}, {"40%", "60%", "75%", "90%", "100%"},
        {"lewy górny", "prawy górny", "lewy dolny", "prawy dolny"}, {"75%", "100%", "125%", "150%"}, {"Low", "Medium", "High", "Custom"},
        {"0", "18", "36", "72"}, {"wył", "wł"}, {"szybkie", "normalne", "wolne"}, {"wył", "wł"},
        {"wył", "wł"}, {"wył", "wł"}, {"wył", "wł"}, {"wył", "wł"}};
    private static final int[] DEF = {1, 3, 0, 1, 2, 2, 1, 1, 1, 1, 1, 1, 1};
    private static final int[] COLORS = {0xB79CFF, 0x7FD4FF, 0x6EE7B7, 0xFF8FC7, 0xFFC15A, 0xFF6B6B, 0x7C9CFF, 0xF2F2F7};
    public static int custom = 0x8866FF;
    public static final int[] v = DEF.clone();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fluid-look2.txt");

    static String label(int i) { return LABELS[i][v[i]]; }
    static boolean flag(int i) { return v[i] == 1; }
    static int accent() { return 0xFF000000 | rgb(); }
    static int tint(int alpha) { return alpha << 24 | rgb(); }
    static int rgb() { return v[0] == 8 ? custom : COLORS[v[0]]; }
    static int panel(int rgb) { return new int[]{102, 153, 191, 230, 255}[v[1]] << 24 | rgb; }
    static float scale() { return 0.75f + v[3] * 0.25f; }
    static int drops() { return new int[]{0, 18, 36, 72}[v[5]]; }
    /** Mnożnik czasu animacji; bardzo duży = natychmiast. */
    static float speed() { return v[6] == 0 ? 1000f : new float[]{1.6f, 1f, 0.6f}[v[7]]; }

    static void cycle(int i, int step) {
        v[i] = Math.floorMod(v[i] + step, LABELS[i].length);
        if (i == 4 && v[4] < 3) { v[5] = v[4] + 1 - (v[4] == 0 ? 1 : 0); v[6] = v[4] == 0 ? 0 : 1; v[8] = v[4] == 0 ? 0 : 1; }
        if (i >= 5 && i <= 8) v[4] = 3;
        save();
    }

    static void reset() { System.arraycopy(DEF, 0, v, 0, v.length); save(); }

    static void save() {
        StringBuilder b = new StringBuilder();
        for (int n : v) b.append(n);
        b.append(':').append(custom);
        try { Files.writeString(FILE, b); } catch (java.io.IOException ignored) {}
    }

    static void load() {
        try {
            String[] parts = Files.readString(FILE).split(":");
            String s = parts[0];
            if (parts.length > 1) custom = Integer.parseInt(parts[1].trim()) & 0xFFFFFF;
            for (int i = 0; i < Math.min(s.length(), v.length); i++) v[i] = Math.floorMod(s.charAt(i) - '0', LABELS[i].length);
        } catch (java.io.IOException | NumberFormatException ignored) {}
    }
}
