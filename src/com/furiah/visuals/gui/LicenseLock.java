/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.license.License;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.setting.BooleanSetting;

public final class LicenseLock {
    public static final String TIP = "Needs a license";

    private LicenseLock() {
    }

    public static boolean locked() {
        return License.lockReason() != null;
    }

    public static boolean locks(BooleanSetting s) {
        return s != null && s.isSectionSwitch() && LicenseLock.locked();
    }

    public static boolean previewsWait() {
        return !AssetSource.ready();
    }

    public static void lockedSwitch(float sx, float sy, float sw, float sh) {
        Ui.registerControl(sx, sy, sw, sh, "switch (locked)");
        Ui.roundRect(sx, sy, sw, sh, sh / 2.0f, ColorUtil.mulAlpha(Theme.TRACK, 0.55f));
        float r = sh / 2.0f - 2.0f;
        float kx = sx + 2.0f + r;
        Ui.circle(kx, sy + sh / 2.0f, r, ColorUtil.mulAlpha(Theme.KNOB, 0.6f));
        LicenseLock.padlock(kx, sy + sh / 2.0f + 0.3f, r * 1.25f, Theme.TEXT_MUTED);
    }

    public static void lockedPill(float px, float cy, float pw, float ph) {
        float py = cy - ph / 2.0f;
        Ui.registerControl(px, py, pw, ph, "ON/OFF pill (locked)");
        Ui.roundRect(px, py, pw, ph, ph / 2.0f, ColorUtil.mulAlpha(Theme.SURFACE, 0.7f));
        Ui.outline(px, py, pw, ph, ph / 2.0f, 0.7f, ColorUtil.mulAlpha(Theme.OUTLINE_HOVER, 0.6f));
        LicenseLock.padlock(px + pw / 2.0f, cy + 0.3f, ph * 0.62f, Theme.TEXT_MUTED);
    }

    public static void padlock(float cx, float cy, float size, int color) {
        float bw = size * 0.86f;
        float bh = size * 0.58f;
        float by = cy - size / 2.0f + size * 0.42f;
        float sw = size * 0.56f;
        float stroke = Math.max(0.8f, size * 0.13f);
        Ui.outline(cx - sw / 2.0f, cy - size / 2.0f, sw, size * 0.72f, sw / 2.0f, stroke, color);
        Ui.roundRect(cx - bw / 2.0f, by, bw, bh, size * 0.12f, color);
        Ui.circle(cx, by + bh * 0.45f, Math.max(0.6f, size * 0.09f), ColorUtil.withAlpha(Theme.PANEL, 0.85f));
    }

    public static void placeholder(float x, float y, float w, float h, float radius) {
        Ui.roundRect(x, y, w, h, radius, ColorUtil.mulAlpha(Theme.SURFACE, 0.9f));
        Ui.outline(x, y, w, h, radius, 0.7f, ColorUtil.mulAlpha(Theme.OUTLINE_HOVER, 0.5f));
        float s = Math.max(7.0f, Math.min(18.0f, Math.min(w, h) * 0.22f));
        String text = LicenseLock.placeholderText();
        float ts = Math.max(6.0f, Math.min(8.4f, s * 0.55f));
        boolean room = h > s * 2.6f && w > Ui.width(text, ts) + 8.0f;
        float cy = y + h / 2.0f - (room ? ts * 0.8f : 0.0f);
        LicenseLock.padlock(x + w / 2.0f, cy, s, Theme.TEXT_MUTED);
        if (room) {
            Ui.textMiddle(text, x + (w - Ui.width(text, ts)) / 2.0f, cy + s * 0.5f + ts * 0.9f, ts, Theme.TEXT_MUTED, false);
        }
    }

    public static String placeholderText() {
        if (LicenseLock.locked()) {
            return TIP;
        }
        int pct = License.downloadPercent();
        return pct >= 0 ? "Downloading " + pct + "%" : "Visuals not loaded";
    }
}

