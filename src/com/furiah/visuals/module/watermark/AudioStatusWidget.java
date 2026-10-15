/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.watermark.audio.AudioBridge;
import com.furiah.visuals.module.watermark.audio.MediaState;
import com.furiah.visuals.render.ColorUtil;
import java.util.List;

final class AudioStatusWidget
extends Widget {
    private final WaterMarkModule wm;

    AudioStatusWidget(WaterMarkModule wm) {
        this.wm = wm;
    }

    @Override
    public float height() {
        return 44.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        int light;
        String status;
        boolean shown;
        AudioBridge audio = this.wm.audio();
        boolean bl = shown = this.wm.isEnabled() && this.wm.isShown(this.wm.audioItem);
        if (AudioBridge.MAC) {
            status = "Not available on macOS";
            light = Theme.DANGER;
        } else if (!shown) {
            status = "Off: turn on Audio in Modules above";
            light = Theme.TEXT_MUTED;
        } else if (audio.unavailable() != null) {
            status = "Unavailable: " + audio.unavailable();
            light = Theme.DANGER;
        } else if (audio.isRunning()) {
            MediaState m = audio.media();
            status = m.active ? (m.isPlaying() ? "Playing" : "Paused") + " in " + m.app : "Running, nothing is playing";
            light = -12723068;
        } else {
            status = audio.status();
            light = -19129;
        }
        Ui.textMiddle("Status", this.x, this.y + 11.0f, 10.0f, Theme.TEXT, false);
        float lx = this.x + Ui.width("Status", 10.0f) + 12.0f;
        Ui.glow(lx + 3.0f, this.y + 11.0f, 16.0f, ColorUtil.withAlpha(light, 0.5f));
        Ui.circle(lx + 3.0f, this.y + 11.0f, 3.0f, light);
        Ui.textMiddle(Ui.ellipsize(status, 9.0f, this.x + this.w - lx - 12.0f, false), lx + 11.0f, this.y + 11.0f, 9.0f, Theme.TEXT_DIM, false);
        String how = AudioBridge.LINUX ? "Linux: players through playerctl; the visualizer is animated." : (AudioBridge.WINDOWS ? (!AudioBridge.included() ? "This build has no audio helper: build it with native/audio-helper/build.cmd (see the README)." : (audio.isRunning() && !audio.processLoopback() && this.wm.listen.get() != WaterMarkModule.Listen.ALL ? "This Windows can't leave single apps out of the sound: the visualizer is animated unless it listens to all audio." : (audio.isRunning() && this.wm.audioVisualizer.get() ? (audio.listeningAll() ? "The visualizer hears everything your speakers play." : (audio.listening().isEmpty() ? "The visualizer hears nothing right now (no other app is making sound)." : "The visualizer hears: " + this.names(audio.listening()))) : "Windows media controls, and a helper that measures the sound (nothing leaves this computer)."))) : "Needs Windows 10 or Linux.");
        Ui.text(Ui.ellipsize(how, 8.0f, this.w, false), this.x, this.y + 26.0f, 8.0f, Theme.TEXT_MUTED);
    }

    private String names(List<String> exes) {
        StringBuilder sb = new StringBuilder();
        for (String exe : exes) {
            String name = exe.endsWith(".exe") ? exe.substring(0, exe.length() - 4) : exe;
            for (AudioBridge.App app : this.wm.audio().apps()) {
                if (!app.exe.equalsIgnoreCase(exe)) continue;
                name = app.name;
            }
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(name);
        }
        return sb.toString();
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        return AudioBridge.WINDOWS ? "furiah-audio.exe runs only while the Audio module is shown, and ends with the game" : "Shows what plays on your computer";
    }
}

