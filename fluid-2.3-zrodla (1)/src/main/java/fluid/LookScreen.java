package fluid;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class LookScreen extends Screen {
    private final Screen parent;

    public LookScreen(Screen parent) { super(Component.literal("Wygląd")); this.parent = parent; }

    @Override
    protected void init() {
        int step = Math.min(22, (height - 40) / 8);
        opened = System.currentTimeMillis();
        for (int i = 0; i < Cfg.NAMES.length; i++) {
            final int n = i;
            addRenderableWidget(Button.builder(Component.literal(Cfg.NAMES[n] + ": " + Cfg.label(n)), b -> {
                Cfg.cycle(n, 1);
                rebuildWidgets();
            }).bounds(width / 2 - 154 + n % 2 * 156, 12 + n / 2 * step, 152, step - 2).build());
        }
        if (Cfg.v[0] == 8) for (int c = 0; c < 3; c++) addRenderableWidget(new Rgb(width / 2 - 154 + c * 104, 12 + 7 * step, c));
        addRenderableWidget(Button.builder(Component.literal("Domyślne"), b -> { Cfg.reset(); rebuildWidgets(); })
            .bounds(width / 2 - 154, height - 26, 152, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Gotowe"), b -> onClose())
            .bounds(width / 2 + 2, height - 26, 152, 20).build());
    }

    private long opened;

    private static class Rgb extends net.minecraft.client.gui.components.AbstractSliderButton {
        private final int shift;
        private final String name;

        Rgb(int x, int y, int c) {
            super(x, y, 100, 18, Component.empty(), (Cfg.custom >> (16 - c * 8) & 255) / 255.0);
            shift = 16 - c * 8;
            name = new String[]{"R", "G", "B"}[c];
            updateMessage();
        }

        @Override
        protected void updateMessage() { setMessage(Component.literal(name + ": " + (int) (value * 255))); }

        @Override
        protected void applyValue() {
            Cfg.custom = Cfg.custom & ~(255 << shift) | (int) (value * 255) << shift;
            Cfg.save();
        }
    }

    @Override
    public void render(net.minecraft.client.gui.GuiGraphics g, int mx, int my, float delta) {
        float t = Math.min(1f, (System.currentTimeMillis() - opened) * Cfg.speed() / 200f);
        g.pose().pushMatrix();
        g.pose().translate((1 - t) * (1 - t) * 30f, 0f);
        super.render(g, mx, my, delta);
        g.pose().popMatrix();
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }
}
