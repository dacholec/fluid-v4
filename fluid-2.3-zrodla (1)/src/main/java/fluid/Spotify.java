package fluid;

import java.nio.charset.StandardCharsets;

/** Windows: tytuł okna Spotify to "Wykonawca - Utwór", gdy coś gra. */
public class Spotify {
    public static volatile String song = "Spotify: pauza";

    static void start() {
        Thread t = new Thread(() -> {
            while (true) {
                try {
                    if (Fluid.on[10]) {
                        Process p = new ProcessBuilder("powershell", "-NoProfile", "-Command",
                            "[Console]::OutputEncoding=[Text.Encoding]::UTF8; (Get-Process Spotify -ErrorAction SilentlyContinue | Where-Object MainWindowTitle).MainWindowTitle").start();
                        String s = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
                        song = s.contains(" - ") ? "♪ " + s : "Spotify: pauza";
                    }
                    Thread.sleep(3000);
                } catch (Exception e) { return; }
            }
        });
        t.setDaemon(true);
        t.start();
    }

    /** Klawisze multimedialne: 0xB1 poprzedni, 0xB3 play/pauza, 0xB0 następny. */
    static void key(int vk) {
        try {
            new ProcessBuilder("powershell", "-NoProfile", "-Command",
                "$k=Add-Type -PassThru -Name K -Namespace W -MemberDefinition '[DllImport(\\\"user32.dll\\\")] public static extern void keybd_event(byte a,byte b,int c,int d);'; $k::keybd_event(" + vk + ",0,0,0); $k::keybd_event(" + vk + ",0,2,0)").start();
        } catch (java.io.IOException ignored) {}
    }
}
