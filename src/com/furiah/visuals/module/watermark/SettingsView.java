/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.watermark.IslandDraw;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.IslandItem;
import com.furiah.visuals.module.watermark.IslandStyle;
import com.furiah.visuals.module.watermark.ModulesPanel;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import java.util.ArrayList;
import java.util.List;

final class SettingsView {
    static final int ACT_ALL = 100;
    static final int ACT_CHIP = 200;
    static final int ACT_THEME = 300;
    static final int ACT_POS = 400;
    static final int ACT_SOUND = 450;
    static final int ACT_MODULES = 460;
    private static final String MODULES = "Modules";
    private static final String[] IDS = new String[]{"target_aura", "hit_effect", "kill_effects", "landing_impact", "trails", "weapons", "glow", "particles", "ambience", "dynamic_skies", "motion_blur", "ui"};
    private static final String[] SHORT = new String[]{"Aura", "Hit", "Kills", "Landing", "Trails", "Weapons", "Glow", "Particles", "Ambience", "Sky", "Blur", "UI"};
    private static final IslandIcons.Icon[] ICONS = new IslandIcons.Icon[]{IslandIcons.Icon.AURA, IslandIcons.Icon.HIT, IslandIcons.Icon.SKULL, IslandIcons.Icon.LANDING, IslandIcons.Icon.TRAIL, IslandIcons.Icon.SWORD, IslandIcons.Icon.GLOW, IslandIcons.Icon.PARTICLES, IslandIcons.Icon.WIND, IslandIcons.Icon.SKY, IslandIcons.Icon.MOTION, IslandIcons.Icon.UI};
    private final WaterMarkModule wm;
    private final List<Module> sections = new ArrayList<Module>();
    private final List<String> labels = new ArrayList<String>();
    private final List<IslandIcons.Icon> icons = new ArrayList<IslandIcons.Icon>();
    private final float[] labelW = new float[IDS.length];
    private final float[] chipGlow = new float[IDS.length];
    private float allKnob = -1.0f;
    private int measuredPx;
    private boolean narrow;
    private float allLabelW;
    private float modulesLabelW;
    private float allEnd;
    private float chipsStart;
    private float chipsEnd;
    private float themesStart;
    private float themesEnd;
    private float posStart;
    private float soundStart;
    private float modulesStart;
    private float width;
    private final float[] chipX = new float[IDS.length];
    private final float[] chipW = new float[IDS.length];

    SettingsView(WaterMarkModule wm) {
        this.wm = wm;
    }

    private void collect() {
        if (!this.sections.isEmpty()) {
            return;
        }
        for (int i = 0; i < IDS.length; ++i) {
            Module m = FuriahsVisuals.instance.getModules().get(IDS[i]);
            if (m == null) continue;
            this.sections.add(m);
            this.labels.add(SHORT[i]);
            this.icons.add(ICONS[i]);
        }
    }

    List<Module> sections() {
        this.collect();
        return this.sections;
    }

    void setNarrow(boolean narrow) {
        this.narrow = narrow;
    }

    private float chipIcon(IslandStyle s) {
        return s.icon * 0.95f;
    }

    private float swatch(IslandStyle s) {
        return s.icon * 0.42f;
    }

    private float screenW(IslandStyle s) {
        return s.icon * 2.1f;
    }

    private float switchW(IslandStyle s) {
        return s.icon * 1.9f;
    }

    float measure(IslandDraw d, IslandStyle s, boolean asNarrow) {
        this.collect();
        int px = d.pixels(s.small);
        if (px != this.measuredPx) {
            this.measuredPx = px;
            for (int i = 0; i < this.labels.size(); ++i) {
                this.labelW[i] = d.width(false, s.small, this.labels.get(i));
            }
            this.allLabelW = d.width(true, s.small, "All");
            this.modulesLabelW = d.width(false, s.small, MODULES);
        }
        float w = s.pad + this.switchW(s) + s.gap + this.allLabelW + s.pad;
        for (int i = 0; i < this.sections.size(); ++i) {
            w += this.chipWidth(s, i, asNarrow) + (i == 0 ? s.pad * 0.6f : s.gap * 0.6f);
        }
        w += s.pad * 0.6f;
        w += s.pad + (float)Theme.Style.values().length * this.swatch(s) * 2.0f + (float)(Theme.Style.values().length - 1) * s.gap + s.pad;
        w += s.pad + this.screenW(s) + s.pad;
        w += s.pad + s.icon + s.pad;
        return w += s.pad * 0.6f + this.modulesChipWidth(s, asNarrow) + s.pad * 0.6f;
    }

    private float chipWidth(IslandStyle s, int i, boolean asNarrow) {
        float w = s.gap * 1.2f + this.chipIcon(s) + s.gap * 1.2f;
        if (!asNarrow) {
            w += this.labelW[i] + s.gap * 0.3f;
        }
        return w;
    }

    private float modulesChipWidth(IslandStyle s, boolean asNarrow) {
        float w = s.gap * 1.2f + this.chipIcon(s) + s.gap * 0.5f + s.icon * 0.6f + s.gap * 0.9f;
        if (!asNarrow) {
            w += s.gap * 0.3f + this.modulesLabelW;
        }
        return w;
    }

    void draw(IslandDraw d, IslandStyle s, float x, float cy, float dt) {
        this.collect();
        float start = x;
        x += s.pad;
        boolean anyOn = false;
        boolean allOn = !this.sections.isEmpty();
        for (Module m : this.sections) {
            anyOn |= m.isEnabled();
            allOn &= m.isEnabled();
        }
        float target = allOn ? 1.0f : 0.0f;
        this.allKnob = this.allKnob < 0.0f ? target : Easing.approach(this.allKnob, target, 18.0f, dt);
        float sw = this.switchW(s);
        float sh = s.icon * 1.05f;
        ModulesPanel.control(d, x, cy - sh / 2.0f, sw, sh, "quick All");
        int track = ColorUtil.lerp(ColorUtil.withAlpha(s.text, 0.2f), s.accentAt(x + this.switchW(s) / 2.0f), this.allKnob);
        d.roundRect(x, cy - sh / 2.0f, sw, sh, sh / 2.0f, track);
        float r = sh / 2.0f - 1.6f;
        float kx = x + 1.6f + r + (sw - 3.2f - 2.0f * r) * this.allKnob;
        d.circle(kx, cy, r, -1);
        if (anyOn && !allOn) {
            d.circle(x + sw * 0.5f, cy, 1.2f, s.text);
        }
        d.textMiddle(true, s.small, "All", x += sw + s.gap, cy, s.text);
        this.allEnd = (x += this.allLabelW + s.pad) - start;
        d.hairline(x, cy - s.height * 0.25f, s.height * 0.5f, s.separator);
        this.chipsStart = x - start;
        for (int i = 0; i < this.sections.size(); ++i) {
            float f = i == 0 ? s.pad * 0.6f : s.gap * 0.6f;
            Module m = this.sections.get(i);
            float cw = this.chipWidth(s, i, this.narrow);
            this.chipX[i] = (x += f) - start;
            this.chipW[i] = cw;
            int on = m.isEnabled();
            this.chipGlow[i] = Easing.approach(this.chipGlow[i], on != 0 ? 1.0f : 0.0f, 14.0f, dt);
            float ch = s.height * 0.72f;
            int accent = s.accentAt(x + cw / 2.0f);
            ModulesPanel.control(d, x, cy - ch / 2.0f, cw, ch, "quick " + this.labels.get(i));
            if (this.chipGlow[i] > 0.01f) {
                d.roundRect(x, cy - ch / 2.0f, cw, ch, ch / 2.0f, ColorUtil.withAlpha(accent, (s.light ? 0.16f : 0.22f) * this.chipGlow[i]));
            }
            float ic = this.chipIcon(s);
            int color = ColorUtil.lerp(s.muted, accent, this.chipGlow[i]);
            d.icon(this.icons.get(i), x + s.gap * 1.2f, cy - ic / 2.0f, ic, color);
            if (!this.narrow) {
                d.textMiddle(false, s.small, this.labels.get(i), x + s.gap * 1.2f + ic + s.gap * 0.3f, cy, ColorUtil.lerp(s.muted, s.text, this.chipGlow[i]));
            }
            x += cw;
        }
        this.chipsEnd = (x += s.pad * 0.6f) - start;
        d.hairline(x, cy - s.height * 0.25f, s.height * 0.5f, s.separator);
        this.themesStart = x - start;
        x += s.pad;
        Theme.Style current = FuriahsVisuals.instance.getTheme().get();
        float sr = this.swatch(s);
        for (Theme.Style style : Theme.Style.values()) {
            float cx = x + sr;
            ModulesPanel.control(d, cx - sr, cy - sr, sr * 2.0f, sr * 2.0f, "quick theme " + style.name());
            if (style == current) {
                d.outline(cx - sr - 2.2f, cy - sr - 2.2f, sr * 2.0f + 4.4f, sr * 2.0f + 4.4f, sr + 2.2f, 1.2f, s.accentAt(cx));
            }
            SettingsView.swatchFill(d, s, style, cx, cy, sr);
            x += sr * 2.0f + s.gap;
        }
        this.themesEnd = (x += s.pad - s.gap) - start;
        d.hairline(x, cy - s.height * 0.25f, s.height * 0.5f, s.separator);
        this.posStart = x - start;
        float scrW = this.screenW(s);
        float scrH = s.icon * 1.3f;
        float sy = cy - scrH / 2.0f;
        ModulesPanel.control(d, x += s.pad, sy, scrW, scrH, "quick position");
        d.outline(x, sy, scrW, scrH, 2.5f, 1.0f, ColorUtil.withAlpha(s.text, 0.55f));
        WaterMarkModule.Anchor at = this.wm.anchor.get();
        for (WaterMarkModule.Anchor a : WaterMarkModule.Anchor.values()) {
            float dx = x + scrW * SettingsView.dotX(a);
            float dy = sy + scrH * SettingsView.dotY(a);
            if (a == at) {
                d.circle(dx, dy, 2.1f, s.accentAt(dx));
                continue;
            }
            d.circle(dx, dy, 1.4f, ColorUtil.withAlpha(s.text, 0.5f));
        }
        d.hairline(x += scrW + s.pad, cy - s.height * 0.25f, s.height * 0.5f, s.separator);
        this.soundStart = x - start;
        boolean muted = FuriahsVisuals.instance.getSounds().mute.get();
        ModulesPanel.control(d, x += s.pad, cy - s.icon / 2.0f, s.icon, s.icon, "quick sounds");
        d.icon(muted ? IslandIcons.Icon.SPEAKER_OFF : IslandIcons.Icon.SPEAKER, x, cy - s.icon / 2.0f, s.icon, muted ? s.muted : s.text);
        d.hairline(x += s.icon + s.pad, cy - s.height * 0.25f, s.height * 0.5f, s.separator);
        this.modulesStart = x - start;
        float mw = this.modulesChipWidth(s, this.narrow);
        float mh = s.height * 0.72f;
        ModulesPanel.control(d, x += s.pad * 0.6f, cy - mh / 2.0f, mw, mh, "quick Modules");
        d.roundRect(x, cy - mh / 2.0f, mw, mh, mh / 2.0f, ColorUtil.withAlpha(s.text, s.light ? 0.08f : 0.1f));
        float ic = this.chipIcon(s);
        float mx = x + s.gap * 1.2f;
        d.icon(IslandIcons.Icon.LIST, mx, cy - ic / 2.0f, ic, s.text);
        mx += ic;
        if (!this.narrow) {
            d.textMiddle(false, s.small, MODULES, mx += s.gap * 0.3f, cy, s.text);
            mx += this.modulesLabelW;
        }
        float ai = s.icon * 0.6f;
        d.icon(IslandIcons.Icon.FORWARD, mx + s.gap * 0.5f, cy - ai / 2.0f, ai, ColorUtil.withAlpha(s.text, 0.6f));
        this.width = (x += mw + s.pad * 0.6f) - start;
    }

    private static void swatchFill(IslandDraw d, IslandStyle s, Theme.Style style, float cx, float cy, float r) {
        switch (style) {
            case LIGHT: {
                d.circle(cx, cy, r, -788999);
                d.outline(cx - r, cy - r, r * 2.0f, r * 2.0f, r, 0.8f, 0x33000000);
                break;
            }
            case LIQUID_GLASS: {
                d.circle(cx, cy, r, -6310186);
                d.circle(cx - r * 0.3f, cy - r * 0.3f, r * 0.45f, -855638017);
                break;
            }
            case TINTED_GLASS: {
                d.circle(cx, cy, r, s.accentAt(cx));
                d.circle(cx - r * 0.3f, cy - r * 0.3f, r * 0.45f, -1711276033);
                break;
            }
            default: {
                d.circle(cx, cy, r, -15329249);
                d.outline(cx - r, cy - r, r * 2.0f, r * 2.0f, r, 0.8f, 0x55FFFFFF);
            }
        }
    }

    private static float dotX(WaterMarkModule.Anchor a) {
        switch (a) {
            case TOP_LEFT: 
            case BOTTOM_LEFT: {
                return 0.2f;
            }
            case TOP_RIGHT: 
            case BOTTOM_RIGHT: {
                return 0.8f;
            }
        }
        return 0.5f;
    }

    private static float dotY(WaterMarkModule.Anchor a) {
        return a == WaterMarkModule.Anchor.BOTTOM_LEFT || a == WaterMarkModule.Anchor.BOTTOM_RIGHT ? 0.74f : 0.26f;
    }

    boolean hit(float mx, float my, float x, float cy, IslandStyle s, IslandItem.Hit hit) {
        float lx = mx - x;
        float top = cy - s.height / 2.0f;
        if (lx < 0.0f || lx > this.width) {
            return false;
        }
        if (lx < this.allEnd) {
            boolean allOn = !this.sections.isEmpty();
            for (Module m : this.sections) {
                allOn &= m.isEnabled();
            }
            hit.set(null, x + s.pad * 0.5f, top + 3.0f, this.allEnd - s.pad, s.height - 6.0f, 100, allOn ? "Turn every visual section off" : "Turn every visual section on", true);
            return true;
        }
        for (int i = 0; i < this.sections.size(); ++i) {
            if (!(lx >= this.chipX[i]) || !(lx < this.chipX[i] + this.chipW[i])) continue;
            Module m = this.sections.get(i);
            hit.set(null, x + this.chipX[i], cy - s.height * 0.36f, this.chipW[i], s.height * 0.72f, 200 + i, m.getName() + (m.isEnabled() ? ": on (click to turn off)" : ": off (click to turn on)"), true);
            return true;
        }
        if (lx >= this.themesStart && lx < this.themesEnd) {
            Theme.Style[] styles = Theme.Style.values();
            float sr = this.swatch(s);
            float sx = x + this.themesStart + s.pad;
            for (int i = 0; i < styles.length; ++i) {
                float cx = sx + sr + (float)i * (sr * 2.0f + s.gap);
                if (!(Math.abs(mx - cx) <= sr + s.gap / 2.0f)) continue;
                hit.set(null, cx - sr - 3.0f, cy - sr - 3.0f, sr * 2.0f + 6.0f, sr * 2.0f + 6.0f, 300 + i, "Theme: " + styles[i].displayName(), true);
                return true;
            }
            return false;
        }
        if (lx >= this.modulesStart) {
            hit.set(null, x + this.modulesStart + s.pad * 0.6f, cy - s.height * 0.36f, this.modulesChipWidth(s, this.narrow), s.height * 0.72f, 460, "The island's modules: every one by name, to turn on or off", true);
            return true;
        }
        if (lx >= this.soundStart) {
            hit.set(null, x + this.soundStart + s.pad * 0.5f, cy - s.icon * 0.8f, s.icon + s.pad, s.icon * 1.6f, 450, FuriahsVisuals.instance.getSounds().mute.get() ? "Mod sounds: off (click to turn on)" : "Mod sounds", true);
            return true;
        }
        if (lx >= this.posStart) {
            float scrW = this.screenW(s);
            float scrH = s.icon * 1.3f;
            float sx = x + this.posStart + s.pad;
            float sy = cy - scrH / 2.0f;
            Enum best = null;
            float bestD = Float.MAX_VALUE;
            for (WaterMarkModule.Anchor a : WaterMarkModule.Anchor.values()) {
                float dy;
                float dx = sx + scrW * SettingsView.dotX(a) - mx;
                float dd = dx * dx + (dy = sy + scrH * SettingsView.dotY(a) - my) * dy;
                if (!(dd < bestD)) continue;
                bestD = dd;
                best = a;
            }
            if (best != null) {
                hit.set(null, sx - 3.0f, sy - 3.0f, scrW + 6.0f, scrH + 6.0f, 400 + best.ordinal(), "Move the island: " + ((WaterMarkModule.Anchor)best).displayName(), true);
                return true;
            }
        }
        return false;
    }

    float[] chipCenterForTest(int n) {
        if (n < 0 || n >= this.sections.size()) {
            return null;
        }
        return new float[]{this.chipX[n] + this.chipW[n] / 2.0f};
    }

    void click(int action) {
        if (action == 100) {
            boolean allOn = !this.sections.isEmpty();
            for (Module m : this.sections) {
                allOn &= m.isEnabled();
            }
            this.wm.setAllSections(!allOn);
            this.wm.islandToggle(!allOn);
        } else if (action >= 200 && action < 200 + this.sections.size()) {
            Module m;
            m.setEnabled(!(m = this.sections.get(action - 200)).isEnabled());
            this.wm.islandToggle(m.isEnabled());
        } else if (action >= 300 && action < 300 + Theme.Style.values().length) {
            FuriahsVisuals.instance.getTheme().set(Theme.Style.values()[action - 300]);
            this.wm.islandClick();
        } else if (action >= 400 && action < 400 + WaterMarkModule.Anchor.values().length) {
            this.wm.anchor.set(WaterMarkModule.Anchor.values()[action - 400]);
            this.wm.islandClick();
        } else if (action == 450) {
            FuriahsVisuals.instance.toggleSoundMute();
            this.wm.islandToggle(!FuriahsVisuals.instance.getSounds().mute.get());
        } else if (action == 460) {
            this.wm.openModulesRow(true);
        }
    }
}

