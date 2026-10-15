/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.furiah.visuals.module.ui.crosshair;

import com.furiah.visuals.module.ui.crosshair.CrosshairStyle;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public final class CrosshairDef {
    public final Kind kind;
    private final List<Setting> all = new ArrayList<Setting>();
    public final ModeSetting<CrosshairStyle> style;
    public final ColorSetting color;
    public final SliderSetting opacity;
    public final SliderSetting size;
    public final SliderSetting thickness;
    public final SliderSetting gap;
    public final ModeSetting<SizeMode> sizeMode;
    public final BooleanSetting pixelPerfect;
    public final ModeSetting<Blend> blend;
    public final BooleanSetting outline;
    public final SliderSetting outlineThickness;
    public final SliderSetting outlineOpacity;
    public final ColorSetting outlineColor;
    public final BooleanSetting dot;
    public final SliderSetting dotSize;
    public final SliderSetting dotOpacity;
    public final ModeSetting<Ends> dotShape;
    public final BooleanSetting glow;
    public final SliderSetting glowStrength;
    public final SliderSetting rotation;
    public final SliderSetting spinSpeed;
    public final SliderSetting pulseAmount;
    public final SliderSetting pulseSpeed;
    public final ModeSetting<Spin> spinDirection;
    public final SliderSetting segments;
    public final SliderSetting orbiters;
    public final LineSet inner;
    public final LineSet outer;
    public final BooleanSetting top;
    public final BooleanSetting bottom;
    public final BooleanSetting left;
    public final BooleanSetting right;
    public final ModeSetting<Ends> ends;
    public final BooleanSetting split;
    public final SliderSetting splitDistance;
    public final SliderSetting splitInner;
    public final SliderSetting splitOuter;
    public final SliderSetting splitRatio;

    CrosshairDef(Kind kind, String prefix, ModeSetting<CrosshairStyle> style) {
        this.kind = kind;
        boolean aiming = kind == Kind.AIMING;
        boolean zoomed = kind == Kind.ZOOMED;
        this.style = this.add(style, "Style");
        BooleanSupplier basics = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CrosshairDef.this.style.get().usesBasics();
            }
        };
        BooleanSupplier classic = this.is(CrosshairStyle.CLASSIC);
        BooleanSupplier notVanilla = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CrosshairDef.this.style.get() != CrosshairStyle.VANILLA;
            }
        };
        this.color = (ColorSetting)this.add(((ColorSetting)new ColorSetting(prefix + "color", "Color", "The crosshair's color.", ColorSetting.Mode.STATIC, zoomed ? -49088 : -1, -9806593, 1.0).visibleWhen(notVanilla)).keywords("crosshair color", "colour"), "Color");
        this.opacity = (SliderSetting)this.add(new SliderSetting(prefix + "opacity", "Opacity", "How solid the crosshair is.", 0.05, 1.0, 1.0, 0.05).visibleWhen(notVanilla), "Look");
        this.size = (SliderSetting)this.add(((SliderSetting)new SliderSetting(prefix + "size", "Size", "How big it is (pixels at 1080p).", 1.0, 40.0, aiming || zoomed ? 14.0 : 6.0, 0.5).unit(" px").visibleWhen(basics)).keywords("length", "scale"), "Look");
        this.thickness = (SliderSetting)this.add(new SliderSetting(prefix + "thickness", "Thickness", "How thick its lines are.", 0.5, 8.0, zoomed ? 1.0 : (aiming ? 1.5 : 2.0), 0.5).unit(" px").visibleWhen(basics), "Look");
        this.gap = (SliderSetting)this.add(new SliderSetting(prefix + "gap", "Gap", "The empty space in the middle (where it applies).", -5.0, 30.0, aiming || zoomed ? 3.0 : 3.0, 0.5).unit(" px").visibleWhen(basics), "Look");
        this.sizeMode = (ModeSetting)this.add(((ModeSetting)new ModeSetting<SizeMode>(prefix + "sizeMode", "Size Mode", "Whether it keeps its pixel size or grows with the screen.", SizeMode.class, SizeMode.FIXED).visibleWhen(notVanilla)).keywords("resolution", "scale"), "Look");
        this.pixelPerfect = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting(prefix + "pixelPerfect", "Pixel-Perfect", "Thin lines snap to whole pixels so they stay crisp (off: smooth, anti-aliased).", true).visibleWhen(notVanilla)).keywords("crisp", "sharp", "antialias"), "Look");
        this.blend = (ModeSetting)this.add(((ModeSetting)new ModeSetting<Blend>(prefix + "blend", "Blend", "How it mixes with what is behind it.", Blend.class, Blend.NORMAL).visibleWhen(notVanilla)).keywords("invert", "additive"), "Look");
        this.outline = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting(prefix + "outline", "Outline", "A thin border around it, so it shows on any background.", !zoomed).visibleWhen(notVanilla)).keywords("border", "stroke"), "Outline");
        BooleanSupplier outlined = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CrosshairDef.this.outline.get() && CrosshairDef.this.style.get() != CrosshairStyle.VANILLA;
            }
        };
        this.outlineThickness = (SliderSetting)this.add(new SliderSetting(prefix + "outlineThickness", "Outline Thickness", "How thick the border is.", 0.5, 3.0, 1.0, 0.5).unit(" px").visibleWhen(outlined), "Outline");
        this.outlineOpacity = (SliderSetting)this.add(new SliderSetting(prefix + "outlineOpacity", "Outline Opacity", "How solid the border is.", 0.05, 1.0, 0.6, 0.05).visibleWhen(outlined), "Outline");
        this.outlineColor = (ColorSetting)this.add(new ColorSetting(prefix + "outlineColor", "Outline Color", "The border's color.", ColorSetting.Mode.STATIC, -16777216, -16777216, 1.0).skipSetAll().visibleWhen(outlined), "Outline");
        this.dot = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting(prefix + "dot", "Center Dot", "A dot in the middle.", zoomed).visibleWhen(notVanilla)).keywords("center dot", "middle"), "Center Dot");
        BooleanSupplier dotted = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CrosshairDef.this.dot.get() && CrosshairDef.this.style.get() != CrosshairStyle.VANILLA;
            }
        };
        this.dotSize = (SliderSetting)this.add(new SliderSetting(prefix + "dotSize", "Dot Size", "How big the dot is.", 1.0, 10.0, zoomed ? 1.5 : 2.0, 0.5).unit(" px").visibleWhen(dotted), "Center Dot");
        this.dotOpacity = (SliderSetting)this.add(new SliderSetting(prefix + "dotOpacity", "Dot Opacity", "How solid the dot is.", 0.05, 1.0, 1.0, 0.05).visibleWhen(dotted), "Center Dot");
        this.dotShape = (ModeSetting)this.add(new ModeSetting<Ends>(prefix + "dotShape", "Dot Shape", "Square or round.", Ends.class, Ends.ROUNDED).visibleWhen(dotted), "Center Dot");
        this.glow = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting(prefix + "glow", "Glow", "A soft glow around it.", false).visibleWhen(notVanilla)).keywords("bloom", "neon"), "Glow");
        this.glowStrength = (SliderSetting)this.add(new SliderSetting(prefix + "glowStrength", "Glow Strength", "How bright the glow is.", 0.05, 1.0, 0.5, 0.05).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CrosshairDef.this.glow.get() && CrosshairDef.this.style.get() != CrosshairStyle.VANILLA;
            }
        }), "Glow");
        this.rotation = (SliderSetting)this.add(((SliderSetting)new SliderSetting(prefix + "rotation", "Rotation", "A fixed angle.", -180.0, 180.0, 0.0, 1.0).unit("\u00b0").visibleWhen(notVanilla)).keywords("angle", "tilt"), "Motion");
        this.spinSpeed = (SliderSetting)this.add(((SliderSetting)new SliderSetting(prefix + "spinSpeed", "Spin Speed", "How fast it turns (0: still).", 0.0, 720.0, 0.0, 5.0).unit("\u00b0/s").visibleWhen(notVanilla)).keywords("rotate", "spin"), "Motion");
        this.spinDirection = (ModeSetting)this.add(new ModeSetting<Spin>(prefix + "spinDirection", "Spin Direction", "Which way it turns.", Spin.class, Spin.CLOCKWISE).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CrosshairDef.this.spinSpeed.get() > 0.0 && CrosshairDef.this.style.get() != CrosshairStyle.VANILLA;
            }
        }), "Motion");
        this.pulseAmount = (SliderSetting)this.add(((SliderSetting)new SliderSetting(prefix + "pulseAmount", "Pulse", "How much its size and opacity breathe (0: steady).", 0.0, 1.0, 0.0, 0.05).visibleWhen(notVanilla)).keywords("breathe", "breathing"), "Motion");
        this.pulseSpeed = (SliderSetting)this.add(new SliderSetting(prefix + "pulseSpeed", "Pulse Speed", "Breaths a second.", 0.2, 4.0, 1.0, 0.1).unit(" Hz").visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CrosshairDef.this.pulseAmount.get() > 0.0 && CrosshairDef.this.style.get() != CrosshairStyle.VANILLA;
            }
        }), "Motion");
        this.segments = (SliderSetting)this.add(new SliderSetting(prefix + "segments", "Segments", "How many arcs the spinner has.", 3.0, 6.0, 4.0, 1.0).visibleWhen(this.is(CrosshairStyle.SPINNER)), "Look");
        this.orbiters = (SliderSetting)this.add(new SliderSetting(prefix + "orbiters", "Orbiting Dots", "How many dots orbit.", 2.0, 3.0, 3.0, 1.0).visibleWhen(this.is(CrosshairStyle.ORBIT)), "Look");
        this.inner = new LineSet(this, prefix + "inner", "Inner Lines", true, 1.0, aiming ? 8.0 : 5.0, 2.0, 3.0, "FPS Builder \u00b7 Inner Lines");
        this.outer = new LineSet(this, prefix + "outer", "Outer Lines", false, 0.5, 3.0, 2.0, 12.0, "FPS Builder \u00b7 Outer Lines");
        for (LineSet set : new LineSet[]{this.inner, this.outer}) {
            for (Setting s : new Setting[]{set.show, set.opacity, set.length, set.linked, set.lengthV, set.thickness, set.offset, set.moveError, set.moveMult, set.clickError, set.clickMult, set.fade}) {
                s.visibleWhen(classic);
            }
        }
        this.top = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting(prefix + "top", "Top Line", "The line above the center (off: T-style).", true).visibleWhen(classic)).keywords("t-style", "t style"), "FPS Builder \u00b7 Lines");
        this.bottom = (BooleanSetting)this.add(new BooleanSetting(prefix + "bottom", "Bottom Line", "The line below the center.", true).visibleWhen(classic), "FPS Builder \u00b7 Lines");
        this.left = (BooleanSetting)this.add(new BooleanSetting(prefix + "left", "Left Line", "The line left of the center.", true).visibleWhen(classic), "FPS Builder \u00b7 Lines");
        this.right = (BooleanSetting)this.add(new BooleanSetting(prefix + "right", "Right Line", "The line right of the center.", true).visibleWhen(classic), "FPS Builder \u00b7 Lines");
        this.ends = (ModeSetting)this.add(new ModeSetting<Ends>(prefix + "ends", "Line Ends", "Square or rounded.", Ends.class, Ends.SQUARE).visibleWhen(classic), "FPS Builder \u00b7 Lines");
        this.split = (BooleanSetting)this.add(((BooleanSetting)new BooleanSetting(prefix + "split", "Split", "When you move or click, the outer part of each line breaks away and drifts out (like CS2's dynamic crosshair).", false).visibleWhen(classic)).keywords("dynamic", "cs2"), "FPS Builder \u00b7 Split");
        BooleanSupplier splitOn = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CrosshairDef.this.split.get() && CrosshairDef.this.style.get() == CrosshairStyle.CLASSIC;
            }
        };
        this.splitDistance = (SliderSetting)this.add(new SliderSetting(prefix + "splitDistance", "Split Distance", "How far the broken-off parts drift.", 1.0, 30.0, 8.0, 0.5).unit(" px").visibleWhen(splitOn), "FPS Builder \u00b7 Split");
        this.splitInner = (SliderSetting)this.add(new SliderSetting(prefix + "splitInner", "Inner Opacity", "How solid the inner part stays while split.", 0.0, 1.0, 1.0, 0.05).visibleWhen(splitOn), "FPS Builder \u00b7 Split");
        this.splitOuter = (SliderSetting)this.add(new SliderSetting(prefix + "splitOuter", "Outer Opacity", "How solid the broken-off part is.", 0.0, 1.0, 0.5, 0.05).visibleWhen(splitOn), "FPS Builder \u00b7 Split");
        this.splitRatio = (SliderSetting)this.add(new SliderSetting(prefix + "splitRatio", "Split Ratio", "How much of each line breaks away.", 0.1, 0.9, 0.35, 0.05).visibleWhen(splitOn), "FPS Builder \u00b7 Split");
    }

    static CrosshairDef stored(Kind kind) {
        return new CrosshairDef(kind, "", new ModeSetting<CrosshairStyle>("style", "Style", "What the crosshair looks like.", CrosshairStyle.class, CrosshairDef.defaultStyle(kind)));
    }

    static CrosshairStyle defaultStyle(Kind kind) {
        return kind == Kind.AIMING || kind == Kind.ZOOMED ? CrosshairStyle.RETICLE : CrosshairStyle.CLASSIC;
    }

    private BooleanSupplier is(final CrosshairStyle s) {
        return new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return CrosshairDef.this.style.get() == s;
            }
        };
    }

    <S extends Setting> S add(S s, String group) {
        this.all.add((Setting)s.group(group));
        return s;
    }

    public List<Setting> all() {
        return Collections.unmodifiableList(this.all);
    }

    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        for (Setting s : this.all) {
            o.add(s.getId(), s.toJson());
        }
        return o;
    }

    public boolean fromJson(JsonObject o) {
        for (Setting s : this.all) {
            JsonElement e;
            JsonElement jsonElement = e = o == null ? null : o.get(s.getId());
            if (e != null) {
                s.fromJson(e);
                continue;
            }
            s.reset();
        }
        if (CrosshairDef.wasImage(o)) {
            this.style.set(CrosshairStyle.CLASSIC);
            return true;
        }
        return false;
    }

    static boolean wasImage(JsonObject o) {
        JsonElement st = o == null ? null : o.get("style");
        return st != null && st.isJsonPrimitive() && "IMAGE".equalsIgnoreCase(st.getAsString());
    }

    public void reset() {
        for (Setting s : this.all) {
            s.reset();
        }
    }

    public void copyFrom(CrosshairDef from) {
        for (int i = 0; i < this.all.size(); ++i) {
            this.all.get(i).fromJson(from.all.get(i).toJson());
        }
    }

    public static final class LineSet {
        public final BooleanSetting show;
        public final SliderSetting opacity;
        public final SliderSetting length;
        public final SliderSetting lengthV;
        public final SliderSetting thickness;
        public final SliderSetting offset;
        public final SliderSetting moveMult;
        public final SliderSetting clickMult;
        public final BooleanSetting linked;
        public final BooleanSetting moveError;
        public final BooleanSetting clickError;
        public final BooleanSetting fade;

        LineSet(CrosshairDef d, String p, String name, boolean show, double opacity, double length, double thickness, double offset, String group) {
            String ofWhat = name.toLowerCase(Locale.ROOT);
            this.show = d.add(new BooleanSetting(p + "Show", "Show " + name, "The " + ofWhat + " set of four lines.", show), group);
            BooleanSupplier on = new BooleanSupplier(){

                @Override
                public boolean getAsBoolean() {
                    return show.get();
                }
            };
            this.opacity = (SliderSetting)d.add(new SliderSetting(p + "Opacity", "Opacity", "How solid the " + ofWhat + " are.", 0.0, 1.0, opacity, 0.05).visibleWhen(on), group);
            this.length = (SliderSetting)d.add(new SliderSetting(p + "Length", "Length", "How long each line is (pixels at 1080p; the horizontal lines when not linked).", 0.0, 30.0, length, 0.5).unit(" px").visibleWhen(on), group);
            this.linked = (BooleanSetting)d.add(new BooleanSetting(p + "Linked", "Link Lengths", "The vertical lines as long as the horizontal ones.", true).visibleWhen(on), group);
            this.lengthV = (SliderSetting)d.add(((SliderSetting)new SliderSetting(p + "LengthV", "Vertical Length", "How long the top and bottom lines are.", 0.0, 30.0, length, 0.5).unit(" px").visibleWhen(on)).visibleWhen(new BooleanSupplier(){

                @Override
                public boolean getAsBoolean() {
                    return !linked.get();
                }
            }), group);
            this.thickness = (SliderSetting)d.add(new SliderSetting(p + "Thickness", "Thickness", "How thick the lines are.", 0.5, 10.0, thickness, 0.5).unit(" px").visibleWhen(on), group);
            this.offset = (SliderSetting)d.add(((SliderSetting)new SliderSetting(p + "Offset", "Offset", "How far from the center the lines start (below 0 they overlap into a solid plus).", -10.0, 40.0, offset, 0.5).unit(" px").visibleWhen(on)).keywords("gap"), group);
            this.moveError = (BooleanSetting)d.add(((BooleanSetting)new BooleanSetting(p + "MoveError", "Movement Error", "Spreads while you move, sprint or jump.", false).visibleWhen(on)).keywords("dynamic", "spread"), group);
            this.moveMult = (SliderSetting)d.add(((SliderSetting)new SliderSetting(p + "MoveMult", "Movement Multiplier", "How far moving spreads it.", 0.1, 3.0, 1.0, 0.1).unit("\u00d7").visibleWhen(on)).visibleWhen(new BooleanSupplier(){

                @Override
                public boolean getAsBoolean() {
                    return moveError.get();
                }
            }), group);
            this.clickError = (BooleanSetting)d.add(((BooleanSetting)new BooleanSetting(p + "ClickError", "Click Error", "Spreads on each attack click and recovers in about 150 ms.", false).visibleWhen(on)).keywords("firing error", "dynamic", "spread"), group);
            this.clickMult = (SliderSetting)d.add(((SliderSetting)new SliderSetting(p + "ClickMult", "Click Multiplier", "How far a click spreads it.", 0.1, 3.0, 1.0, 0.1).unit("\u00d7").visibleWhen(on)).visibleWhen(new BooleanSupplier(){

                @Override
                public boolean getAsBoolean() {
                    return clickError.get();
                }
            }), group);
            this.fade = (BooleanSetting)d.add(((BooleanSetting)new BooleanSetting(p + "Fade", "Fade with Error", "Fades as it spreads.", false).visibleWhen(on)).visibleWhen(new BooleanSupplier(){

                @Override
                public boolean getAsBoolean() {
                    return moveError.get() || clickError.get();
                }
            }), group);
        }
    }

    public static enum Ends implements Displayable
    {
        SQUARE("Square", "Crisp square ends"),
        ROUNDED("Rounded", "Soft round ends");

        private final String displayName;
        private final String description;

        private Ends(String displayName, String description) {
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

    public static enum Spin implements Displayable
    {
        CLOCKWISE("Clockwise", "Turns to the right"),
        COUNTER("Counter-clockwise", "Turns to the left");

        private final String displayName;
        private final String description;

        private Spin(String displayName, String description) {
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

    public static enum Blend implements Displayable
    {
        NORMAL("Normal", "Drawn over the world as it is"),
        INVERT("Invert", "Like vanilla: the colors under it inverted, visible on any background"),
        ADDITIVE("Additive", "Adds light: bright and glowing, softer on light backgrounds");

        private final String displayName;
        private final String description;

        private Blend(String displayName, String description) {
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

    public static enum SizeMode implements Displayable
    {
        FIXED("Fixed Pixels", "The same size at every resolution and GUI scale"),
        SCALED("Scale with Resolution", "Bigger on bigger screens (sizes are for 1080p)");

        private final String displayName;
        private final String description;

        private SizeMode(String displayName, String description) {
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

    public static enum Kind {
        MAIN,
        ITEM,
        AIMING,
        ZOOMED;

    }
}

