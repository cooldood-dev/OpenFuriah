/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.sky;

import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.setting.Displayable;
import java.util.Locale;

public enum SkyStyle implements Displayable
{
    CIRCUIT_MAZE("Circuit Maze", "A maze of tiny glowing circuits", -54314, -14293, Kind.CRISP, 0.0f, 30.0f),
    KALEIDOSCOPE("Kaleidoscope", "Neon stars blooming out of the sky", -4174849, -42279, Kind.CRISP, 0.0f, 62.0f),
    THE_WATCHER("The Watcher", "A giant halftone eye that watches you", -15461356, -856348, Kind.CRISP, 0.0f, 26.0f),
    MEGASTRUCTURE("Megastructure", "Drifting through a vast lit structure", -49736, -1, Kind.CRISP, 90.0f, 25.0f),
    CODE_RAIN("Code Rain", "Glowing glyphs raining down", -12714130, -3604520, Kind.CRISP, 0.0f, 22.0f),
    PLASMA_VEINS("Plasma Veins", "A living web of plasma", -13703425, -8758017, Kind.SOFT, 0.0f, 35.0f),
    NEON_FRACTURE("Neon Fracture", "Lightning cracks webbing the sky", -45128, -1, Kind.CRISP, 0.0f, 16.0f),
    VIOLET_STORM("Violet Storm", "Bright clouds churning like liquid", -2867969, -1, Kind.SOFT, 90.0f, 22.0f),
    SKY_BEAMS("Sky Beams", "Searchlights sweeping up from the horizon", -5878273, -38187, Kind.SOFT, 0.0f, 20.0f),
    AMETHYST_CELLS("Amethyst Cells", "Glowing cell walls, slowly shifting", -6464257, -2047233, Kind.SOFT, 0.0f, 35.0f),
    VOID_RIFT("Void Rift", "A black rift in boiling violet energy", -10805295, -2080517, Kind.CRISP, 0.0f, 40.0f),
    FROZEN_TIDE("Frozen Tide", "A wave of frost frozen mid-crash", -8402689, -853249, Kind.CRISP, 0.0f, 32.0f),
    FIREFALL("Firefall", "Fire raining from a smoldering sky", -5038066, -34278, Kind.CRISP, 0.0f, 18.0f),
    GILDED_STORM("Gilded Storm", "Golden light breaking through a storm", -3566037, -3656, Kind.CRISP, 0.0f, 16.0f),
    MOLTEN_MARBLE("Molten Marble", "Red liquid marble flowing in waves", -60396, -7733248),
    CHROME_INK("Chrome Ink", "Silver liquid curling through black", -854276, -10720382),
    CRIMSON_VEINS("Crimson Veins", "Glowing threads of red liquid", -56284, -10747896),
    NEON_LOTUS("Neon Lotus", "A bloom of neon light on the horizon", -4043777, -12755969),
    SILK("Silk", "Glossy silk folding into the horizon", -6140427, -8787894),
    ACRYLIC_POUR("Acrylic Pour", "Pearl cells and pink lace on black", -2079362, -792084),
    LIQUID_VORTEX("Liquid Vortex", "Glossy bands twisting overhead", -44316, -9148673),
    AURORA_NIGHT("Aurora Night", "Northern lights over a starry night", -13041764, -5222913),
    NEBULA("Nebula", "Glowing gas clouds of deep space", -2999156, -13987888),
    BLACK_HOLE("Black Hole", "A black hole bending the light", -26052, -5699),
    SYNTHWAVE("Synthwave", "A neon sunset over a racing grid", -50004, -14494721),
    GOLDEN_HOUR("Golden Hour", "A sunset that never ends", -30147, -2072433),
    ANIME_SKY("Anime Sky", "Vivid blue with cel-shaded clouds", -12743681, -5916438),
    STORM_FRONT("Storm Front", "Churning clouds and lightning", -12298118, -3483393),
    BLOOD_MOON("Blood Moon", "A giant red moon in crimson haze", -5238758, -46546),
    ECLIPSE("Eclipse", "A black sun with a blazing corona", -6472, -14998718),
    SEA_OF_CLOUDS("Sea of Clouds", "High above an ocean of clouds", -11563521, -11352),
    CHERRY_BLOSSOM("Cherry Blossom", "Pink sky with drifting petals", -19503, -3950849),
    SWIRLING_NIGHT("Swirling Night", "A painted night of swirling strokes", -14729319, -864434),
    CHROMA_SKY("Chroma Sky", "Colors flowing through the rainbow", -42406, -10813480),
    VOID("Void", "Almost black, nothing to distract", -7562300, -13752768),
    CUSTOM_IMAGE("Custom Image", "Your own panorama: sky.png", -1, -3616026);

    private final String displayName;
    private final String description;
    public final int colorA;
    public final int colorB;
    final Kind kind;
    final float previewYaw;
    final float previewPitch;

    private SkyStyle(String displayName, String description, int colorA, int colorB) {
        this(displayName, description, colorA, colorB, Kind.CLASSIC, 0.0f, 20.0f);
    }

    private SkyStyle(String displayName, String description, int colorA, int colorB, Kind kind, float previewYaw, float previewPitch) {
        this.displayName = displayName;
        this.description = description;
        this.colorA = colorA;
        this.colorB = colorB;
        this.kind = kind;
        this.previewYaw = previewYaw;
        this.previewPitch = previewPitch;
    }

    @Override
    public String displayName() {
        return this.displayName;
    }

    @Override
    public String description() {
        return this.description;
    }

    @Override
    public String tag() {
        return this.isDynamic() && !MenuMemory.seen(this.seenKey()) ? "NEW" : null;
    }

    public String seenKey() {
        return "sky." + this.shaderName();
    }

    @Override
    public String[] keywords() {
        switch (this) {
            case VOID_RIFT: {
                return new String[]{"void", "rift", "purple", "violet", "magenta", "portal", "energy", "black", "space"};
            }
            case FROZEN_TIDE: {
                return new String[]{"frost", "ice", "frozen", "wave", "tide", "winter", "cold", "snow", "spires", "blue"};
            }
            case FIREFALL: {
                return new String[]{"fire", "swords", "blades", "embers", "flames", "burning", "red", "smoke"};
            }
            case GILDED_STORM: {
                return new String[]{"gold", "golden", "holy", "rays", "light", "sunbeams", "sigil", "star", "divine", "clouds"};
            }
        }
        return null;
    }

    public boolean isDynamic() {
        return this.kind != Kind.CLASSIC;
    }

    public String shaderName() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public int horizonColor(int a, int b, boolean custom) {
        switch (this) {
            case MOLTEN_MARBLE: {
                return ColorUtil.lerp(-16777216, a, 0.3f);
            }
            case CHROME_INK: {
                return ColorUtil.lerp(-16777216, b, 0.15f);
            }
            case CRIMSON_VEINS: {
                return ColorUtil.lerp(-16252928, a, 0.12f);
            }
            case NEON_LOTUS: {
                return ColorUtil.lerp(-16448756, ColorUtil.lerp(a, b, 0.5f), 0.12f);
            }
            case SILK: {
                return ColorUtil.lerp(-16443105, ColorUtil.lerp(a, b, 0.5f), 0.35f);
            }
            case ACRYLIC_POUR: {
                return ColorUtil.lerp(-16580350, a, 0.08f);
            }
            case LIQUID_VORTEX: {
                return ColorUtil.lerp(-16580348, ColorUtil.lerp(a, b, 0.5f), 0.15f);
            }
            case AURORA_NIGHT: {
                return ColorUtil.lerp(-16445412, a, 0.06f);
            }
            case NEBULA: {
                return ColorUtil.lerp(-16645627, ColorUtil.lerp(a, b, 0.5f), 0.12f);
            }
            case BLACK_HOLE: {
                return -16580092;
            }
            case SYNTHWAVE: {
                return ColorUtil.shade(ColorUtil.lerp(-32688, a, 0.5f), 0.7f);
            }
            case GOLDEN_HOUR: {
                return ColorUtil.lerp(-24999, a, 0.4f);
            }
            case ANIME_SKY: {
                return -6236929;
            }
            case STORM_FRONT: {
                return ColorUtil.lerp(-16447734, a, 0.45f);
            }
            case BLOOD_MOON: {
                return ColorUtil.lerp(-16777216, a, 0.5f);
            }
            case ECLIPSE: {
                return -11717825;
            }
            case SEA_OF_CLOUDS: {
                return -4006923;
            }
            case CHERRY_BLOSSOM: {
                return -10552;
            }
            case SWIRLING_NIGHT: {
                return ColorUtil.lerp(-14596801, a, 0.4f);
            }
            case CHROMA_SKY: {
                return custom ? ColorUtil.shade(ColorUtil.lerp(a, b, 0.5f), 0.7f) : -7701878;
            }
            case VOID: {
                return -16250868;
            }
            case CIRCUIT_MAZE: {
                return ColorUtil.lerp(-16514554, a, 0.1f);
            }
            case KALEIDOSCOPE: {
                return ColorUtil.lerp(-16383216, ColorUtil.lerp(a, b, 0.5f), 0.16f);
            }
            case THE_WATCHER: {
                return ColorUtil.shade(b | 0xFF000000, 0.86f);
            }
            case MEGASTRUCTURE: {
                return ColorUtil.lerp(-16317172, a, 0.14f);
            }
            case CODE_RAIN: {
                return ColorUtil.lerp(-16710654, a, 0.1f);
            }
            case PLASMA_VEINS: {
                return ColorUtil.lerp(-16710648, a, 0.1f);
            }
            case NEON_FRACTURE: {
                return ColorUtil.lerp(-16252144, a, 0.22f);
            }
            case VIOLET_STORM: {
                return ColorUtil.lerp(-15071706, a, 0.45f);
            }
            case SKY_BEAMS: {
                return ColorUtil.lerp(-16055018, a, 0.3f);
            }
            case AMETHYST_CELLS: {
                return ColorUtil.lerp(-15923431, a, 0.25f);
            }
            case VOID_RIFT: {
                return ColorUtil.lerp(-16252145, a, 0.2f);
            }
            case FROZEN_TIDE: {
                return ColorUtil.lerp(-15064791, a, 0.3f);
            }
            case FIREFALL: {
                return ColorUtil.lerp(-15727870, a, 0.25f);
            }
            case GILDED_STORM: {
                return ColorUtil.lerp(-15068407, a, 0.35f);
            }
        }
        return -13420476;
    }

    static enum Kind {
        CLASSIC,
        CRISP,
        SOFT;

    }
}

