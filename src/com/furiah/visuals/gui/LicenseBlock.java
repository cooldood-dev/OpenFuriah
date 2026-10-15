/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.asset.BuildInfo;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.Links;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.license.License;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.TextSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

final class LicenseBlock {
    static final String KEY = "license";
    private static final float HIDDEN = -10000.0f;
    private static final int AMBER = -1727940;
    private final TextSetting code = new TextSetting("licenseCode", "Link code", "The 8-character code from your user panel on the website.", "", 8);
    private final Widget codeWidget = FuriahScreen.createWidget(null, this.code);
    private Widget pressed;
    private String tip;
    private float checkX = -10000.0f;
    private float siteX = -10000.0f;
    private float linkX = -10000.0f;
    private float buttonsY;
    private float linkY;
    private float checkW;
    private float siteW;
    private float linkW;
    private float checkHover;
    private float siteHover;
    private float linkHover;
    private String localLinkNote;

    LicenseBlock() {
    }

    private static String time(long ms) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT).format(new Date(ms));
    }

    private static String licenseEnd() {
        String e = License.licenseExpires();
        if (e == null) {
            return null;
        }
        return e.equals("lifetime") ? "lifetime" : "until " + (e.length() >= 10 ? e.substring(0, 10) : e);
    }

    float render(float x, float y, float w, float mx, float my, float dt, int accent) {
        String result;
        int pct;
        long in;
        String detail;
        int color;
        String head;
        this.tip = null;
        float top = y;
        BuildInfo build = BuildInfo.get();
        if (build.build == BuildInfo.Build.FULL) {
            this.linkX = -10000.0f;
            this.siteX = -10000.0f;
            this.checkX = -10000.0f;
            this.codeWidget.y = -10000.0f;
            Ui.textMiddle("This build doesn't need a license check.", x, y + 9.0f, 10.0f, Theme.TEXT, false);
            Ui.textMiddle("Full build \u00b7 version 1.3.0 \u00b7 the visuals are inside the jar", x, (y += 20.0f) + 6.0f, 8.2f, Theme.TEXT_DIM, false);
            return y + 16.0f - top;
        }
        License.Kind k = License.kind();
        switch (k) {
            case ACTIVE: {
                head = "Active";
                color = -12723068;
                String end = LicenseBlock.licenseEnd();
                detail = "Plan " + (License.plan() == null ? "\u2014" : License.plan()) + (end == null ? "" : " \u00b7 license " + end) + (License.lastCheck() > 0L ? " \u00b7 last check " + LicenseBlock.time(License.lastCheck()) : "");
                break;
            }
            case CHECKING: {
                head = "Checking\u2026";
                color = accent;
                detail = License.allowed() ? "Asking the website; the visuals stay on meanwhile." : "Asking the website.";
                break;
            }
            case OFFLINE: {
                head = "Offline (works until " + LicenseBlock.time(License.worksUntil()) + ")";
                color = -1727940;
                detail = License.message() != null ? License.message() : "The website can't be reached; the license is checked again later.";
                break;
            }
            case NOT_LICENSED: {
                head = "Not licensed";
                color = Theme.OFF;
                detail = License.message() != null ? License.message() : "This account has no license.";
                break;
            }
            default: {
                head = "Locked (" + (License.reason() != null ? License.reason() : License.lockReason()) + ")";
                color = Theme.OFF;
                String string = detail = License.message() != null ? License.message() : "Every section is off until the license checks out.";
            }
        }
        if (!License.canCheck()) {
            detail = "Sign in with a Microsoft account to check your license.";
        }
        Ui.glow(x + 4.0f, y + 9.0f, 14.0f, ColorUtil.withAlpha(color, 0.35f));
        Ui.circle(x + 4.0f, y + 9.0f, 3.2f, color | 0xFF000000);
        Ui.textMiddle(Ui.ellipsize(head, 10.0f, w - 14.0f, true), x + 13.0f, y + 9.0f, 10.0f, Theme.TEXT, true);
        String shownDetail = Ui.ellipsize(detail, 8.4f, w, false);
        Ui.textMiddle(shownDetail, x, (y += 20.0f) + 6.0f, 8.4f, Theme.TEXT_DIM, false);
        if (!shownDetail.equals(detail) && FuriahScreen.inside(mx, my, x, y, w, 13.0f)) {
            this.tip = detail;
        }
        y += 16.0f;
        if ((k == License.Kind.OFFLINE || k == License.Kind.LOCKED && License.nextCheckInForTest() > 0L) && (in = License.nextCheckInForTest()) > 0L) {
            Ui.textMiddle("Next check at " + LicenseBlock.time(System.currentTimeMillis() + in), x, y + 6.0f, 8.0f, Theme.TEXT_MUTED, false);
            y += 14.0f;
        }
        if ((pct = License.downloadPercent()) >= 0) {
            float bw = Math.min(260.0f, w);
            Ui.roundRect(x, y + 3.0f, bw, 6.0f, 3.0f, Theme.TRACK);
            Ui.roundRect(x, y + 3.0f, Math.max(6.0f, bw * (float)pct / 100.0f), 6.0f, 3.0f, accent | 0xFF000000);
            Ui.textMiddle("Downloading visuals " + pct + "%", x + bw + 8.0f, y + 6.0f, 8.2f, Theme.TEXT_DIM, false);
            y += 16.0f;
        } else if (License.packError() != null) {
            String pe = License.packError();
            String shown = Ui.ellipsize(pe, 8.2f, w, false);
            Ui.textMiddle(shown, x, y + 6.0f, 8.2f, Theme.OFF, false);
            if (!shown.equals(pe) && FuriahScreen.inside(mx, my, x, y, w, 13.0f)) {
                this.tip = pe;
            }
            y += 16.0f;
        }
        this.buttonsY = y += 4.0f;
        boolean busy = License.busy();
        this.checkW = Ui.width("Check again", 8.6f) + 22.0f;
        this.checkX = x;
        this.checkHover = LicenseBlock.button(this.checkX, y, this.checkW, busy ? "Checking\u2026" : "Check again", !busy, mx, my, dt, this.checkHover);
        String site = License.website();
        this.siteW = Ui.width("Open website", 8.6f) + 22.0f;
        float f = this.siteX = site == null ? -10000.0f : this.checkX + this.checkW + 8.0f;
        if (site != null) {
            this.siteHover = LicenseBlock.button(this.siteX, y, this.siteW, "Open website", true, mx, my, dt, this.siteHover);
            if (FuriahScreen.inside(mx, my, this.siteX, y, this.siteW, 20.0f)) {
                this.tip = site;
            }
        }
        if (FuriahScreen.inside(mx, my, this.checkX, y, this.checkW, 20.0f)) {
            this.tip = busy ? "A check is running" : "Asks the website now";
        }
        Ui.textMiddle("Link this account", x, (y += 30.0f) + 6.0f, 10.0f, Theme.TEXT, false);
        Ui.textMiddle(Ui.ellipsize("Ties this Minecraft account to your website account: type the 8-character code from your user panel there.", 8.0f, w, false), x, (y += 14.0f) + 5.0f, 8.0f, Theme.TEXT_DIM, false);
        this.linkW = Ui.width("Link", 8.6f) + 26.0f;
        this.codeWidget.x = x;
        this.codeWidget.y = y += 14.0f;
        this.codeWidget.w = w - this.linkW - 10.0f;
        this.codeWidget.appear = 1.0f;
        this.codeWidget.render(mx, my, dt, accent);
        this.linkX = x + w - this.linkW;
        this.linkY = y + (this.codeWidget.height() - 20.0f) / 2.0f;
        boolean canLink = !busy && this.code.get().trim().length() == 8;
        this.linkHover = LicenseBlock.button(this.linkX, this.linkY, this.linkW, "Link", canLink, mx, my, dt, this.linkHover);
        if (FuriahScreen.inside(mx, my, this.linkX, this.linkY, this.linkW, 20.0f)) {
            this.tip = canLink ? "Links this account with the code" : "Type the 8-character code first";
        }
        y += this.codeWidget.height() + 2.0f;
        String string = result = this.localLinkNote != null ? this.localLinkNote : License.linkResult();
        if (result != null) {
            String shown = Ui.ellipsize(result, 8.2f, w, false);
            Ui.textMiddle(shown, x, y + 6.0f, 8.2f, result.startsWith("Linked") ? -12723068 : Theme.TEXT_DIM, false);
            if (!shown.equals(result) && FuriahScreen.inside(mx, my, x, y, w, 13.0f)) {
                this.tip = result;
            }
            y += 16.0f;
        }
        String pack = License.packVersion();
        Ui.textMiddle("Thin build \u00b7 version 1.3.0 \u00b7 pack " + (pack == null ? "not loaded" : pack), x, (y += 6.0f) + 6.0f, 8.2f, Theme.TEXT_MUTED, false);
        return (y += 16.0f) - top;
    }

    private static float button(float bx, float by, float bw, String label, boolean enabled, float mx, float my, float dt, float hover) {
        boolean over = enabled && FuriahScreen.inside(mx, my, bx, by, bw, 20.0f);
        hover = Easing.approach(hover, over ? 1.0f : 0.0f, 16.0f, dt);
        Ui.registerControl(bx, by, bw, 20.0f, label);
        Ui.surface(bx, by, bw, 20.0f, 10.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, hover));
        Ui.outline(bx, by, bw, 20.0f, 10.0f, 0.9f, ColorUtil.lerp(Theme.ACCENT_LINE, Theme.ACCENT, hover));
        Ui.textMiddle(label, bx + (bw - Ui.width(label, 8.6f)) / 2.0f, by + 10.0f, 8.6f, enabled ? ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, hover) : Theme.TEXT_MUTED, false);
        return hover;
    }

    boolean mouseDown(float mx, float my, int button) {
        this.pressed = null;
        if (button != 0) {
            return false;
        }
        if (FuriahScreen.inside(mx, my, this.checkX, this.buttonsY, this.checkW, 20.0f)) {
            if (License.busy()) {
                ModSounds.gui(Sfx.ERROR);
            } else {
                ModSounds.gui(Sfx.CLICK);
                License.checkAgain();
            }
            return true;
        }
        if (this.siteX > -5000.0f && FuriahScreen.inside(mx, my, this.siteX, this.buttonsY, this.siteW, 20.0f)) {
            String site = License.website();
            if (site != null) {
                ModSounds.gui(Sfx.CLICK);
                Links.open(site);
            }
            return true;
        }
        if (this.linkX > -5000.0f && FuriahScreen.inside(mx, my, this.linkX, this.linkY, this.linkW, 20.0f)) {
            String c = this.code.get().trim();
            if (License.busy() || !License.link(c)) {
                this.localLinkNote = License.busy() ? "A check is running: try again in a moment." : "The code is 8 letters and digits.";
                ModSounds.gui(Sfx.ERROR);
            } else {
                this.localLinkNote = null;
                this.code.set("");
                ModSounds.gui(Sfx.CLICK);
            }
            return true;
        }
        if (this.codeWidget.y > -5000.0f && this.codeWidget.mouseDown(mx, my, button)) {
            this.pressed = this.codeWidget;
            this.localLinkNote = null;
            return true;
        }
        return false;
    }

    Widget pressed() {
        return this.pressed;
    }

    String tooltip(float mx, float my) {
        if (this.tip != null) {
            return this.tip;
        }
        return this.codeWidget.y > -5000.0f ? this.codeWidget.tooltip(mx, my) : null;
    }
}

