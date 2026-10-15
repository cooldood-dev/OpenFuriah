/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.module.misc.skins;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.misc.skins.SkinSearch;
import com.furiah.visuals.module.misc.skins.Skins;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.TextSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;

final class SkinSearchWidget
extends Widget {
    private static final float FIELD_H = 20.0f;
    private static final float CHIP_H = 15.0f;
    private static final float GAP = 5.0f;
    private static final String HINT = "A player's name or UUID";
    private final Skins skins;
    private final Pill searchPill = new Pill();
    private final Pill tryPill = new Pill();
    private final Pill savePill = new Pill();
    private String text = "";
    private boolean focused;
    private float caret;
    private float fieldHover;
    private double clock;
    private final float[][] chips = new float[10][3];
    private int chipCount;

    SkinSearchWidget(Skins skins) {
        this.skins = skins;
    }

    private List<String> recent() {
        return this.skins.rememberSearches.get() ? this.skins.library().recent() : Collections.emptyList();
    }

    private float chipsH() {
        return this.recent().isEmpty() ? 0.0f : 20.0f;
    }

    private float answerH() {
        if (this.skins.refused() != null) {
            return 14.0f;
        }
        SkinSearch.Result r = this.skins.result();
        if (r == null) {
            return 0.0f;
        }
        return r.status == SkinSearch.Status.FOUND || r.status == SkinSearch.Status.DEFAULT_SKIN ? SkinSearchWidget.previewH() + 6.0f : 16.0f;
    }

    private static float previewH() {
        return Density.dense() ? 62.0f : (Density.compact() ? 74.0f : 92.0f);
    }

    @Override
    public float height() {
        return 25.0f + this.chipsH() + this.answerH() + 2.0f;
    }

    private float fieldW() {
        return this.w - (Ui.width("Search", 8.8f) + 20.0f) - 6.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        String refused;
        this.clock += (double)dt;
        this.caret += dt;
        float ts = Density.text();
        float fw = this.fieldW();
        float fy = this.y;
        boolean overField = mx >= this.x && mx < this.x + fw && my >= fy && my < fy + 20.0f;
        this.fieldHover = Easing.approach(this.fieldHover, overField || this.focused ? 1.0f : 0.0f, 16.0f, dt);
        Ui.surface(this.x, fy, fw, 20.0f, 10.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.fieldHover));
        if (this.focused) {
            Ui.accentOutline(this.x, fy, fw, 20.0f, 10.0f, 0.9f, accent);
        }
        Ui.registerControl(this.x, fy, fw, 20.0f, "search a player");
        if (this.text.isEmpty() && !this.focused) {
            Ui.textMiddle(HINT, this.x + 10.0f, fy + 10.0f, ts, Theme.TEXT_MUTED, false);
        } else {
            String shown = SkinSearchWidget.tail(this.text, ts, fw - 20.0f);
            Ui.textMiddle(shown, this.x + 10.0f, fy + 10.0f, ts, Theme.TEXT, false);
            if (this.focused && this.caret % 1.0f < 0.55f) {
                Ui.rect(this.x + 10.0f + Ui.width(shown, ts) + 1.0f, fy + 4.0f, 0.8f, 12.0f, Theme.TEXT);
            }
        }
        this.searchPill.layout(this.x + fw + 6.0f, fy, "Search");
        this.searchPill.draw("Search", mx, my, dt, accent, true, !this.text.trim().isEmpty());
        float cy = fy + 20.0f + 5.0f;
        List<String> recent = this.recent();
        this.chipCount = 0;
        if (!recent.isEmpty()) {
            String name;
            float cw;
            float cx = this.x;
            float cs = Density.small();
            Iterator<String> iterator = recent.iterator();
            while (iterator.hasNext() && !(cx + (cw = Ui.width(name = iterator.next(), cs) + 14.0f) > this.x + this.w)) {
                boolean over = mx >= cx && mx < cx + cw && my >= cy && my < cy + 15.0f;
                Ui.surface(cx, cy, cw, 15.0f, 7.5f, over ? Theme.SURFACE_HOVER : Theme.SURFACE);
                Ui.registerControl(cx, cy, cw, 15.0f, "recent " + name);
                Ui.textMiddle(name, cx + 7.0f, cy + 7.5f, cs, over ? Theme.TEXT : Theme.TEXT_DIM, false);
                this.chips[this.chipCount][0] = cx;
                this.chips[this.chipCount][1] = cy;
                this.chips[this.chipCount][2] = cw;
                ++this.chipCount;
                cx += cw + 4.0f;
            }
            cy += 20.0f;
        }
        if ((refused = this.skins.refused()) != null) {
            Ui.text(refused, this.x, cy + 2.0f, Density.small(), Theme.DANGER);
            return;
        }
        SkinSearch.Result r = this.skins.result();
        if (r == null) {
            return;
        }
        switch (r.status) {
            case SEARCHING: {
                int dots = (int)(this.clock * 3.0) % 4;
                Ui.text("Looking up " + r.query + "...".substring(0, dots), this.x, cy + 2.0f, Density.small(), Theme.TEXT_DIM);
                return;
            }
            case FOUND: 
            case DEFAULT_SKIN: {
                this.answer(r, cy, mx, my, dt, accent);
                return;
            }
        }
        Ui.text(Ui.ellipsize(r.message == null ? "" : r.message, Density.small(), this.w, false), this.x, cy + 2.0f, Density.small(), r.status == SkinSearch.Status.NO_PLAYER ? Theme.TEXT_DIM : Theme.DANGER);
    }

    private void answer(SkinSearch.Result r, float ay, float mx, float my, float dt, int accent) {
        int tex;
        float ph = SkinSearchWidget.previewH();
        float pw = Math.round(ph * 0.72f);
        ResourceLocation skin = r.shown();
        int n = tex = skin == null ? -1 : this.skins.previews().drawLive(1, "search|" + r.query + "|" + r.at, skin, r.slim, Math.round(pw * Ui.px), Math.round(ph * Ui.px), this.clock);
        if (tex > 0) {
            Ui.roundedImage(tex, this.x, ay, pw, ph, 7.0f, 0.0f, 1.0f, 1.0f, 0.0f, -1);
        } else {
            Ui.gradientV(this.x, ay, pw, ph, 7.0f, -13881285, -15460836);
        }
        Ui.outline(this.x, ay, pw, ph, 7.0f, 0.8f, 0x24FFFFFF);
        float tx = this.x + pw + 12.0f;
        float tw = this.w - pw - 12.0f;
        float ty = ay + 4.0f;
        float ns = Density.dense() ? 9.6f : 11.0f;
        Ui.textBold(Ui.ellipsize(r.name == null ? r.query : r.name, ns, tw, true), tx, ty, ns, Theme.TEXT);
        String model = (r.slim ? "Slim model" : "Classic model") + (r.status == SkinSearch.Status.FOUND && r.image.hd() ? " \u00b7 HD " + r.image.size + "\u00d7" + r.image.size : "");
        Ui.text(Ui.ellipsize(model, Density.small(), tw, false), tx, ty += ns + 5.0f, Density.small(), Theme.TEXT_DIM);
        ty += Density.small() + 5.0f;
        if (r.status == SkinSearch.Status.DEFAULT_SKIN) {
            Ui.text(Ui.ellipsize(r.message, Density.small(), tw, false), tx, ty, Density.small(), Theme.TEXT_MUTED);
            return;
        }
        boolean wearing = this.skins.tried() == r && this.skins.active();
        String tryLabel = wearing ? "Wearing it" : "Try on";
        float by = ay + ph - 20.0f - 2.0f;
        float tpw = this.tryPill.layout(tx, by, tryLabel);
        this.savePill.layout(tx + tpw + 6.0f, by, "Save");
        this.tryPill.draw(tryLabel, mx, my, dt, accent, !wearing, !wearing);
        this.savePill.draw("Save", mx, my, dt, accent, false, true);
        if (wearing) {
            Ui.text(Ui.ellipsize("Not saved: Save keeps it in your library", Density.small(), tw, false), tx, ty, Density.small(), accent);
        }
    }

    private static String tail(String s, float size, float maxWidth) {
        if (Ui.width(s, size) <= maxWidth) {
            return s;
        }
        for (int i = 1; i < s.length(); ++i) {
            String t = "\u2026" + s.substring(i);
            if (!(Ui.width(t, size) <= maxWidth)) continue;
            return t;
        }
        return "\u2026";
    }

    private void go() {
        if (this.text.trim().isEmpty()) {
            return;
        }
        this.skins.search(this.text);
        ModSounds.gui(this.skins.refused() != null ? Sfx.ERROR : Sfx.CLICK);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my)) {
            this.focused = false;
            return false;
        }
        if (button != 0) {
            return true;
        }
        if (mx >= this.x && mx < this.x + this.fieldW() && my >= this.y && my < this.y + 20.0f) {
            if (!this.focused) {
                ModSounds.gui(Sfx.CLICK);
            }
            this.focused = true;
            this.caret = 0.0f;
            return true;
        }
        this.focused = false;
        if (this.searchPill.contains(mx, my)) {
            this.go();
            return true;
        }
        for (int i = 0; i < this.chipCount; ++i) {
            float[] c = this.chips[i];
            if (!(mx >= c[0]) || !(mx < c[0] + c[2]) || !(my >= c[1]) || !(my < c[1] + 15.0f)) continue;
            List<String> recent = this.recent();
            if (i < recent.size()) {
                this.text = recent.get(i);
                this.go();
            }
            return true;
        }
        SkinSearch.Result r = this.skins.result();
        if (r != null && r.status == SkinSearch.Status.FOUND) {
            if (this.tryPill.contains(mx, my) && this.skins.tried() != r) {
                this.skins.tryOn();
                ModSounds.gui(Sfx.SELECT);
                return true;
            }
            if (this.savePill.contains(mx, my)) {
                this.skins.save(r);
                ModSounds.gui(Sfx.CONFIRM);
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean keyTyped(char c, int key) {
        if (!this.focused) {
            return false;
        }
        this.caret = 0.0f;
        if (key == 1) {
            this.focused = false;
        } else if (key == 28 || key == 156) {
            this.go();
        } else if (key == 14) {
            if (!this.text.isEmpty()) {
                this.text = this.text.substring(0, this.text.length() - 1);
            }
        } else if (GuiScreen.func_175279_e((int)key)) {
            this.text = TextSetting.clean(this.text + GuiScreen.func_146277_j().trim(), 36);
        } else if (GuiScreen.func_175278_g((int)key)) {
            this.text = "";
        } else if (c > ' ' && c != '\u007f' && this.text.length() < 36) {
            this.text = this.text + c;
        }
        ModSounds.key();
        return true;
    }

    @Override
    public boolean isFocused() {
        return this.focused;
    }

    @Override
    public void unfocus() {
        this.focused = false;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        if (mx >= this.x && mx < this.x + this.fieldW() && my >= this.y && my < this.y + 20.0f) {
            return "A username (3-16 letters, digits or underscores) or a UUID; Enter looks it up. Only that is sent, to Mojang";
        }
        if (this.searchPill.contains(mx, my)) {
            return "Looks the player up at Mojang (answers are kept for 10 minutes)";
        }
        SkinSearch.Result r = this.skins.result();
        if (r != null && r.status == SkinSearch.Status.FOUND) {
            if (this.tryPill.contains(mx, my)) {
                return "Wears it now without saving it (until you pick another skin or restart the game)";
            }
            if (this.savePill.contains(mx, my)) {
                return "Keeps it in your library, named after the player";
            }
        }
        for (int i = 0; i < this.chipCount; ++i) {
            float[] c = this.chips[i];
            if (!(mx >= c[0]) || !(mx < c[0] + c[2]) || !(my >= c[1]) || !(my < c[1] + 15.0f)) continue;
            return "Search again";
        }
        return null;
    }
}

