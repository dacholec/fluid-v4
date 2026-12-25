package fluid.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Zakrywa ekran Mojang; litery z prostokątów, bo czcionki jeszcze nie są wczytane. */
@Mixin(LoadingOverlay.class)
public class LoadingMixin {
    private static final String[] FLUID = {
        "11111 10000 10001 11111 11110", "10000 10000 10001 00100 10001", "10000 10000 10001 00100 10001",
        "11110 10000 10001 00100 10001", "10000 10000 10001 00100 10001", "10000 10000 10001 00100 10001",
        "10000 11111 01110 11111 11110"};

    @Inject(method = "render", at = @At("TAIL"))
    private void fluid$cover(GuiGraphics g, int mx, int my, float delta, CallbackInfo ci) {
        int w = g.guiWidth(), h = g.guiHeight();
        long now = System.currentTimeMillis();
        g.fillGradient(0, 0, w, h, 0xFF0B0B14, 0xFF1B1238);
        for (int i = 0; i < 30; i++) {
            int x = (i * 97 + 31) % w;
            int y = (int) ((now / 1000.0 * (30 + i % 5 * 18) + i * 53) % (h + 30)) - 15;
            g.fill(x, y, x + 1, y + 8, 0x309C7BFF);
            g.fill(x - 1, y + 8, x + 2, y + 11, 0x609C7BFF);
        }
        int s = 4, left = w / 2 - 29 * s / 2, top = h / 2 - 7 * s / 2;
        for (int r = 0; r < 7; r++)
            for (int c = 0; c < FLUID[r].length(); c++)
                if (FLUID[r].charAt(c) == '1')
                    g.fill(left + c * s, top + r * s, left + c * s + s, top + r * s + s, 0xFFE8E0FF);
    }
}
