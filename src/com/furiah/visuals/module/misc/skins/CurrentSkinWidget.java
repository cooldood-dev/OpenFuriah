/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.module.misc.skins;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.misc.skins.SkinHooks;
import com.furiah.visuals.module.misc.skins.SkinLibrary;
import com.furiah.visuals.module.misc.skins.SkinSearch;
import com.furiah.visuals.module.misc.skins.Skins;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import net.minecraft.util.ResourceLocation;

final class CurrentSkinWidget
extends Widget {
    private static final String[] MOVES = new String[]{"Idle", "Walk"};
    private static final String[] SIDES = new String[]{"Front", "Back"};
    private final Skins skins;
    private float yaw;
    private float targetYaw;
    private boolean dragging;
    private float dragX;
    private boolean walk;
    private ResourceLocation lastSkin;
    private boolean lastSlim;
    private double clock;
    private final float[] segHover = new float[4];
    private final Pill savePill = new Pill();

    CurrentSkinWidget(Skins skins) {
        this.skins = skins;
    }

    @Override
    public float height() {
        return Density.dense() ? 116.0f : (Density.compact() ? 146.0f : 180.0f);
    }

    private float previewW() {
        return Math.round(this.previewH() * 0.72f);
    }

    private float previewH() {
        return this.height() - 8.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        boolean custom;
        boolean slim;
        ResourceLocation skin;
        SkinLibrary.Entry e;
        this.skins.update();
        this.clock += (double)dt;
        if (!this.dragging) {
            this.yaw += (this.targetYaw - this.yaw) * Math.min(1.0f, dt * 9.0f);
        }
        SkinLibrary lib = this.skins.library();
        SkinSearch.Result t = this.skins.active() ? this.skins.tried() : null;
        SkinLibrary.Entry entry = e = this.skins.active() && t == null ? this.skins.wornEntry() : null;
        if (t != null && t.texture != null) {
            skin = t.location();
            slim = t.slim;
        } else if (e != null && lib.want(e)) {
            skin = e.location();
            slim = e.slim;
        } else if ((e != null || t != null) && this.lastSkin != null) {
            skin = this.lastSkin;
            slim = this.lastSlim;
        } else {
            boolean[] s = new boolean[1];
            skin = SkinHooks.accountSkin(s);
            slim = s[0];
        }
        this.lastSkin = skin;
        this.lastSlim = slim;
        float pw = this.previewW();
        float ph = this.previewH();
        float px = this.x;
        float py = this.y + 4.0f;
        boolean overPreview = mx >= px && mx < px + pw && my >= py && my < py + ph;
        int tex = this.skins.previews().drawBig(skin, slim, Math.round(pw * Ui.px), Math.round(ph * Ui.px), this.yaw, this.walk, this.clock);
        if (tex > 0) {
            Ui.roundedImage(tex, px, py, pw, ph, 9.0f, 0.0f, 1.0f, 1.0f, 0.0f, -1);
        } else {
            Ui.gradientV(px, py, pw, ph, 9.0f, -13881285, -15460836);
        }
        Ui.outline(px, py, pw, ph, 9.0f, 0.8f, overPreview || this.dragging ? Theme.OUTLINE_HOVER : 0x24FFFFFF);
        Ui.registerControl(px, py, pw, ph, "skin preview");
        if (overPreview && !this.dragging) {
            String hint = "Drag to turn";
            float hs = 6.8f;
            float hw = Ui.width(hint, hs) + 10.0f;
            Ui.roundRect(px + (pw - hw) / 2.0f, py + ph - 17.0f, hw, 12.0f, 6.0f, -1728053248);
            Ui.textMiddle(hint, px + (pw - hw) / 2.0f + 5.0f, py + ph - 11.0f, hs, -788529153, false);
        }
        float tx = px + pw + 14.0f;
        float tw = this.w - pw - 14.0f;
        float ty = this.y + 6.0f;
        boolean dense = Density.dense();
        String name = t != null ? t.name : (e != null ? e.name : "My account skin");
        float ns = dense ? 10.5f : 12.5f;
        Ui.textBold(Ui.ellipsize(name, ns, tw, true), tx, ty, ns, Theme.TEXT);
        String model = slim ? "Slim model \u00b7 3-pixel arms" : "Classic model \u00b7 4-pixel arms";
        Ui.text(Ui.ellipsize(model, Density.small(), tw, false), tx, ty += ns + 6.0f, Density.small(), Theme.TEXT_DIM);
        ty += Density.small() + 7.0f;
        float bx = tx;
        if (t != null) {
            bx += CurrentSkinWidget.badge("Not saved", bx, ty, accent) + 5.0f;
            if (t.image != null && t.image.hd()) {
                bx += CurrentSkinWidget.badge("HD " + t.image.size + "\u00d7" + t.image.size, bx, ty, accent) + 5.0f;
            }
        }
        if (e != null && e.hd()) {
            bx += CurrentSkinWidget.badge("HD " + e.size + "\u00d7" + e.size, bx, ty, accent) + 5.0f;
        }
        if (e == null && t == null || e != null && e.account) {
            bx += CurrentSkinWidget.badge("Account", bx, ty, accent) + 5.0f;
        }
        if (bx > tx) {
            ty += 17.0f;
        }
        boolean bl = custom = e != null || t != null;
        String note = !custom ? "Your account skin: everyone sees it" : (e != null && e.account ? "Also your account skin" : "Only you see this skin");
        Ui.circle(tx + 3.0f, ty + 4.5f, 2.6f, custom ? accent : Theme.TEXT_MUTED);
        Ui.text(Ui.ellipsize(note, Density.small(), tw - 10.0f, false), tx + 10.0f, ty, Density.small(), Theme.TEXT_DIM);
        ty += Density.small() + 8.0f;
        this.savePill.x = -1000.0f;
        if (t != null) {
            float f = this.y + this.height();
            float f2 = dense ? 24.0f : 30.0f;
            if (ty + 20.0f < f - f2) {
                this.savePill.layout(tx, ty, "Save");
                this.savePill.draw("Save", mx, my, dt, accent, true, true);
            }
        }
        float sy = this.y + this.height() - (dense ? 20.0f : 26.0f);
        float segW = Math.min(110.0f, (tw - 8.0f) / 2.0f);
        this.segmented(MOVES, this.walk ? 1 : 0, tx, sy, segW, mx, my, dt, accent, 0);
        int side = Math.abs(CurrentSkinWidget.wrap(this.targetYaw)) > 90.0f ? 1 : 0;
        this.segmented(SIDES, side, tx + segW + 8.0f, sy, segW, mx, my, dt, accent, 2);
    }

    private static float badge(String text, float x, float y, int accent) {
        float s = 6.8f;
        float bw = Ui.widthBold(text, s) + 10.0f;
        Ui.roundRect(x, y, bw, 12.0f, 6.0f, Theme.ACCENT_SOFT);
        Ui.textMiddle(text, x + 5.0f, y + 6.0f, s, Theme.TEXT, true);
        return bw;
    }

    private float segH() {
        return Density.dense() ? 16.0f : 19.0f;
    }

    private void segmented(String[] labels, int picked, float sx, float sy, float sw, float mx, float my, float dt, int accent, int hoverBase) {
        float h = this.segH();
        float half = sw / 2.0f;
        Ui.surface(sx, sy, sw, h, h / 2.0f, Theme.SURFACE);
        for (int i = 0; i < 2; ++i) {
            float hx = sx + (float)i * half;
            boolean over = mx >= hx && mx < hx + half && my >= sy && my < sy + h;
            this.segHover[hoverBase + i] = Easing.approach(this.segHover[hoverBase + i], over ? 1.0f : 0.0f, 16.0f, dt);
            if (i == picked) {
                Ui.roundRect(hx + 1.5f, sy + 1.5f, half - 3.0f, h - 3.0f, (h - 3.0f) / 2.0f, Theme.ACCENT_SOFT);
            }
            Ui.registerControl(hx, sy, half, h, labels[i]);
            float ts = Density.small();
            int color = i == picked ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.segHover[hoverBase + i]);
            Ui.textMiddle(labels[i], hx + (half - Ui.width(labels[i], ts)) / 2.0f, sy + h / 2.0f, ts, color, false);
        }
    }

    private static float wrap(float degrees) {
        float d = degrees % 360.0f;
        if (d > 180.0f) {
            d -= 360.0f;
        } else if (d < -180.0f) {
            d += 360.0f;
        }
        return d;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        if (this.savePill.contains(mx, my) && this.skins.active() && this.skins.tried() != null) {
            this.skins.save(this.skins.tried());
            ModSounds.gui(Sfx.CONFIRM);
            return true;
        }
        float pw = this.previewW();
        float ph = this.previewH();
        float px = this.x;
        float py = this.y + 4.0f;
        if (mx >= px && mx < px + pw && my >= py && my < py + ph) {
            this.dragging = true;
            this.dragX = mx;
            return true;
        }
        float tx = px + pw + 14.0f;
        float tw = this.w - pw - 14.0f;
        float sy = this.y + this.height() - (Density.dense() ? 20.0f : 26.0f);
        float h = this.segH();
        float segW = Math.min(110.0f, (tw - 8.0f) / 2.0f);
        if (my >= sy && my < sy + h) {
            if (mx >= tx && mx < tx + segW) {
                boolean w2;
                boolean bl = w2 = mx >= tx + segW / 2.0f;
                if (w2 != this.walk) {
                    this.walk = w2;
                    ModSounds.gui(Sfx.SELECT);
                }
                return true;
            }
            float bx = tx + segW + 8.0f;
            if (mx >= bx && mx < bx + segW) {
                boolean back = mx >= bx + segW / 2.0f;
                float base = (float)Math.round(this.yaw / 360.0f) * 360.0f;
                float target = base + (back ? 180.0f : 0.0f);
                if (Math.abs(target - this.yaw) > 180.0f) {
                    target += target > this.yaw ? -360.0f : 360.0f;
                }
                this.targetYaw = target;
                ModSounds.gui(Sfx.SELECT);
                return true;
            }
        }
        return true;
    }

    @Override
    public void mouseDrag(float mx, float my) {
        if (this.dragging) {
            this.yaw += (mx - this.dragX) * 1.6f;
            this.targetYaw = this.yaw;
            this.dragX = mx;
        }
    }

    @Override
    public void mouseUp(float mx, float my) {
        this.dragging = false;
    }

    @Override
    public boolean isDragging() {
        return this.dragging;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        float pw = this.previewW();
        if (mx < this.x + pw) {
            return "You in the skin you wear: drag to turn";
        }
        if (this.savePill.contains(mx, my)) {
            return "Keeps the skin you tried on in your library, named after the player";
        }
        return null;
    }
}

