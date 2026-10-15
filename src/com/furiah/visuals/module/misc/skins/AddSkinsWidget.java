/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.misc.skins;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.misc.skins.SkinFiles;
import com.furiah.visuals.module.misc.skins.SkinLibrary;
import com.furiah.visuals.module.misc.skins.Skins;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.List;

final class AddSkinsWidget
extends Widget {
    private static final float MESSAGE_SIZE = 8.2f;
    private static final float MESSAGE_LINE = 11.0f;
    private static final int MESSAGE_LINES = 3;
    private final Skins skins;
    private final Pill upload = new Pill();
    private final Pill folder = new Pill();
    private final Pill reload = new Pill();
    private boolean refreshed;

    AddSkinsWidget(Skins skins) {
        this.skins = skins;
    }

    private List<String> lines(String message) {
        ArrayList<String> lines = new ArrayList<String>();
        if (message == null) {
            return lines;
        }
        StringBuilder line = new StringBuilder();
        String[] words = message.split(" ");
        for (int i = 0; i < words.length; ++i) {
            String next;
            String string = next = line.length() == 0 ? words[i] : line + " " + words[i];
            if (Ui.width(next, 8.2f) > this.w && line.length() > 0) {
                lines.add(line.toString());
                line.setLength(0);
                line.append(words[i]);
                if (lines.size() != 2) continue;
                for (int j = i + 1; j < words.length; ++j) {
                    line.append(' ').append(words[j]);
                }
                break;
            }
            line.setLength(0);
            line.append(next);
        }
        if (line.length() > 0) {
            lines.add(Ui.ellipsize(line.toString(), 8.2f, this.w, false));
        }
        return lines;
    }

    @Override
    public float height() {
        String m = this.skins.library().message();
        return 26.0f + (m == null ? 0.0f : (float)this.lines(m).size() * 11.0f + 3.0f);
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        SkinLibrary lib = this.skins.library();
        if (!this.refreshed) {
            this.refreshed = true;
            lib.refresh();
        }
        String up = SkinFiles.isPicking() ? "Picking\u2026" : "Upload PNG\u2026";
        float bx = this.x;
        bx += this.upload.layout(bx, this.y, up) + 6.0f;
        bx += this.folder.layout(bx, this.y, "Open folder") + 6.0f;
        this.reload.layout(bx, this.y, "Reload");
        this.upload.draw(up, mx, my, dt, accent, true, !SkinFiles.isPicking());
        this.folder.draw("Open folder", mx, my, dt, accent, false, true);
        this.reload.draw("Reload", mx, my, dt, accent, false, true);
        String m = lib.message();
        if (m != null) {
            List<String> ls = this.lines(m);
            int color = lib.messageIsError() ? Theme.DANGER : accent;
            for (int i = 0; i < ls.size(); ++i) {
                Ui.text(ls.get(i), this.x, this.y + 26.0f + (float)i * 11.0f, 8.2f, color);
            }
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my)) {
            return false;
        }
        if (button != 0) {
            return true;
        }
        SkinLibrary lib = this.skins.library();
        if (this.upload.contains(mx, my) && !SkinFiles.isPicking()) {
            ModSounds.gui(Sfx.CLICK);
            SkinFiles.pick(lib);
        } else if (this.folder.contains(mx, my)) {
            ModSounds.gui(Sfx.CLICK);
            SkinFiles.openFolder(lib.getDir());
        } else if (this.reload.contains(mx, my)) {
            ModSounds.gui(Sfx.CLICK);
            lib.refresh();
            lib.say("Looked at the skins folder again.", false);
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (this.upload.contains(mx, my)) {
            return "Pick PNG skins: 64\u00d764, 64\u00d732 (old skins), or HD up to 1024\u00d71024, 8 MB at most. They are checked, then copied into the skins folder";
        }
        if (this.folder.contains(mx, my)) {
            return "config/furiahsvisuals/skins: drop PNG skins there, then press Reload";
        }
        if (this.reload.contains(mx, my)) {
            return "Looks at the skins folder again";
        }
        return null;
    }
}

