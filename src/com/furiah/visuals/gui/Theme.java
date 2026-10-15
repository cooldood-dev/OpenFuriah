/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.setting.Displayable;

public final class Theme {
    public static int ACCENT;
    public static int ACCENT_HOVER;
    public static int ACCENT_SOFT;
    public static int ACCENT_SOFT_HOVER;
    public static int ACCENT_FAINT;
    public static int ACCENT_SELECTION;
    public static int ACCENT_LINE;
    public static final int ON = -12723068;
    public static int OFF;
    public static int BACKDROP_TOP;
    public static int BACKDROP_BOTTOM;
    public static int SHADOW;
    public static int PANEL;
    public static int PANEL_SHEEN;
    public static int PANEL_BORDER;
    public static int PANEL_RIM;
    public static int SIDEBAR;
    public static int SURFACE;
    public static int SURFACE_HOVER;
    public static int TRACK;
    public static int DIVIDER;
    public static int PILL;
    public static int SCROLL_TRACK;
    public static int TEXT;
    public static int TEXT_DIM;
    public static int TEXT_MUTED;
    public static int DANGER;
    public static int KNOB;
    public static int OUTLINE;
    public static int OUTLINE_HOVER;
    public static int TOOLTIP;
    public static int TOOLTIP_BORDER;
    public static int PREVIEW_STAGE;
    public static boolean LIGHT;
    public static boolean GLASS;
    public static float PANEL_RADIUS;
    public static int GLASS_TINT;
    public static int GLASS_RIM;
    public static float GLASS_BEVEL;
    public static float GLASS_REFRACT;
    public static final int STAGE_TEXT = -920584;
    public static final int STAGE_TEXT_DIM = -6050627;
    public static final int PREVIEW_BACKDROP = -15723493;
    public static final int PREVIEW_GROUND = -15065305;
    public static final float RADIUS = 7.0f;
    public static final float TEXT_SIZE = 10.0f;
    public static final float SMALL = 8.5f;
    private static final Palette ACTIVE;

    private Theme() {
    }

    public static void apply(Style style, int accent) {
        Palette p = Theme.fill(style, accent, ACTIVE);
        BACKDROP_TOP = p.backdropTop;
        BACKDROP_BOTTOM = p.backdropBottom;
        SHADOW = p.shadow;
        PANEL = p.panel;
        PANEL_SHEEN = p.panelSheen;
        PANEL_BORDER = p.panelBorder;
        PANEL_RIM = p.panelRim;
        SIDEBAR = p.sidebar;
        SURFACE = p.surface;
        SURFACE_HOVER = p.surfaceHover;
        TRACK = p.track;
        DIVIDER = p.divider;
        PILL = p.pill;
        SCROLL_TRACK = p.scrollTrack;
        TEXT = p.text;
        TEXT_DIM = p.textDim;
        TEXT_MUTED = p.textMuted;
        DANGER = p.danger;
        KNOB = p.knob;
        OUTLINE = p.outline;
        OUTLINE_HOVER = p.outlineHover;
        TOOLTIP = p.tooltip;
        TOOLTIP_BORDER = p.tooltipBorder;
        PREVIEW_STAGE = p.previewStage;
        LIGHT = p.light;
        GLASS = p.glass;
        PANEL_RADIUS = p.panelRadius;
        GLASS_TINT = p.glassTint;
        GLASS_RIM = p.glassRim;
        GLASS_BEVEL = p.glassBevel;
        GLASS_REFRACT = p.glassRefract;
        OFF = DANGER;
        ACCENT = accent | 0xFF000000;
        ACCENT_HOVER = Theme.hover(ACCENT);
        ACCENT_SOFT = Theme.tint(ACCENT, 0.2f);
        ACCENT_SOFT_HOVER = Theme.tint(ACCENT, 0.3f);
        ACCENT_FAINT = Theme.tint(ACCENT, 0.1f);
        ACCENT_SELECTION = Theme.tint(ACCENT, 0.35f);
        ACCENT_LINE = Theme.tint(ACCENT, 0.5f);
    }

    public static int tint(int accent, float amount) {
        if (amount >= 1.0f) {
            return accent | 0xFF000000;
        }
        return ColorUtil.lerp(PANEL | 0xFF000000, accent | 0xFF000000, Math.max(0.0f, amount)) | 0xFF000000;
    }

    public static int hover(int accent) {
        return ColorUtil.lerp(accent | 0xFF000000, LIGHT ? -16777216 : -1, 0.12f) | 0xFF000000;
    }

    public static Palette fill(Style style, int accent, Palette p) {
        p.danger = -43674;
        p.knob = -526085;
        p.light = false;
        p.glass = false;
        p.panelRim = 0;
        p.panelRadius = 14.0f;
        p.glassTint = 0;
        p.glassRim = -1;
        p.glassBevel = 0.0f;
        p.glassRefract = 0.0f;
        switch (style) {
            case LIGHT: {
                p.light = true;
                p.backdropTop = 0x40000000;
                p.backdropBottom = 0x73000000;
                p.shadow = 0x66000000;
                p.panel = -118229511;
                p.panelSheen = -1711276033;
                p.panelBorder = 0x1F000000;
                p.sidebar = 253436467;
                p.surface = 0xB000000;
                p.surfaceHover = 0x16000000;
                p.track = 0x21000000;
                p.divider = 0x16000000;
                p.pill = 0x10000000;
                p.scrollTrack = 0x12000000;
                p.text = -15065819;
                p.textDim = -10919565;
                p.textMuted = -7103832;
                p.danger = -2083766;
                p.knob = -1;
                p.outline = 0x1C000000;
                p.outlineHover = 0x38000000;
                p.tooltip = -117440513;
                p.tooltipBorder = 0x24000000;
                p.previewStage = -350807519;
                break;
            }
            case LIQUID_GLASS: {
                Theme.glassCommon(p);
                p.backdropTop = 0x14000000;
                p.backdropBottom = 0x47000000;
                p.panel = -1944840160;
                p.panelSheen = 0x24FFFFFF;
                p.panelBorder = 0x33FFFFFF;
                p.glassTint = ColorUtil.withAlpha(-15986922, 0.4f);
                p.glassRim = -1;
                p.text = -1;
                p.textDim = -1972497;
                p.textMuted = -5195578;
                p.tooltip = -1038475736;
                p.tooltipBorder = 0x66FFFFFF;
                break;
            }
            case TINTED_GLASS: {
                Theme.glassCommon(p);
                int tint = accent | 0xFF000000;
                int rim = ColorUtil.brighten(tint, 0.55f);
                p.backdropTop = 0x1F000000;
                p.backdropBottom = 0x5C000000;
                p.panel = ColorUtil.withAlpha(ColorUtil.lerp(-15723750, tint, 0.3f), 0.8f);
                p.panelSheen = ColorUtil.withAlpha(ColorUtil.brighten(tint, 0.7f), 0.18f);
                p.panelBorder = ColorUtil.withAlpha(rim, 0.4f);
                p.glassTint = ColorUtil.withAlpha(ColorUtil.lerp(-15986922, tint, 0.42f), 0.52f);
                p.glassRim = rim;
                p.sidebar = ColorUtil.withAlpha(ColorUtil.brighten(tint, 0.5f), 0.07f);
                p.surface = ColorUtil.withAlpha(ColorUtil.brighten(tint, 0.65f), 0.08f);
                p.surfaceHover = ColorUtil.withAlpha(ColorUtil.brighten(tint, 0.65f), 0.15f);
                p.divider = ColorUtil.withAlpha(rim, 0.2f);
                p.pill = ColorUtil.withAlpha(rim, 0.14f);
                p.text = -1;
                p.textDim = ColorUtil.lerp(-1972497, rim, 0.2f);
                p.textMuted = ColorUtil.lerp(-5590334, rim, 0.3f);
                p.outline = ColorUtil.withAlpha(rim, 0.28f);
                p.outlineHover = ColorUtil.withAlpha(rim, 0.55f);
                p.tooltip = ColorUtil.withAlpha(ColorUtil.lerp(-15328992, tint, 0.22f), 0.9f);
                p.tooltipBorder = ColorUtil.withAlpha(rim, 0.5f);
                break;
            }
            default: {
                p.backdropTop = 0x73000000;
                p.backdropBottom = -1342177280;
                p.shadow = -1946157056;
                p.panel = -200404970;
                p.panelSheen = 0xCFFFFFF;
                p.panelBorder = 0x1CFFFFFF;
                p.sidebar = 0x59000000;
                p.surface = 0xCFFFFFF;
                p.surfaceHover = 0x16FFFFFF;
                p.track = 0x26FFFFFF;
                p.divider = 0x14FFFFFF;
                p.pill = 0x12FFFFFF;
                p.scrollTrack = 0xDFFFFFF;
                p.text = -920584;
                p.textDim = -6642763;
                p.textMuted = -10656653;
                p.outline = 0x1FFFFFFF;
                p.outlineHover = 0x45FFFFFF;
                p.tooltip = -233301212;
                p.tooltipBorder = 0x1FFFFFFF;
                p.previewStage = 0x2E000000;
            }
        }
        return p;
    }

    private static void glassCommon(Palette p) {
        p.glass = true;
        p.panelRadius = 28.0f;
        p.glassBevel = 28.0f;
        p.glassRefract = 20.0f;
        p.shadow = 0x59000000;
        p.panelRim = 0x1AFFFFFF;
        p.sidebar = 0xDFFFFFF;
        p.surface = 0x12FFFFFF;
        p.surfaceHover = 0x24FFFFFF;
        p.track = 0x38FFFFFF;
        p.divider = 0x26FFFFFF;
        p.pill = 0x1CFFFFFF;
        p.scrollTrack = 0x1AFFFFFF;
        p.knob = -1;
        p.outline = 0x33FFFFFF;
        p.outlineHover = 0x6BFFFFFF;
        p.previewStage = 1795491595;
    }

    public static int readableAccent(int color) {
        return color | 0xFF000000;
    }

    static {
        ACTIVE = new Palette();
        Theme.apply(Style.DARK, -7635713);
    }

    public static final class Palette {
        public int backdropTop;
        public int backdropBottom;
        public int shadow;
        public int panel;
        public int panelSheen;
        public int panelBorder;
        public int panelRim;
        public int sidebar;
        public int surface;
        public int surfaceHover;
        public int track;
        public int divider;
        public int pill;
        public int scrollTrack;
        public int text;
        public int textDim;
        public int textMuted;
        public int danger;
        public int knob;
        public int outline;
        public int outlineHover;
        public int tooltip;
        public int tooltipBorder;
        public int previewStage;
        public boolean light;
        public boolean glass;
        public float panelRadius;
        public int glassTint;
        public int glassRim;
        public float glassBevel;
        public float glassRefract;
    }

    public static enum Style implements Displayable
    {
        DARK("Dark Mode", "Deep, solid and calm"),
        LIGHT("Light Mode", "Bright paper-white panels"),
        LIQUID_GLASS("Liquid Glass", "Frosted glass that bends the light"),
        TINTED_GLASS("Tinted Glass", "Liquid glass in your effect color");

        private final String displayName;
        private final String description;

        private Style(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }
}

