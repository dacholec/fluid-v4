package fluid;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import org.lwjgl.glfw.GLFW;

public class Fluid implements ClientModInitializer {
    public static final boolean[] on = new boolean[26];
    private static final java.nio.file.Path CFG = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("fluid.txt");
    private final java.util.ArrayDeque<Long> clicks = new java.util.ArrayDeque<>();
    private boolean mouseWas;

    private static final long STARTED = System.currentTimeMillis();

    static void save() {
        StringBuilder b = new StringBuilder();
        for (boolean v : on) b.append(v ? '1' : '0');
        try { java.nio.file.Files.writeString(CFG, b); } catch (java.io.IOException ignored) {}
    }

    private static void load() {
        for (int i : new int[]{10, 15, 16, 17, 20, 21}) on[i] = true;
        try {
            String s = java.nio.file.Files.readString(CFG);
            for (int i = 0; i < Math.min(s.length(), on.length); i++) on[i] = s.charAt(i) == '1';
        } catch (java.io.IOException ignored) {}
    }

    private boolean shiftWas, zooming;
    private int oldFov;

    private static boolean down(Minecraft mc, int key) {
        return GLFW.glfwGetKey(mc.getWindow().handle(), key) == GLFW.GLFW_PRESS;
    }

    @Override
    public void onInitializeClient() {
        load();
        Cfg.load();
        Spotify.start();
        net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof net.minecraft.client.gui.screens.ChatScreen)
                net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.allowMouseClick(screen)
                    .register((s, e) -> !(on[20] && Island.click(e.x(), e.y())));
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen) mc.setScreen(new FluidTitle());
            boolean shift = down(mc, GLFW.GLFW_KEY_RIGHT_SHIFT);
            if (shift && !shiftWas && mc.screen == null) mc.setScreen(new MenuScreen());
            shiftWas = shift;

            if (on[14] && mc.screen == null && mc.options.keyUp.isDown()) mc.options.keySprint.setDown(true);

            boolean want = on[15] && mc.screen == null && down(mc, GLFW.GLFW_KEY_C);
            if (want && !zooming) { oldFov = mc.options.fov().get(); mc.options.fov().set(30); }
            if (!want && zooming) mc.options.fov().set(oldFov);
            zooming = want;
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("fluid", "hud"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            var p = mc.player;
            if (p == null || mc.screen instanceof MenuScreen) return;
            boolean click = down(mc) ;
            long now = System.currentTimeMillis();
            if (click && !mouseWas) clicks.add(now);
            mouseWas = click;
            while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();

            if (on[20] && !mc.options.hideGui) Island.render(g, mc);
            var l = new java.util.ArrayList<String>();
            if (on[0]) l.add("FPS " + mc.getFps());
            if (on[1]) l.add(String.format("XYZ %.0f %.0f %.0f", p.getX(), p.getY(), p.getZ()));
            if (on[2]) l.add("Kierunek " + p.getDirection().getName());
            if (on[3]) l.add(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
            var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(p.getUUID());
            if (on[4] && info != null) l.add("Ping " + info.getLatency() + " ms");
            if (on[5]) l.add("CPS " + clicks.size());
            if (on[6]) l.add((mc.options.keyUp.isDown() ? "[W]" : " W ") + (mc.options.keyLeft.isDown() ? "[A]" : " A ")
                + (mc.options.keyDown.isDown() ? "[S]" : " S ") + (mc.options.keyRight.isDown() ? "[D]" : " D "));
            var item = p.getMainHandItem();
            if (on[7] && item.isDamageableItem()) l.add("Przedmiot " + (item.getMaxDamage() - item.getDamageValue()));
            if (on[8]) for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                var a = p.getItemBySlot(slot);
                if (a.isDamageableItem()) l.add(a.getHoverName().getString() + " " + (a.getMaxDamage() - a.getDamageValue()));
            }
            Runtime r = Runtime.getRuntime();
            if (on[9]) l.add("RAM " + (r.totalMemory() - r.freeMemory()) / 1048576 + " MB");
            if (on[10]) l.add(Spotify.song);
            if (on[11]) l.add("Dzień " + mc.level.getDayTime() / 24000);
            if (on[12]) l.add(String.format("%.1f bl/s", Math.hypot(p.getX() - p.xo, p.getZ() - p.zo) * 20));
            if (on[13]) l.add("Światło " + mc.level.getMaxLocalRawBrightness(p.blockPosition()));

            if (on[22]) { long m = (now - STARTED) / 60000; l.add("Sesja " + m / 60 + "h " + m % 60 + "min"); }
            if (on[23]) l.add("Totemy " + count(p, net.minecraft.world.item.Items.TOTEM_OF_UNDYING));
            if (on[24]) l.add("Strzały " + count(p, net.minecraft.world.item.Items.ARROW));
            if (on[25] && mc.screen == null) g.fill(g.guiWidth() / 2 - 1, g.guiHeight() / 2 - 1, g.guiWidth() / 2 + 1, g.guiHeight() / 2 + 1, Cfg.accent());

            int color = on[18] ? 0xFF000000 | java.awt.Color.HSBtoRGB(now % 4000 / 4000f, 0.5f, 1f) : 0xFFFFFFFF;
            float sc = Cfg.scale();
            g.pose().pushMatrix();
            g.pose().scale(sc, sc);
            boolean right = Cfg.v[2] % 2 == 1;
            int y = Cfg.v[2] >= 2 ? (int) (g.guiHeight() / sc) - l.size() * 13 - 4 : 6;
            for (String s : l) {
                int w = mc.font.width(s);
                int x = right ? (int) (g.guiWidth() / sc) - w - 6 : 6;
                if (on[17]) g.fill(x - 3, y - 2, x + w + 3, y + 10, 0x70000000);
                g.drawString(mc.font, s, x, y, color, on[16]);
                y += 13;
            }
            g.pose().popMatrix();
        });
    }

    private static int count(net.minecraft.world.entity.player.Player p, net.minecraft.world.item.Item item) {
        int n = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            var s = p.getInventory().getItem(i);
            if (s.is(item)) n += s.getCount();
        }
        return n;
    }

    private static boolean down(Minecraft mc) {
        return GLFW.glfwGetMouseButton(mc.getWindow().handle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
    }
}
