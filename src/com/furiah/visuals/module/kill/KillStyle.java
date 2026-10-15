/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.kill;

import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.module.kill.styles.BeamStyle;
import com.furiah.visuals.module.kill.styles.BlackHoleStyle;
import com.furiah.visuals.module.kill.styles.ChainedStyle;
import com.furiah.visuals.module.kill.styles.ConsumedStyle;
import com.furiah.visuals.module.kill.styles.DecapitationStyle;
import com.furiah.visuals.module.kill.styles.DerezzStyle;
import com.furiah.visuals.module.kill.styles.DisintegrateStyle;
import com.furiah.visuals.module.kill.styles.ErasedStyle;
import com.furiah.visuals.module.kill.styles.FateCardStyle;
import com.furiah.visuals.module.kill.styles.FireworkStyle;
import com.furiah.visuals.module.kill.styles.FoldAwayStyle;
import com.furiah.visuals.module.kill.styles.InkWashStyle;
import com.furiah.visuals.module.kill.styles.KnockoutStyle;
import com.furiah.visuals.module.kill.styles.MeltdownStyle;
import com.furiah.visuals.module.kill.styles.OvergrowthStyle;
import com.furiah.visuals.module.kill.styles.RagdollStyle;
import com.furiah.visuals.module.kill.styles.SanctifyStyle;
import com.furiah.visuals.module.kill.styles.ShatterStyle;
import com.furiah.visuals.module.kill.styles.ShockwaveStyle;
import com.furiah.visuals.module.kill.styles.SignalLostStyle;
import com.furiah.visuals.module.kill.styles.SliceStyle;
import com.furiah.visuals.module.kill.styles.SoulAscendStyle;
import com.furiah.visuals.module.kill.styles.TombstoneStyle;
import com.furiah.visuals.module.kill.styles.WindDownStyle;
import com.furiah.visuals.setting.Displayable;
import java.util.Locale;
import java.util.function.Function;

public enum KillStyle implements Displayable
{
    RAGDOLL("Ragdoll", "Goes limp and flies with the killing blow", 2.4f, RagdollStyle::new),
    DECAPITATION("Decapitation", "The head pops off and rolls away", 2.6f, DecapitationStyle::new),
    BEAM("Beam", "Pillar of light, lightning or an orbital laser", 2.3f, BeamStyle::new),
    SHOCKWAVE("Shockwave", "A blast ring throws the body and the ground", 1.9f, ShockwaveStyle::new),
    DISINTEGRATE("Disintegrate", "Crumbles to dust from a burning edge", 3.0f, DisintegrateStyle::new),
    SLICE("Slice", "Blade slashes cut the body in two", 2.6f, SliceStyle::new),
    SHATTER("Shatter", "Freezes into ice, then bursts into shards", 2.5f, ShatterStyle::new),
    SOUL_ASCEND("Soul Ascend", "A glowing soul rises and fades away", 3.4f, SoulAscendStyle::new),
    BLACK_HOLE("Black Hole", "Swallowed by a tiny black hole", 2.8f, BlackHoleStyle::new),
    DEREZZ("Derezz", "Glitches, then breaks into floating voxels", 2.8f, DerezzStyle::new),
    FIREWORK("Firework", "Rockets up and bursts into a firework", 2.7f, FireworkStyle::new),
    TOMBSTONE("Tombstone", "Sinks away as a gravestone rises", 6.1f, TombstoneStyle::new),
    OVERGROWTH("Overgrowth", "Brambles and roses wrap it, then wither away", 2.4f, true, OvergrowthStyle::new, "thorns", "vines", "roses", "overgrown", "bramble", "wither", "gothic"),
    INK_WASH("Ink Wash", "Repainted in ink, then diffuses away", 2.0f, true, InkWashStyle::new, "ink", "wash", "sumi-e", "brush", "painting", "japanese", "seal"),
    FOLD_AWAY("Fold Away", "Folds into a paper crane that flies off", 2.2f, true, FoldAwayStyle::new, "paper", "origami", "fold", "crane", "plane", "cute"),
    SANCTIFY("Sanctify", "Becomes a stained-glass window, then light", 2.4f, true, SanctifyStyle::new, "stained glass", "window", "cathedral", "saint", "holy", "light", "gothic"),
    SIGNAL_LOST("Signal Lost", "Glitches out, then switches off like an old TV", 1.4f, true, SignalLostStyle::new, "glitch", "crt", "signal", "error", "rgb", "digital", "cyber"),
    MELTDOWN("Meltdown", "Melts into a chrome puddle, then a sphere", 2.2f, true, MeltdownStyle::new, "chrome", "liquid", "metal", "melt", "mercury", "y2k"),
    CONSUMED("Consumed", "Charred by black smoke, then crumbles away", 2.0f, true, ConsumedStyle::new, "shadow", "smoke", "dark", "ash", "embers", "char", "consumed"),
    WIND_DOWN("Wind Down", "A brass automaton winds down and falls apart", 2.2f, true, WindDownStyle::new, "clockwork", "brass", "automaton", "gears", "wind-up", "steampunk"),
    FATE_CARD("Fate Card", "Drawn into a tarot card that burns away", 2.0f, true, FateCardStyle::new, "tarot", "card", "fate", "occult", "mystic", "arcana", "portrait"),
    ERASED("Erased", "Sketched in pencil, then rubbed out", 1.8f, true, ErasedStyle::new, "doodle", "sketch", "pencil", "eraser", "erased", "drawing", "cartoon"),
    CHAINED("Chained", "Golden chains drag the body under", 2.2f, true, ChainedStyle::new, "chains", "chained", "gold", "bound", "shackles", "drag"),
    KNOCKOUT("Knockout", "K.O.! Launched into the sky like a cartoon", 1.8f, true, KnockoutStyle::new, "comic", "ko", "knockout", "cartoon", "pop art", "halftone", "launch");

    private final String displayName;
    private final String description;
    private final float seconds;
    private final Function<KillEffectsModule, KillStyleBase> factory;
    private final boolean isNew;
    private final String[] keywords;

    private KillStyle(String displayName, String description, float seconds, Function<KillEffectsModule, KillStyleBase> factory) {
        this(displayName, description, seconds, false, factory, new String[0]);
    }

    private KillStyle(String displayName, String description, float seconds, boolean isNew, Function<KillEffectsModule, KillStyleBase> factory, String ... keywords) {
        this.displayName = displayName;
        this.description = description;
        this.seconds = seconds;
        this.isNew = isNew;
        this.factory = factory;
        this.keywords = keywords;
    }

    @Override
    public String[] keywords() {
        return this.keywords.length == 0 ? null : (String[])this.keywords.clone();
    }

    @Override
    public boolean isNew() {
        return this.isNew;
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
        return String.format(Locale.ROOT, this.seconds < 10.0f ? "%.1f s" : "%.0f s", Float.valueOf(this.seconds));
    }

    KillStyleBase create(KillEffectsModule module) {
        return this.factory.apply(module);
    }
}

