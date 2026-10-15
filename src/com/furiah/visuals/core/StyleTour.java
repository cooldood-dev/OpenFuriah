/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.MovementInput
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.core.TrailsSelfTest;
import com.furiah.visuals.fx.kit.Cards;
import com.furiah.visuals.fx.kit.Glass;
import com.furiah.visuals.fx.kit.Ink;
import com.furiah.visuals.fx.kit.Sketch;
import com.furiah.visuals.fx.kit.Smoke;
import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.widget.StartingLookWidget;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.module.hit.styles.CardFlurryStyle;
import com.furiah.visuals.module.hit.styles.CorruptStyle;
import com.furiah.visuals.module.hit.styles.GearBurstStyle;
import com.furiah.visuals.module.hit.styles.InkSlashStyle;
import com.furiah.visuals.module.hit.styles.MosaicStyle;
import com.furiah.visuals.module.hit.styles.PaperBurstStyle;
import com.furiah.visuals.module.hit.styles.PowStyle;
import com.furiah.visuals.module.hit.styles.QuicksilverStyle;
import com.furiah.visuals.module.hit.styles.ScribbleStyle;
import com.furiah.visuals.module.hit.styles.ShackleStyle;
import com.furiah.visuals.module.hit.styles.ShadowBurstStyle;
import com.furiah.visuals.module.hit.styles.ThornLashStyle;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.module.kill.styles.ChainedStyle;
import com.furiah.visuals.module.kill.styles.ConsumedStyle;
import com.furiah.visuals.module.kill.styles.ErasedStyle;
import com.furiah.visuals.module.kill.styles.FateCardStyle;
import com.furiah.visuals.module.kill.styles.FoldAwayStyle;
import com.furiah.visuals.module.kill.styles.InkWashStyle;
import com.furiah.visuals.module.kill.styles.KnockoutStyle;
import com.furiah.visuals.module.kill.styles.MeltdownStyle;
import com.furiah.visuals.module.kill.styles.OvergrowthStyle;
import com.furiah.visuals.module.kill.styles.SanctifyStyle;
import com.furiah.visuals.module.kill.styles.SignalLostStyle;
import com.furiah.visuals.module.kill.styles.WindDownStyle;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.module.landing.styles.BadSectorStyle;
import com.furiah.visuals.module.landing.styles.BrambleBloomStyle;
import com.furiah.visuals.module.landing.styles.CardSpreadStyle;
import com.furiah.visuals.module.landing.styles.CathedralLightStyle;
import com.furiah.visuals.module.landing.styles.ChainSlamStyle;
import com.furiah.visuals.module.landing.styles.ChromeSplashStyle;
import com.furiah.visuals.module.landing.styles.ClockfaceStyle;
import com.furiah.visuals.module.landing.styles.InkBlotStyle;
import com.furiah.visuals.module.landing.styles.PopUpStyle;
import com.furiah.visuals.module.landing.styles.ShadowPoolStyle;
import com.furiah.visuals.module.landing.styles.SketchRingsStyle;
import com.furiah.visuals.module.landing.styles.ThudStyle;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.module.trails.styles.BrushstrokeStyle;
import com.furiah.visuals.module.trails.styles.CardTrailStyle;
import com.furiah.visuals.module.trails.styles.CartoonDustStyle;
import com.furiah.visuals.module.trails.styles.CogsStyle;
import com.furiah.visuals.module.trails.styles.DatamoshStyle;
import com.furiah.visuals.module.trails.styles.DoodleLineStyle;
import com.furiah.visuals.module.trails.styles.GildedChainStyle;
import com.furiah.visuals.module.trails.styles.MercuryStyle;
import com.furiah.visuals.module.trails.styles.PaperTrailStyle;
import com.furiah.visuals.module.trails.styles.RosePathStyle;
import com.furiah.visuals.module.trails.styles.StainedGlassStyle;
import com.furiah.visuals.module.trails.styles.WraithStyle;
import com.furiah.visuals.render.look.BodyLookShader;
import com.furiah.visuals.render.look.EraseShader;
import com.furiah.visuals.render.look.GlassCells;
import com.furiah.visuals.render.look.LineArt;
import com.furiah.visuals.render.look.Portrait;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovementInput;

final class StyleTour {
    private static final double SPOT_X = 0.5;
    private static final double SPOT_Y = 4.0;
    private static final double SPOT_Z = 0.5;
    private static final float[] TIMELINE = new float[]{0.1f, 0.25f, 0.4f, 0.55f, 0.7f, 0.85f};
    private static final float[] CRIT_TIMELINE = new float[]{0.3f, 0.5f, 0.75f};
    private static final float[] SLOW_TIMELINE = new float[]{0.06f, 0.13f, 0.2f};
    private static final int COST_HITS = 6;
    private static final List<Act> ACTS = new ArrayList<Act>();
    private static int next;
    private static boolean built;
    private static double costSum;
    private static double costWorst;
    private static int costFrames;
    private static int pillarX;
    private static int pillarY;
    private static int pillarZ;
    private static double dummyX;
    private static double dummyY;
    private static double dummyZ;
    private static float dummyYaw;
    private static final double KILL_X = 0.5;
    private static final double KILL_Z = 3.5;
    private static final float[] KILL_TIMELINE;
    private static final float[] KILL_CRIT;
    private static boolean farKill;
    private static boolean portraitsOff;
    private static final double LAND_X = 0.5;
    private static final double LAND_Z = 3.5;
    private static final float LAND_PITCH = 34.0f;
    private static final float[] LAND_TIMELINE;
    private static final float NORMAL_FALL = 1.25f;
    private static boolean farLanding;
    private static boolean stepsPlaced;
    private static boolean pondPlaced;
    private static final TrailsSelfTest.TestInput WALK;
    private static MovementInput walkBefore;
    private static int trailTicks;
    private static boolean ceilingPlaced;
    private static boolean lookingUp;

    private StyleTour() {
    }

    static int step(Minecraft mc, String only) {
        if (!built) {
            built = true;
            StyleTour.build(only.length() > 3 ? only.substring(3).toLowerCase(Locale.ROOT) : "");
        }
        if (next >= ACTS.size()) {
            return -1;
        }
        return ACTS.get(next++).run(mc);
    }

    private static HitEffectModule hits() {
        return (HitEffectModule)FuriahsVisuals.instance.getModules().get("hit_effect");
    }

    private static void build(final String id) {
        final ArrayList<HitStyle> styles = new ArrayList<HitStyle>();
        for (HitStyle s : HitStyle.values()) {
            if (!s.isNew() || !id.equals("hit") && !s.name().toLowerCase(Locale.ROOT).equals(id)) continue;
            styles.add(s);
        }
        final ArrayList<KillStyle> killStyles = new ArrayList<KillStyle>();
        for (KillStyle s : KillStyle.values()) {
            if (!s.isNew() || !id.equals("kill") && !s.name().toLowerCase(Locale.ROOT).equals(id)) continue;
            killStyles.add(s);
        }
        final ArrayList<LandingStyle> landStyles = new ArrayList<LandingStyle>();
        for (LandingStyle s : LandingStyle.values()) {
            if (!s.isNew() || !id.equals("landing") && !s.name().toLowerCase(Locale.ROOT).equals(id)) continue;
            landStyles.add(s);
        }
        final ArrayList<TrailStyle> trailStyles = new ArrayList<TrailStyle>();
        for (TrailStyle s : TrailStyle.values()) {
            if (!s.isNew() || !id.equals("trails") && !s.name().toLowerCase(Locale.ROOT).equals(id)) continue;
            trailStyles.add(s);
        }
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.calm(mc);
                SelfTest.stopFlying(mc);
                SelfTest.command(mc, "/time set 6000");
                SelfTest.command(mc, "/weather clear 1000000");
                SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f 0 8", 0.5, 4.0, 0.5));
                return 20;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.buildBackdrop(mc);
                for (String other : new String[]{"target_aura", "kill_effects", "landing_impact", "trails"}) {
                    Module m = FuriahsVisuals.instance.getModules().get(other);
                    if (m == null) continue;
                    m.setEnabled(false);
                }
                HitEffectModule hits = StyleTour.hits();
                hits.resetToDefaults();
                hits.setEnabled(true);
                hits.trigger.set(HitEffectModule.Trigger.EVERY_ATTACK);
                SelfTest.aim(mc, 0.0f, 8.0f);
                TestDummy.spawn(mc);
                SelfTest.report("fx tour: " + (styles.isEmpty() && killStyles.isEmpty() && landStyles.isEmpty() && trailStyles.isEmpty() ? "no new style called \"" + id + "\"" : styles.size() + killStyles.size() + landStyles.size() + trailStyles.size() + " style(s): " + styles + killStyles + landStyles + trailStyles));
                return 20;
            }
        });
        for (HitStyle s : styles) {
            StyleTour.hitTour(s);
        }
        if (!killStyles.isEmpty()) {
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    StyleTour.hits().setEnabled(false);
                    KillEffectsModule k = StyleTour.kills();
                    k.resetToDefaults();
                    k.setEnabled(true);
                    k.slowmo.set(false);
                    k.marker.set(false);
                    k.islandNotice.set(false);
                    k.pulse.set(false);
                    EntityOtherPlayerMP d = TestDummy.get();
                    if (d != null) {
                        TestDummy.place(4.5, d.field_70163_u, 6.5, 180.0f);
                    }
                    return 10;
                }
            });
            for (KillStyle s : killStyles) {
                StyleTour.killTour(s);
            }
        }
        if (!landStyles.isEmpty()) {
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    StyleTour.hits().setEnabled(false);
                    StyleTour.kills().setEnabled(false);
                    LandingImpactModule l = StyleTour.landings();
                    l.resetToDefaults();
                    l.setEnabled(true);
                    l.showFor.set(LandingImpactModule.ShowFor.ALL_PLAYERS);
                    EntityOtherPlayerMP d = TestDummy.get();
                    if (d != null) {
                        TestDummy.place(4.5, d.field_70163_u, 6.5, 180.0f);
                    }
                    return 10;
                }
            });
            for (LandingStyle s : landStyles) {
                StyleTour.landTour(s);
            }
        }
        if (!trailStyles.isEmpty()) {
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    StyleTour.hits().setEnabled(false);
                    StyleTour.kills().setEnabled(false);
                    StyleTour.landings().setEnabled(false);
                    TrailsModule t = StyleTour.trails();
                    t.resetToDefaults();
                    t.setEnabled(true);
                    EntityOtherPlayerMP d = TestDummy.get();
                    if (d != null) {
                        TestDummy.place(4.5, d.field_70163_u, 6.5, 180.0f);
                    }
                    walkBefore = mc.field_71439_g.field_71158_b;
                    mc.field_71439_g.field_71158_b = WALK;
                    return 10;
                }
            });
            for (TrailStyle s : trailStyles) {
                StyleTour.trailTour(s);
            }
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    StyleTour.walk(0.0f, 0.0f);
                    WALK.jumpOn = false;
                    if (walkBefore != null) {
                        mc.field_71439_g.field_71158_b = walkBefore;
                    }
                    mc.field_71439_g.func_70031_b(false);
                    mc.field_71474_y.field_74320_O = 0;
                    return 2;
                }
            });
        }
    }

    private static void hitTour(final HitStyle type) {
        final HitStyleBase style = StyleTour.hits().getStyle(type);
        final String id = type.name().toLowerCase(Locale.ROOT);
        final float life = style.baseSeconds();
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                HitEffectModule hits = StyleTour.hits();
                hits.style.set(type);
                hits.onWorldChange();
                StyleTour.defaults(style);
                SelfTest.goTo(mc, 0.0, 0.0, -3.0);
                mc.field_71456_v.func_146158_b().func_146231_a();
                SelfTest.report(String.format(Locale.ROOT, "fx %s: %s, %s %.2f s, %d settings", id, type.displayName(), type.lifecycle().tag(), Float.valueOf(life), style.getSettings().size()));
                return 10;
            }
        });
        StyleTour.timeline(type, id + "_t", false, TIMELINE, life);
        StyleTour.timeline(type, id + "_crit_t", true, CRIT_TIMELINE, life);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.hits().duration.set(2.0);
                StyleTour.hits().speed.set(0.5);
                return 2;
            }
        });
        StyleTour.timeline(type, id + "_slow_t", false, SLOW_TIMELINE, life * 2.0f);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.defaults(style);
                return 2;
            }
        });
        StyleTour.direction(type, id + "_from_left", -3.0, 0.0, 0.0, 0.4, 0.6, -3.6, false, 0.45f, life);
        StyleTour.direction(type, id + "_crit_from_above_side", 0.0, 2.3, -1.4, 3.6, 0.6, 0.4, true, 0.45f, life);
        StyleTour.direction(type, id + "_from_front_side", 0.0, 0.0, -3.0, 3.6, 0.6, 0.4, false, 0.45f, life);
        StyleTour.direction(type, id + "_from_right", 3.0, 0.0, 0.0, -0.4, 0.6, -3.6, false, 0.45f, life);
        StyleTour.fromBelow(id + "_from_below", false, 0.45f, life);
        StyleTour.fromBelow(id + "_crit_from_below", true, 0.45f, life);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.defaults(style);
                StyleTour.hits().bodyTint.set(true);
                SelfTest.goTo(mc, 0.0, 0.0, -1.2);
                return 8;
            }
        });
        StyleTour.shot(type, id + "_tint_close", false, 0.4f, life);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.hits().bodyTint.set(false);
                SelfTest.goTo(mc, 0.0, 0.0, -3.0);
                return 8;
            }
        });
        for (final Variation v : StyleTour.variations(style)) {
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    StyleTour.defaults(style);
                    v.set.run();
                    SelfTest.goTo(mc, 0.0, 0.0, -3.0);
                    return 6;
                }
            });
            if (v.twice) {
                ACTS.add(new Act(){

                    @Override
                    public int run(Minecraft mc) {
                        StyleTour.play(mc, v.crit);
                        return 4;
                    }
                });
                ACTS.add(new Act(){

                    @Override
                    public int run(Minecraft mc) {
                        SelfTest.lookAtDummy(mc);
                        StyleTour.hits().playTest(mc, v.crit);
                        return Math.max(1, Math.round(life * v.at * 20.0f) - 1);
                    }
                });
                ACTS.add(new Act(){

                    @Override
                    public int run(Minecraft mc) {
                        SelfTest.screenshot(mc, "fx_" + id + "_" + v.name);
                        StyleTour.describe(id + "_" + v.name);
                        return StyleTour.ticksAfter(life);
                    }
                });
                continue;
            }
            StyleTour.shot(type, id + "_" + v.name, v.crit, v.at, life);
        }
        for (Object look : (Object)new int[]{0, 2}) {
            ACTS.add(new Act((int)look){
                final /* synthetic */ int val$look;
                {
                    this.val$look = n;
                }

                @Override
                public int run(Minecraft mc) {
                    StyleTour.defaults(style);
                    StyleTour.apply(style, this.val$look);
                    return 4;
                }
            });
            StyleTour.shot(type, id + (look == false ? "_look_subtle" : "_look_intense"), false, 0.45f, life);
        }
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.defaults(style);
                StyleTour.hits().keepVisible.set(false);
                return 4;
            }
        });
        StyleTour.shot(type, id + "_keep_off", false, 0.4f, life);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.hits().keepVisible.set(true);
                return 2;
            }
        });
        if (StyleTour.dark(type)) {
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    SelfTest.command(mc, "/time set 18000");
                    return 30;
                }
            });
            StyleTour.shot(type, id + "_night", false, 0.35f, life);
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    SelfTest.command(mc, "/time set 6000");
                    return 30;
                }
            });
        }
        StyleTour.cost(type, id, false, life);
        StyleTour.cost(type, id, true, life);
        StyleTour.rapid(id, life);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.defaults(style);
                return 4;
            }
        });
    }

    private static boolean dark(HitStyle type) {
        return type == HitStyle.INK_SLASH || type == HitStyle.THORN_LASH || type == HitStyle.SHADOW_BURST || type == HitStyle.SCRIBBLE;
    }

    private static void timeline(HitStyle type, String name, boolean crit, float[] at, float life) {
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.goTo(mc, 0.0, 0.0, -3.0);
                return 8;
            }
        });
        for (float a : at) {
            StyleTour.shot(type, String.format(Locale.ROOT, "%s%02d", name, Math.round(a * 100.0f)), crit, a, life);
        }
    }

    private static void direction(HitStyle type, final String name, final double ax, final double ay, final double az, final double cx, final double cy, final double cz, final boolean crit, final float at, final float life) {
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.goTo(mc, ax, ay, az);
                return 8;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.play(mc, crit);
                SelfTest.goTo(mc, cx, cy, cz);
                return Math.max(1, Math.round(life * at * 20.0f) - 1);
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.screenshot(mc, "fx_" + name);
                StyleTour.describe(name);
                SelfTest.goTo(mc, 0.0, 0.0, -3.0);
                return StyleTour.ticksAfter(life);
            }
        });
    }

    private static void shot(HitStyle type, final String name, final boolean crit, final float at, final float life) {
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.play(mc, crit);
                return Math.max(1, Math.round(life * at * 20.0f) - 1);
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.screenshot(mc, "fx_" + name);
                StyleTour.describe(name);
                return StyleTour.ticksAfter(life);
            }
        });
    }

    private static void cost(HitStyle type, final String id, final boolean crit, final float life) {
        int frames = Math.round(life * 20.0f);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                costSum = 0.0;
                costWorst = 0.0;
                costFrames = 0;
                return 1;
            }
        });
        for (int h = 0; h < 6; ++h) {
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    StyleTour.play(mc, crit);
                    return 1;
                }
            });
            for (int t = 0; t < frames; ++t) {
                ACTS.add(new Act(){

                    @Override
                    public int run(Minecraft mc) {
                        double ms = StyleTour.hits().getRenderMillis();
                        costSum = costSum + ms;
                        costWorst = Math.max(costWorst, ms);
                        costFrames++;
                        return 1;
                    }
                });
            }
        }
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                double avg = costFrames == 0 ? 0.0 : costSum / (double)costFrames;
                SelfTest.report(String.format(Locale.ROOT, "fx %s cost%s: %.3f ms a frame on average, %.3f at worst (%d ticks of %d hits; budget 0.2)", id, crit ? " (crit)" : "", avg, costWorst, costFrames, 6));
                return StyleTour.ticksAfter(life);
            }
        });
    }

    private static void fromBelow(final String name, final boolean crit, final float at, final float life) {
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                EntityOtherPlayerMP d = TestDummy.get();
                if (d == null) {
                    return 1;
                }
                dummyX = d.field_70165_t;
                dummyY = d.field_70163_u;
                dummyZ = d.field_70161_v;
                dummyYaw = d.field_70177_z;
                pillarX = MathHelper.func_76128_c((double)d.field_70165_t);
                pillarY = MathHelper.func_76128_c((double)(d.field_70163_u + 0.01));
                pillarZ = MathHelper.func_76128_c((double)d.field_70161_v);
                SelfTest.command(mc, String.format(Locale.ROOT, "/setblock %d %d %d stone", pillarX, pillarY, pillarZ));
                SelfTest.command(mc, String.format(Locale.ROOT, "/setblock %d %d %d stone", pillarX, pillarY + 1, pillarZ));
                TestDummy.place(dummyX, pillarY + 2, dummyZ, dummyYaw);
                return 6;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.goTo(mc, 0.0, -2.0, -2.2);
                return 10;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.play(mc, crit);
                return Math.max(1, Math.round(life * at * 20.0f) - 1);
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.screenshot(mc, "fx_" + name);
                StyleTour.describe(name);
                return StyleTour.ticksAfter(life);
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.command(mc, String.format(Locale.ROOT, "/setblock %d %d %d air", pillarX, pillarY + 1, pillarZ));
                SelfTest.command(mc, String.format(Locale.ROOT, "/setblock %d %d %d air", pillarX, pillarY, pillarZ));
                TestDummy.place(dummyX, dummyY, dummyZ, dummyYaw);
                return 6;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.goTo(mc, 0.0, 0.0, -3.0);
                return 8;
            }
        });
    }

    private static void rapid(final String id, final float life) {
        int ticks = 40;
        final int[] most = new int[1];
        final int[] started = new int[1];
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.hits().onWorldChange();
                costSum = 0.0;
                costWorst = 0.0;
                costFrames = 0;
                most[0] = 0;
                started[0] = StyleTour.hits().getSpawnCount();
                return 1;
            }
        });
        for (int t = 0; t < 40; ++t) {
            final boolean hit = t * 3 % 4 < 3;
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    double ms = StyleTour.hits().getRenderMillis();
                    costSum = costSum + ms;
                    costWorst = Math.max(costWorst, ms);
                    costFrames++;
                    most[0] = Math.max(most[0], StyleTour.hits().runningForTest());
                    if (hit) {
                        SelfTest.lookAtDummy(mc);
                        StyleTour.hits().playTest(mc, false);
                    }
                    return 1;
                }
            });
        }
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                double avg = costFrames == 0 ? 0.0 : costSum / (double)costFrames;
                SelfTest.report(String.format(Locale.ROOT, "fx %s at 15 hits a second: %.3f ms a frame on average, %.3f at worst (%d hits started, at most %d running; %s, Max Per Target %d)", id, avg, costWorst, StyleTour.hits().getSpawnCount() - started[0], most[0], StyleTour.hits().again.get().displayName(), StyleTour.hits().maxPerTarget.getInt()));
                return StyleTour.ticksAfter(life);
            }
        });
    }

    private static void play(Minecraft mc, boolean crit) {
        HitEffectModule hits = StyleTour.hits();
        hits.onWorldChange();
        SelfTest.lookAtDummy(mc);
        hits.playTest(mc, crit);
    }

    private static void describe(String shot) {
        HitFx fx = StyleTour.hits().newestForTest();
        String state = fx == null ? "no hit running" : fx.style.stateForTest(fx);
        SelfTest.report(String.format(Locale.ROOT, "fx %s: %s", shot, state == null ? "(no state)" : state));
    }

    private static int ticksAfter(float life) {
        return Math.round(life * 20.0f) + 6;
    }

    private static KillEffectsModule kills() {
        return (KillEffectsModule)FuriahsVisuals.instance.getModules().get("kill_effects");
    }

    private static void kill(boolean crit) {
        KillFx fx;
        KillEffectsModule k = StyleTour.kills();
        k.onWorldChange();
        k.copyKillForTest(0.5, 4.0, 3.5, 180.0f, -7, crit);
        if (farKill && (fx = StyleTour.newestKill()) != null) {
            fx.lod = true;
        }
    }

    private static KillFx newestKill() {
        List<KillFx> list = StyleTour.kills().getEffectsForTest();
        return list.isEmpty() ? null : list.get(list.size() - 1);
    }

    private static void toSpot(Minecraft mc) {
        SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f 0 12", 0.5, 4.0, 0.5));
    }

    private static void killTour(final KillStyle type) {
        final KillStyleBase style = StyleTour.kills().getStyle(type);
        final String id = type.name().toLowerCase(Locale.ROOT);
        final float[] life = new float[]{2.0f};
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                KillEffectsModule k = StyleTour.kills();
                k.style.set(type);
                k.onWorldChange();
                StyleTour.killDefaults(style);
                StyleTour.toSpot(mc);
                mc.field_71456_v.func_146158_b().func_146231_a();
                StyleTour.kill(false);
                KillFx fx = StyleTour.newestKill();
                life[0] = fx == null ? 2.0f : fx.styleSeconds;
                k.onWorldChange();
                SelfTest.report(String.format(Locale.ROOT, "fx %s: %s, %.2f s, %d settings", id, type.displayName(), Float.valueOf(life[0]), style.getSettings().size()));
                return 10;
            }
        });
        StyleTour.killTimeline(id + "_t", false, KILL_TIMELINE, life, 1.0f);
        StyleTour.killTimeline(id + "_crit_t", true, KILL_CRIT, life, 1.0f);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.kills().speed.set(0.5);
                return 2;
            }
        });
        StyleTour.killTimeline(id + "_slow_t", false, new float[]{0.05f, 0.12f}, life, 2.0f);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.killDefaults(style);
                SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f 90 12", 3.7, 4.0, 3.5));
                return 8;
            }
        });
        StyleTour.killShot(id + "_side", false, 0.5f, life, 1.0f);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.toSpot(mc);
                return 8;
            }
        });
        for (final KillVariation v : StyleTour.killVariations(style)) {
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    StyleTour.killDefaults(style);
                    v.set.run();
                    return 4;
                }
            });
            StyleTour.killShot(id + "_" + v.name, v.crit, v.at, life, 1.0f);
        }
        for (Object look : (Object)new int[]{0, 2}) {
            ACTS.add(new Act((int)look){
                final /* synthetic */ int val$look;
                {
                    this.val$look = n;
                }

                @Override
                public int run(Minecraft mc) {
                    StyleTour.killDefaults(style);
                    SliderSetting size = StyleTour.kills().size;
                    size.set(StartingLookWidget.value(size, this.val$look));
                    for (SliderSetting s : style.lookTargets()) {
                        s.set(StartingLookWidget.value(s, this.val$look));
                    }
                    return 4;
                }
            });
            StyleTour.killShot(id + (look == false ? "_look_subtle" : "_look_intense"), false, 0.5f, life, 1.0f);
        }
        if (StyleTour.darkKill(type)) {
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    StyleTour.killDefaults(style);
                    SelfTest.command(mc, "/time set 18000");
                    return 30;
                }
            });
            StyleTour.killShot(id + "_night", false, 0.3f, life, 1.0f);
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    SelfTest.command(mc, "/time set 6000");
                    return 30;
                }
            });
        }
        StyleTour.killCost(id, false, life, 1);
        StyleTour.killCost(id, true, life, 1);
        StyleTour.killCost(id, false, life, 4);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.killDefaults(style);
                return 4;
            }
        });
    }

    private static boolean darkKill(KillStyle type) {
        return type == KillStyle.INK_WASH || type == KillStyle.CONSUMED || type == KillStyle.OVERGROWTH || type == KillStyle.ERASED;
    }

    private static void killTimeline(String name, boolean crit, float[] at, float[] life, float scale) {
        for (float a : at) {
            StyleTour.killShot(String.format(Locale.ROOT, "%s%02d", name, Math.round(a * 100.0f)), crit, a, life, scale);
        }
    }

    private static void killShot(final String name, final boolean crit, final float at, final float[] life, final float scale) {
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.kill(crit);
                return Math.max(1, Math.round(life[0] * scale * at * 20.0f) - 1);
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.screenshot(mc, "fx_" + name);
                KillFx fx = StyleTour.newestKill();
                String state = fx == null ? "no kill running" : fx.style.stateForTest(fx);
                SelfTest.report(String.format(Locale.ROOT, "fx %s: t %.2f of %.2f s; %s; you at %.2f %.2f %.2f (%.0f, %.0f), moving %.2f %.2f %.2f, hurt %d, health %.0f, view %s", name, Float.valueOf(fx == null ? 0.0f : fx.t), Float.valueOf(fx == null ? 0.0f : fx.total), state == null ? "(no state)" : state, mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u, mc.field_71439_g.field_70161_v, Float.valueOf(mc.field_71439_g.field_70177_z), Float.valueOf(mc.field_71439_g.field_70125_A), mc.field_71439_g.field_70159_w, mc.field_71439_g.field_70181_x, mc.field_71439_g.field_70179_y, mc.field_71439_g.field_70737_aN, Float.valueOf(mc.field_71439_g.func_110143_aJ()), mc.func_175606_aa() == mc.field_71439_g ? "yours" : String.valueOf(mc.func_175606_aa())));
                return Math.round(life[0] * scale * 20.0f) + 8;
            }
        });
    }

    private static void killCost(final String id, final boolean crit, final float[] life, final int count) {
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                KillEffectsModule k = StyleTour.kills();
                k.onWorldChange();
                k.resetCostForTest();
                for (int i = 0; i < count; ++i) {
                    double dx = count == 1 ? 0.0 : ((double)i - (double)(count - 1) / 2.0) * 1.6;
                    k.copyKillForTest(0.5 + dx, 4.0, 3.5 + (double)(i % 2) * 0.8, 180.0f, -20 - i, crit);
                }
                return Math.round(life[0] * 20.0f) + 4;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                KillEffectsModule k = StyleTour.kills();
                SelfTest.report(String.format(Locale.ROOT, "fx %s cost%s%s: %.3f ms a frame on average, %.3f at worst; setup %.2f ms (budgets 1.5 ms, setup 2 ms)", id, crit ? " (crit)" : "", count > 1 ? " (" + count + " at once)" : "", Float.valueOf(k.averageCostForTest()), Float.valueOf(k.peakCostForTest()), Float.valueOf(k.getLastSetupMillis())));
                k.onWorldChange();
                return 6;
            }
        });
    }

    private static void killDefaults(KillStyleBase style) {
        FuriahsVisuals.instance.getReduceFlashing().set(false);
        for (Setting s : style.getSettings()) {
            s.reset();
        }
        KillEffectsModule k = StyleTour.kills();
        for (Setting s : new Setting[]{k.size, k.speed, k.intensity, k.opacity, k.bodyEnd, k.linger}) {
            s.reset();
        }
        k.slowmo.set(false);
        farKill = false;
        if (ceilingPlaced) {
            StyleTour.ceiling(false);
        }
        if (lookingUp) {
            StyleTour.lookUp(false);
        }
        LineArt.forceFallbackForTest(false);
        EraseShader.forceFallbackForTest(false);
        GlassCells.forceFallbackForTest(false);
        BodyLookShader.forceFallbackForTest(false);
        if (portraitsOff) {
            portraitsOff = false;
            Portrait.failForTest(false);
        }
    }

    private static List<KillVariation> killVariations(KillStyleBase style) {
        ArrayList<KillVariation> list = new ArrayList<KillVariation>();
        Runnable none = () -> {};
        if (style instanceof ChainedStyle) {
            ChainedStyle s = (ChainedStyle)style;
            list.add(new KillVariation("bursting", false, 0.06f, none));
            list.add(new KillVariation("taut", false, 0.26f, none));
            list.add(new KillVariation("kneeling", false, 0.4f, none));
            list.add(new KillVariation("dragged", false, 0.66f, none));
            list.add(new KillVariation("closing", false, 0.86f, none));
            list.add(new KillVariation("chains_6_links_150", false, 0.4f, () -> {
                s.chains.set(6.0);
                s.linkSize.set(150.0);
            }));
            list.add(new KillVariation("chains_2_links_50", false, 0.4f, () -> {
                s.chains.set(2.0);
                s.linkSize.set(50.0);
            }));
            list.add(new KillVariation("no_kneel", false, 0.45f, () -> s.kneel.set(false)));
            list.add(new KillVariation("no_ring", false, 0.66f, () -> s.groundRing.set(false)));
            list.add(new KillVariation("pull_200", false, 0.66f, () -> s.pullSpeed.set(200.0)));
            list.add(new KillVariation("chrome", false, 0.4f, () -> s.material.set(Material.CHROME)));
            list.add(new KillVariation("crit_ring", true, 0.8f, none));
        } else if (style instanceof InkWashStyle) {
            InkWashStyle s = (InkWashStyle)style;
            list.add(new KillVariation("sweeping", false, 0.1f, none));
            list.add(new KillVariation("painting", false, 0.3f, none));
            list.add(new KillVariation("stamped", false, 0.43f, none));
            list.add(new KillVariation("diffusing", false, 0.62f, none));
            list.add(new KillVariation("levels_2_no_grain", false, 0.3f, () -> {
                s.levels.set(2.0);
                s.grain.set(false);
            }));
            list.add(new KillVariation("levels_5_outline_200", false, 0.3f, () -> {
                s.levels.set(5.0);
                s.outline.set(200.0);
            }));
            list.add(new KillVariation("seal_pine", false, 0.43f, () -> s.sealDesign.set(Ink.SealDesign.PINE)));
            list.add(new KillVariation("no_seal", false, 0.43f, () -> s.sealOn.set(false)));
            list.add(new KillVariation("diffuse_200", false, 0.62f, () -> s.diffuseSpeed.set(200.0)));
            list.add(new KillVariation("crit_stroke", true, 0.36f, none));
        } else if (style instanceof ConsumedStyle) {
            ConsumedStyle s = (ConsumedStyle)style;
            list.add(new KillVariation("smoke_rising", false, 0.1f, none));
            list.add(new KillVariation("charring", false, 0.3f, none));
            list.add(new KillVariation("charred", false, 0.39f, none));
            list.add(new KillVariation("crumbling", false, 0.55f, none));
            list.add(new KillVariation("mist", false, 0.85f, none));
            list.add(new KillVariation("density_100_embers_100", false, 0.5f, () -> {
                s.density.set(100.0);
                s.emberAmount.set(100.0);
            }));
            list.add(new KillVariation("density_0_embers_0", false, 0.5f, () -> {
                s.density.set(0.0);
                s.emberAmount.set(0.0);
            }));
            list.add(new KillVariation("crumble_200", false, 0.5f, () -> s.crumbleSpeed.set(200.0)));
            list.add(new KillVariation("no_mist", false, 0.75f, () -> s.groundMist.set(false)));
            list.add(new KillVariation("edge_light_on", false, 0.45f, () -> s.edgeLight.set(Smoke.EdgeLight.ON)));
            list.add(new KillVariation("crit_flare", true, 0.375f, none));
        } else if (style instanceof FateCardStyle) {
            FateCardStyle s = (FateCardStyle)style;
            list.add(new KillVariation("rising", false, 0.08f, none));
            list.add(new KillVariation("drawing_in", false, 0.26f, none));
            list.add(new KillVariation("portrait", false, 0.37f, none));
            list.add(new KillVariation("turning", false, 0.47f, none));
            list.add(new KillVariation("flipped", false, 0.74f, none));
            list.add(new KillVariation("burning", false, 0.86f, none));
            list.add(new KillVariation("fly", false, 0.86f, () -> s.exit.set(FateCardStyle.Exit.FLY)));
            list.add(new KillVariation("shuffle", false, 0.8f, () -> s.exit.set(FateCardStyle.Exit.SHUFFLE)));
            list.add(new KillVariation("shuffle_riffle", false, 0.89f, () -> s.exit.set(FateCardStyle.Exit.SHUFFLE)));
            list.add(new KillVariation("floral_numeral", false, 0.37f, () -> {
                s.design.set(Cards.Design.FLORAL);
                s.title.set(FateCardStyle.Title.NUMERAL);
            }));
            list.add(new KillVariation("minimal_silver_no_title", false, 0.37f, () -> {
                s.design.set(Cards.Design.MINIMAL);
                s.foil.set(Cards.Foil.SILVER);
                s.title.set(FateCardStyle.Title.NONE);
            }));
            list.add(new KillVariation("full_color", false, 0.37f, () -> s.picture.set(FateCardStyle.Picture.FULL_COLOR)));
            list.add(new KillVariation("line_art_fallback", false, 0.37f, () -> LineArt.forceFallbackForTest(true)));
            list.add(new KillVariation("no_portrait", false, 0.37f, () -> {
                portraitsOff = true;
                Portrait.failForTest(true);
            }));
            list.add(new KillVariation("far", false, 0.37f, () -> {
                farKill = true;
            }));
            list.add(new KillVariation("size_150", false, 0.37f, () -> s.cardSize.set(150.0)));
            list.add(new KillVariation("size_50", false, 0.37f, () -> s.cardSize.set(50.0)));
            list.add(new KillVariation("crit_gold", true, 0.57f, none));
            list.add(new KillVariation("crit_gold_flip", true, 0.72f, none));
        } else if (style instanceof KnockoutStyle) {
            KnockoutStyle s = (KnockoutStyle)style;
            list.add(new KillVariation("toon", false, 0.06f, none));
            list.add(new KillVariation("slam", false, 0.17f, none));
            list.add(new KillVariation("shake", false, 0.28f, none));
            list.add(new KillVariation("launched", false, 0.45f, none));
            list.add(new KillVariation("tiny", false, 0.72f, none));
            list.add(new KillVariation("twinkle", false, 0.86f, none));
            list.add(new KillVariation("tiny_up", false, 0.72f, () -> StyleTour.lookUp(true)));
            list.add(new KillVariation("twinkle_up", false, 0.86f, () -> StyleTour.lookUp(true)));
            list.add(new KillVariation("custom_word", false, 0.3f, () -> {
                s.word.set(KnockoutStyle.Word.CUSTOM);
                s.custom.set("BOOM!");
            }));
            list.add(new KillVariation("no_launch_flop", false, 0.5f, () -> s.launch.set(false)));
            list.add(new KillVariation("no_launch_stars", false, 0.85f, () -> s.launch.set(false)));
            list.add(new KillVariation("no_halftone_outline_200", false, 0.3f, () -> {
                s.halftone.set(false);
                s.outlineWidth.set(200.0);
            }));
            list.add(new KillVariation("outline_50", false, 0.3f, () -> s.outlineWidth.set(50.0)));
            list.add(new KillVariation("no_twinkle", false, 0.86f, () -> s.twinkle.set(false)));
            list.add(new KillVariation("ceiling", false, 0.6f, () -> StyleTour.ceiling(true)));
            list.add(new KillVariation("crit_ring", true, 0.3f, none));
            list.add(new KillVariation("crit_word", true, 0.22f, none));
        } else if (style instanceof MeltdownStyle) {
            MeltdownStyle s = (MeltdownStyle)style;
            list.add(new KillVariation("sweeping", false, 0.09f, none));
            list.add(new KillVariation("statue", false, 0.27f, none));
            list.add(new KillVariation("melting", false, 0.42f, none));
            list.add(new KillVariation("slumped", false, 0.6f, none));
            list.add(new KillVariation("rippling", false, 0.72f, none));
            list.add(new KillVariation("sphere", false, 0.86f, none));
            list.add(new KillVariation("bounce", false, 0.9f, none));
            list.add(new KillVariation("gold", false, 0.42f, () -> s.material.set(Material.GOLD)));
            list.add(new KillVariation("custom_tint", false, 0.42f, () -> {
                s.material.set(Material.CUSTOM);
                s.color.setColorA(-37990);
            }));
            list.add(new KillVariation("melt_200", false, 0.5f, () -> s.meltSpeed.set(200.0)));
            list.add(new KillVariation("puddle_150_droplets_8", false, 0.72f, () -> {
                s.puddleSize.set(150.0);
                s.droplets.set(8.0);
            }));
            list.add(new KillVariation("puddle_50_droplets_0", false, 0.72f, () -> {
                s.puddleSize.set(50.0);
                s.droplets.set(0.0);
            }));
            list.add(new KillVariation("low", false, 0.5f, () -> s.quality.set(MeltdownStyle.Quality.LOW)));
            list.add(new KillVariation("high", false, 0.5f, () -> s.quality.set(MeltdownStyle.Quality.HIGH)));
            list.add(new KillVariation("far", false, 0.5f, () -> {
                farKill = true;
            }));
            list.add(new KillVariation("crit_glint", true, 0.29f, none));
            list.add(new KillVariation("crit_crown", true, 0.66f, none));
        } else if (style instanceof WindDownStyle) {
            WindDownStyle s = (WindDownStyle)style;
            list.add(new KillVariation("sweeping", false, 0.09f, none));
            list.add(new KillVariation("automaton", false, 0.25f, none));
            list.add(new KillVariation("winding", false, 0.42f, none));
            list.add(new KillVariation("twitch", false, 0.46f, none));
            list.add(new KillVariation("falling", false, 0.66f, none));
            list.add(new KillVariation("settled", false, 0.97f, none));
            list.add(new KillVariation("no_gears_no_key", false, 0.3f, () -> {
                s.gears.set(false);
                s.key.set(false);
            }));
            list.add(new KillVariation("pieces_40_scatter_100", false, 0.75f, () -> {
                s.pieces.set(40.0);
                s.scatter.set(100.0);
            }));
            list.add(new KillVariation("pieces_10_scatter_0", false, 0.75f, () -> {
                s.pieces.set(10.0);
                s.scatter.set(0.0);
            }));
            list.add(new KillVariation("silver", false, 0.3f, () -> s.material.set(Material.SILVER)));
            list.add(new KillVariation("far", false, 0.75f, () -> {
                farKill = true;
            }));
            list.add(new KillVariation("crit_key", true, 0.48f, none));
            list.add(new KillVariation("crit_pop", true, 0.56f, none));
            list.add(new KillVariation("dust_end", false, 1.2f, () -> {
                StyleTour.kills().bodyEnd.set(KillEffectsModule.BodyEnd.DUST);
                StyleTour.kills().linger.set(0.0);
            }));
        } else if (style instanceof SignalLostStyle) {
            SignalLostStyle s = (SignalLostStyle)style;
            list.add(new KillVariation("glitching", false, 0.2f, none));
            list.add(new KillVariation("burst", false, 0.36f, none));
            list.add(new KillVariation("line", false, 0.52f, none));
            list.add(new KillVariation("dot", false, 0.6f, none));
            list.add(new KillVariation("words", false, 0.76f, none));
            list.add(new KillVariation("glitch_1_5", false, 0.4f, () -> s.glitchTime.set(1.5)));
            list.add(new KillVariation("intensity_100_slices_10", false, 0.3f, () -> {
                s.intensity.set(100.0);
                s.slices.set(10.0);
            }));
            list.add(new KillVariation("no_sort_no_glyphs", false, 0.3f, () -> {
                s.pixelSort.set(false);
                s.glyphs.set(false);
            }));
            list.add(new KillVariation("error", false, 0.76f, () -> s.finalText.set(SignalLostStyle.FinalText.ERROR)));
            list.add(new KillVariation("custom_text", false, 0.76f, () -> {
                s.finalText.set(SignalLostStyle.FinalText.CUSTOM);
                s.custom.set("GAME OVER");
            }));
            list.add(new KillVariation("no_text", false, 0.62f, () -> s.finalText.set(SignalLostStyle.FinalText.NONE)));
            list.add(new KillVariation("reduce_flashing", false, 0.55f, () -> FuriahsVisuals.instance.getReduceFlashing().set(true)));
            list.add(new KillVariation("crit_copies", true, 0.42f, none));
        } else if (style instanceof OvergrowthStyle) {
            OvergrowthStyle s = (OvergrowthStyle)style;
            list.add(new KillVariation("growing", false, 0.15f, none));
            list.add(new KillVariation("wrapped", false, 0.29f, none));
            list.add(new KillVariation("blooming", false, 0.4f, none));
            list.add(new KillVariation("withering", false, 0.58f, none));
            list.add(new KillVariation("collapsing", false, 0.8f, none));
            list.add(new KillVariation("vines_8_roses_10", false, 0.4f, () -> {
                s.vineCount.set(8.0);
                s.roseCount.set(10.0);
            }));
            list.add(new KillVariation("vines_3_roses_0_thorns_0", false, 0.4f, () -> {
                s.vineCount.set(3.0);
                s.roseCount.set(0.0);
                s.thornDensity.set(0.0);
            }));
            list.add(new KillVariation("sink", false, 0.75f, () -> s.ending.set(OvergrowthStyle.Ending.SINK)));
            list.add(new KillVariation("no_petals", false, 0.8f, () -> s.petals.set(false)));
            list.add(new KillVariation("crit_rose", true, 0.42f, none));
            list.add(new KillVariation("far", false, 0.4f, () -> {
                farKill = true;
            }));
        } else if (style instanceof ErasedStyle) {
            ErasedStyle s = (ErasedStyle)style;
            list.add(new KillVariation("sweeping", false, 0.1f, none));
            list.add(new KillVariation("sketch", false, 0.33f, none));
            list.add(new KillVariation("first_stroke", false, 0.5f, none));
            list.add(new KillVariation("second_stroke", false, 0.61f, none));
            list.add(new KillVariation("third_stroke", false, 0.72f, none));
            list.add(new KillVariation("crumbs", false, 0.86f, none));
            list.add(new KillVariation("boil_0_no_hatching", false, 0.33f, () -> {
                s.boil.set(0.0);
                s.hatching.set(false);
            }));
            list.add(new KillVariation("marker", false, 0.33f, () -> s.tool.set(Sketch.Tool.MARKER)));
            list.add(new KillVariation("chalk", false, 0.55f, () -> s.tool.set(Sketch.Tool.CHALK)));
            list.add(new KillVariation("smear_only", false, 0.6f, () -> s.eraser.set(ErasedStyle.Eraser.SMEAR)));
            list.add(new KillVariation("no_crumbs", false, 0.86f, () -> s.crumbs.set(false)));
            list.add(new KillVariation("fade_fallback", false, 0.62f, () -> EraseShader.forceFallbackForTest(true)));
            list.add(new KillVariation("crit_x", true, 0.38f, none));
            list.add(new KillVariation("far", false, 0.6f, () -> {
                farKill = true;
            }));
        } else if (style instanceof SanctifyStyle) {
            SanctifyStyle s = (SanctifyStyle)style;
            list.add(new KillVariation("glassing", false, 0.12f, none));
            list.add(new KillVariation("glassing_crossfade", false, 0.12f, () -> BodyLookShader.forceFallbackForTest(true)));
            list.add(new KillVariation("glassed", false, 0.2f, none));
            list.add(new KillVariation("flattening", false, 0.32f, none));
            list.add(new KillVariation("window", false, 0.43f, none));
            list.add(new KillVariation("bright", false, 0.62f, none));
            list.add(new KillVariation("dissolving", false, 0.8f, none));
            list.add(new KillVariation("round", false, 0.55f, () -> s.window.set(SanctifyStyle.Window.ROUND)));
            list.add(new KillVariation("rose", false, 0.55f, () -> s.window.set(SanctifyStyle.Window.ROSE)));
            list.add(new KillVariation("cathedral", false, 0.55f, () -> s.glassColors.set(SanctifyStyle.Palette.CATHEDRAL)));
            list.add(new KillVariation("tinted", false, 0.55f, () -> s.glassColors.set(SanctifyStyle.Palette.TINTED)));
            list.add(new KillVariation("cells_50", false, 0.55f, () -> s.cellSize.set(50.0)));
            list.add(new KillVariation("cells_150", false, 0.55f, () -> s.cellSize.set(150.0)));
            list.add(new KillVariation("no_shafts_no_ground", false, 0.6f, () -> {
                s.shafts.set(0.0);
                s.groundLight.set(false);
            }));
            list.add(new KillVariation("no_motes", false, 0.85f, () -> s.motes.set(false)));
            list.add(new KillVariation("fallback", false, 0.55f, () -> GlassCells.forceFallbackForTest(true)));
            list.add(new KillVariation("fallback_dissolving", false, 0.82f, () -> GlassCells.forceFallbackForTest(true)));
            list.add(new KillVariation("no_portrait", false, 0.55f, () -> {
                portraitsOff = true;
                Portrait.failForTest(true);
            }));
            list.add(new KillVariation("crit_rose", true, 0.55f, none));
            list.add(new KillVariation("far", false, 0.15f, () -> {
                farKill = true;
            }));
            list.add(new KillVariation("far_window", false, 0.55f, () -> {
                farKill = true;
            }));
        } else if (style instanceof FoldAwayStyle) {
            FoldAwayStyle s = (FoldAwayStyle)style;
            list.add(new KillVariation("papering", false, 0.08f, none));
            list.add(new KillVariation("papering_crossfade", false, 0.08f, () -> BodyLookShader.forceFallbackForTest(true)));
            list.add(new KillVariation("sheet", false, 0.23f, none));
            list.add(new KillVariation("crease_1", false, 0.27f, none));
            list.add(new KillVariation("crease_3", false, 0.4f, none));
            list.add(new KillVariation("crease_5", false, 0.53f, none));
            list.add(new KillVariation("folded", false, 0.6f, none));
            list.add(new KillVariation("flapping", false, 0.66f, none));
            list.add(new KillVariation("flying", false, 0.8f, none));
            list.add(new KillVariation("far_off", false, 0.92f, none));
            list.add(new KillVariation("plane_folding", false, 0.45f, () -> s.shape.set(FoldAwayStyle.FinalShape.PLANE)));
            list.add(new KillVariation("plane", false, 0.75f, () -> s.shape.set(FoldAwayStyle.FinalShape.PLANE)));
            list.add(new KillVariation("star_folding", false, 0.4f, () -> s.shape.set(FoldAwayStyle.FinalShape.STAR)));
            list.add(new KillVariation("star", false, 0.72f, () -> s.shape.set(FoldAwayStyle.FinalShape.STAR)));
            list.add(new KillVariation("boat_folding", false, 0.45f, () -> s.shape.set(FoldAwayStyle.FinalShape.BOAT)));
            list.add(new KillVariation("boat", false, 0.75f, () -> s.shape.set(FoldAwayStyle.FinalShape.BOAT)));
            list.add(new KillVariation("no_skin", false, 0.25f, () -> s.keepSkin.set(false)));
            list.add(new KillVariation("no_skin_folding", false, 0.45f, () -> s.keepSkin.set(false)));
            list.add(new KillVariation("no_skin_line_art_fallback", false, 0.25f, () -> {
                s.keepSkin.set(false);
                LineArt.forceFallbackForTest(true);
            }));
            list.add(new KillVariation("no_texture", false, 0.25f, () -> s.paperTexture.set(false)));
            list.add(new KillVariation("fold_200", false, 0.4f, () -> s.foldSpeed.set(200.0)));
            list.add(new KillVariation("fold_50", false, 0.4f, () -> s.foldSpeed.set(50.0)));
            list.add(new KillVariation("stays_dropping", false, 0.66f, () -> s.flyAway.set(false)));
            list.add(new KillVariation("stays", false, 1.0f, () -> s.flyAway.set(false)));
            list.add(new KillVariation("stays_dust", false, 1.2f, () -> {
                s.flyAway.set(false);
                StyleTour.kills().bodyEnd.set(KillEffectsModule.BodyEnd.DUST);
                StyleTour.kills().linger.set(0.0);
            }));
            list.add(new KillVariation("no_portrait", false, 0.25f, () -> {
                portraitsOff = true;
                Portrait.failForTest(true);
            }));
            list.add(new KillVariation("far", false, 0.25f, () -> {
                farKill = true;
            }));
            list.add(new KillVariation("crit_confetti", true, 0.75f, none));
        }
        return list;
    }

    private static LandingImpactModule landings() {
        return (LandingImpactModule)FuriahsVisuals.instance.getModules().get("landing_impact");
    }

    private static void land(float fall, boolean jump) {
        LandingImpactModule l = StyleTour.landings();
        LandingImpactModule.farForTest = farLanding;
        l.landForTest(0.5, 4.0, 3.5, fall, jump, l.jumpStrength.getFloat() / 100.0f, -7, false);
        LandingImpactModule.farForTest = false;
    }

    private static LandingFx newestLanding() {
        List<LandingFx> list = StyleTour.landings().getEffectsForTest();
        return list.isEmpty() ? null : list.get(list.size() - 1);
    }

    private static void toLandSpot(Minecraft mc) {
        SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f 0 %.0f", 0.5, 4.0, 0.5, Float.valueOf(34.0f)));
    }

    private static void landTour(final LandingStyle type) {
        final LandingStyleBase style = StyleTour.landings().getStyle(type);
        final String id = type.name().toLowerCase(Locale.ROOT);
        final float[] life = new float[]{1.5f};
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                LandingImpactModule l = StyleTour.landings();
                l.style.set(type);
                l.onWorldChange();
                StyleTour.landDefaults(style);
                StyleTour.toLandSpot(mc);
                mc.field_71456_v.func_146158_b().func_146231_a();
                StyleTour.land(1.25f, false);
                LandingFx fx = StyleTour.newestLanding();
                life[0] = fx == null ? 1.5f : fx.life;
                l.onWorldChange();
                SelfTest.report(String.format(Locale.ROOT, "fx %s: %s, %.2f s, %d settings", id, type.displayName(), Float.valueOf(life[0]), style.getSettings().size()));
                return 10;
            }
        });
        StyleTour.landTimeline(id + "_t", 1.25f, false, LAND_TIMELINE, life, 1.0f);
        StyleTour.landShot(id + "_fall4", 4.0f, false, 0.3f, life, 1.0f);
        StyleTour.landShot(id + "_fall10", 10.0f, false, 0.3f, life, 1.0f);
        StyleTour.landShot(id + "_fall10_late", 10.0f, false, 0.65f, life, 1.0f);
        StyleTour.landTimeline(id + "_jump_t", 1.25f, true, new float[]{0.1f, 0.3f, 0.55f}, life, 1.0f);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.landings().speed.set(0.5);
                StyleTour.landings().duration.set(2.0);
                return 2;
            }
        });
        StyleTour.landTimeline(id + "_slow_t", 1.25f, false, new float[]{0.04f, 0.1f}, life, 2.0f);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.landDefaults(style);
                SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f 90 30", 3.9, 4.0, 3.5));
                return 8;
            }
        });
        StyleTour.landShot(id + "_side", 1.25f, false, 0.3f, life, 1.0f);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.toLandSpot(mc);
                StyleTour.steps(true);
                return 8;
            }
        });
        StyleTour.landShot(id + "_steps", 4.0f, false, 0.3f, life, 1.0f);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.steps(false);
                StyleTour.pond(true);
                return 8;
            }
        });
        StyleTour.landShot(id + "_pond", 4.0f, false, 0.3f, life, 1.0f);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.pond(false);
                SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f 0 75", 0.5, 4.0, 0.5));
                return 8;
            }
        });
        StyleTour.mineShot(id + "_mine", 0.25f, life);
        if (style instanceof ThudStyle) {
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    ((ThudStyle)style).wordInFirstPerson.set(true);
                    return 2;
                }
            });
            StyleTour.mineShot(id + "_mine_word", 0.45f, life);
        }
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.landDefaults(style);
                StyleTour.toLandSpot(mc);
                return 8;
            }
        });
        for (final LandVariation v : StyleTour.landVariations(style)) {
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    StyleTour.landDefaults(style);
                    v.set.run();
                    return 4;
                }
            });
            StyleTour.landShot(id + "_" + v.name, v.fall, v.jump, v.at, life, 1.0f);
        }
        for (Object look : (Object)new int[]{0, 2}) {
            ACTS.add(new Act((int)look){
                final /* synthetic */ int val$look;
                {
                    this.val$look = n;
                }

                @Override
                public int run(Minecraft mc) {
                    StyleTour.landDefaults(style);
                    SliderSetting size = StyleTour.landings().size;
                    size.set(StartingLookWidget.value(size, this.val$look));
                    for (SliderSetting s : style.lookTargets()) {
                        s.set(StartingLookWidget.value(s, this.val$look));
                    }
                    return 4;
                }
            });
            StyleTour.landShot(id + (look == false ? "_look_subtle" : "_look_intense"), 1.25f, false, 0.3f, life, 1.0f);
        }
        if (StyleTour.darkLanding(type) || type == LandingStyle.CATHEDRAL_LIGHT) {
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    StyleTour.landDefaults(style);
                    SelfTest.command(mc, "/time set 18000");
                    return 30;
                }
            });
            StyleTour.landShot(id + "_night", 1.25f, false, 0.3f, life, 1.0f);
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    SelfTest.command(mc, "/time set 6000");
                    return 30;
                }
            });
        }
        StyleTour.landCost(id, life, 1);
        StyleTour.landCost(id, life, 4);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.landDefaults(style);
                return 4;
            }
        });
    }

    private static boolean darkLanding(LandingStyle type) {
        return type == LandingStyle.INK_BLOT || type == LandingStyle.SHADOW_POOL || type == LandingStyle.BRAMBLE_BLOOM || type == LandingStyle.SKETCH_RINGS;
    }

    private static void landTimeline(String name, float fall, boolean jump, float[] at, float[] life, float scale) {
        for (float a : at) {
            StyleTour.landShot(String.format(Locale.ROOT, "%s%02d", name, Math.round(a * 100.0f)), fall, jump, a, life, scale);
        }
    }

    private static void landShot(final String name, final float fall, final boolean jump, final float at, final float[] life, final float scale) {
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.land(fall, jump);
                return Math.max(1, Math.round(life[0] * scale * at * 20.0f) - 1);
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.screenshot(mc, "fx_" + name);
                StyleTour.describeLanding(mc, name);
                return Math.round(life[0] * scale * 20.0f) + 8;
            }
        });
    }

    private static void mineShot(final String name, final float at, final float[] life) {
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.landings().landForTest(mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u, mc.field_71439_g.field_70161_v, 1.25f, false, 1.0f, mc.field_71439_g.func_145782_y(), true);
                return Math.max(1, Math.round(life[0] * at * 20.0f) - 1);
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.screenshot(mc, "fx_" + name);
                StyleTour.describeLanding(mc, name);
                return Math.round(life[0] * 20.0f) + 8;
            }
        });
    }

    private static void describeLanding(Minecraft mc, String name) {
        LandingFx fx = StyleTour.newestLanding();
        String state = fx == null ? "no landing running" : fx.style.stateForTest(fx);
        SelfTest.report(String.format(Locale.ROOT, "fx %s: t %.2f of %.2f s; %s; you at %.2f %.2f %.2f (%.0f, %.0f), view %s", name, Float.valueOf(fx == null ? 0.0f : fx.age), Float.valueOf(fx == null ? 0.0f : fx.life), state == null ? "(no state)" : state, mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u, mc.field_71439_g.field_70161_v, Float.valueOf(mc.field_71439_g.field_70177_z), Float.valueOf(mc.field_71439_g.field_70125_A), mc.func_175606_aa() == mc.field_71439_g ? "yours" : String.valueOf(mc.func_175606_aa())));
    }

    private static void landCost(final String id, final float[] life, final int count) {
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                LandingImpactModule l = StyleTour.landings();
                l.onWorldChange();
                l.resetCostForTest();
                for (int i = 0; i < count; ++i) {
                    double dx = count == 1 ? 0.0 : ((double)i - (double)(count - 1) / 2.0) * 2.4;
                    l.landForTest(0.5 + dx, 4.0, 3.5 + (double)(i % 2) * 1.4, 1.25f, false, 1.0f, -20 - i, false);
                }
                return Math.round(life[0] * 20.0f) + 4;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                LandingImpactModule l = StyleTour.landings();
                SelfTest.report(String.format(Locale.ROOT, "fx %s cost%s: %.3f ms a frame on average, %.3f at worst; setup %.2f ms (budget 0.25 ms an effect)", id, count > 1 ? " (" + count + " at once)" : "", Float.valueOf(l.averageCostForTest()), Float.valueOf(l.peakCostForTest()), Float.valueOf(l.getLastSetupMillis())));
                l.onWorldChange();
                return 6;
            }
        });
    }

    private static void landDefaults(LandingStyleBase style) {
        FuriahsVisuals.instance.getReduceFlashing().set(false);
        for (Setting s : style.getSettings()) {
            s.reset();
        }
        LandingImpactModule l = StyleTour.landings();
        for (Setting s : new Setting[]{l.size, l.duration, l.speed, l.opacity, l.density, l.conform, l.scaleWithFall, l.maxScale, l.jumpStrength}) {
            s.reset();
        }
        farLanding = false;
        if (stepsPlaced) {
            StyleTour.steps(false);
        }
        if (pondPlaced) {
            StyleTour.pond(false);
        }
    }

    private static void pond(boolean on) {
        pondPlaced = on;
        Minecraft mc = Minecraft.func_71410_x();
        int x = MathHelper.func_76128_c((double)0.5);
        int y = MathHelper.func_76128_c((double)4.0) - 1;
        int z = MathHelper.func_76128_c((double)3.5);
        SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d %d %d %d %d %d %s", x + 1, y, z - 1, x + 2, y, z + 1, on ? "water" : "grass"));
    }

    private static void steps(boolean on) {
        stepsPlaced = on;
        Minecraft mc = Minecraft.func_71410_x();
        int x = MathHelper.func_76128_c((double)0.5);
        int y = MathHelper.func_76128_c((double)4.0);
        int z = MathHelper.func_76128_c((double)3.5);
        SelfTest.command(mc, String.format(Locale.ROOT, "/setblock %d %d %d %s", x + 1, y, z, on ? "stone_slab" : "air"));
        SelfTest.command(mc, String.format(Locale.ROOT, "/setblock %d %d %d %s", x - 1, y, z, on ? "oak_stairs 1" : "air"));
        SelfTest.command(mc, String.format(Locale.ROOT, "/setblock %d %d %d %s", x, y, z + 1, on ? "snow_layer 2" : "air"));
        SelfTest.command(mc, String.format(Locale.ROOT, "/setblock %d %d %d %s", x, y, z - 1, on ? "carpet 14" : "air"));
    }

    private static List<LandVariation> landVariations(LandingStyleBase style) {
        ArrayList<LandVariation> list = new ArrayList<LandVariation>();
        Runnable none = () -> {};
        if (style instanceof ChainSlamStyle) {
            ChainSlamStyle s = (ChainSlamStyle)style;
            list.add(new LandVariation("whipping", 1.25f, false, 0.1f, none));
            list.add(new LandVariation("taut", 1.25f, false, 0.24f, none));
            list.add(new LandVariation("bouncing", 1.25f, false, 0.33f, none));
            list.add(new LandVariation("pulling", 1.25f, false, 0.62f, none));
            list.add(new LandVariation("glint", 1.25f, false, 0.84f, none));
            list.add(new LandVariation("ring_fall4", 4.0f, false, 0.16f, none));
            list.add(new LandVariation("ring_always", 1.25f, false, 0.3f, () -> s.ring.set(ChainSlamStyle.Ring.ALWAYS)));
            list.add(new LandVariation("ring_never_fall10", 10.0f, false, 0.3f, () -> s.ring.set(ChainSlamStyle.Ring.NEVER)));
            list.add(new LandVariation("chains_8_length_4", 1.25f, false, 0.4f, () -> {
                s.chains.set(8.0);
                s.length.set(4.0);
            }));
            list.add(new LandVariation("chains_2_length_1", 1.25f, false, 0.4f, () -> {
                s.chains.set(2.0);
                s.length.set(1.0);
            }));
            list.add(new LandVariation("links_150", 1.25f, false, 0.4f, () -> s.linkSize.set(150.0)));
            list.add(new LandVariation("links_50", 1.25f, false, 0.4f, () -> s.linkSize.set(50.0)));
            list.add(new LandVariation("no_pull_back", 1.25f, false, 0.75f, () -> s.pullBack.set(false)));
            list.add(new LandVariation("silver", 1.25f, false, 0.4f, () -> s.material.set(Material.SILVER)));
            list.add(new LandVariation("far", 1.25f, false, 0.4f, () -> {
                farLanding = true;
            }));
        } else if (style instanceof InkBlotStyle) {
            InkBlotStyle s = (InkBlotStyle)style;
            list.add(new LandVariation("splash", 1.25f, false, 0.05f, none));
            list.add(new LandVariation("droplets", 1.25f, false, 0.17f, none));
            list.add(new LandVariation("seal", 1.25f, false, 0.3f, none));
            list.add(new LandVariation("soaking", 1.25f, false, 0.6f, none));
            list.add(new LandVariation("nearly_gone", 1.25f, false, 0.86f, none));
            list.add(new LandVariation("flung", 10.0f, false, 0.07f, none));
            list.add(new LandVariation("size_150_splatter_100", 1.25f, false, 0.3f, () -> {
                s.blotSize.set(150.0);
                s.splatter.set(100.0);
            }));
            list.add(new LandVariation("size_50_splatter_0", 1.25f, false, 0.3f, () -> {
                s.blotSize.set(50.0);
                s.splatter.set(0.0);
            }));
            list.add(new LandVariation("seal_pine", 1.25f, false, 0.3f, () -> s.sealDesign.set(Ink.SealDesign.PINE)));
            list.add(new LandVariation("no_seal", 1.25f, false, 0.3f, () -> s.sealOn.set(false)));
            list.add(new LandVariation("enso", 1.25f, false, 0.3f, () -> s.enso.set(true)));
            list.add(new LandVariation("enso_soaking", 1.25f, false, 0.7f, () -> s.enso.set(true)));
            list.add(new LandVariation("soak_200", 1.25f, false, 0.45f, () -> s.soakSpeed.set(200.0)));
            list.add(new LandVariation("soak_50", 1.25f, false, 0.45f, () -> s.soakSpeed.set(50.0)));
            list.add(new LandVariation("far", 1.25f, false, 0.3f, () -> {
                farLanding = true;
            }));
        } else if (style instanceof ClockfaceStyle) {
            ClockfaceStyle s = (ClockfaceStyle)style;
            list.add(new LandVariation("slam", 1.25f, false, 0.05f, none));
            list.add(new LandVariation("sweeping", 1.25f, false, 0.28f, none));
            list.add(new LandVariation("ticking", 1.25f, false, 0.45f, none));
            list.add(new LandVariation("folding", 1.25f, false, 0.62f, none));
            list.add(new LandVariation("rolling", 1.25f, false, 0.86f, none));
            list.add(new LandVariation("gears_8", 1.25f, false, 0.35f, () -> s.gears.set(8.0)));
            list.add(new LandVariation("gears_3", 1.25f, false, 0.35f, () -> s.gears.set(3.0)));
            list.add(new LandVariation("ticks", 1.25f, false, 0.35f, () -> s.numerals.set(ClockfaceStyle.Numerals.TICKS)));
            list.add(new LandVariation("plain", 1.25f, false, 0.35f, () -> s.numerals.set(ClockfaceStyle.Numerals.NONE)));
            list.add(new LandVariation("no_hand", 1.25f, false, 0.35f, () -> s.handSweep.set(false)));
            list.add(new LandVariation("size_150", 1.25f, false, 0.35f, () -> s.size.set(150.0)));
            list.add(new LandVariation("size_50", 1.25f, false, 0.35f, () -> s.size.set(50.0)));
            list.add(new LandVariation("smooth", 1.25f, false, 0.35f, () -> s.motion.set(ClockfaceStyle.Motion.SMOOTH)));
            list.add(new LandVariation("silver", 1.25f, false, 0.35f, () -> s.material.set(Material.SILVER)));
            list.add(new LandVariation("far", 1.25f, false, 0.35f, () -> {
                farLanding = true;
            }));
        } else if (style instanceof ShadowPoolStyle) {
            ShadowPoolStyle s = (ShadowPoolStyle)style;
            list.add(new LandVariation("rolling", 1.25f, false, 0.1f, none));
            list.add(new LandVariation("out", 1.25f, false, 0.3f, none));
            list.add(new LandVariation("thinning", 1.25f, false, 0.55f, none));
            list.add(new LandVariation("pool", 1.25f, false, 0.8f, none));
            list.add(new LandVariation("density_100_embers_100", 1.25f, false, 0.25f, () -> {
                s.density.set(100.0);
                s.emberAmount.set(100.0);
            }));
            list.add(new LandVariation("density_0_embers_0", 1.25f, false, 0.25f, () -> {
                s.density.set(0.0);
                s.emberAmount.set(0.0);
            }));
            list.add(new LandVariation("ring_150", 1.25f, false, 0.3f, () -> s.ringSize.set(150.0)));
            list.add(new LandVariation("ring_50", 1.25f, false, 0.3f, () -> s.ringSize.set(50.0)));
            list.add(new LandVariation("no_pool", 1.25f, false, 0.7f, () -> s.pool.set(false)));
            list.add(new LandVariation("edge_on", 1.25f, false, 0.3f, () -> s.edgeLight.set(Smoke.EdgeLight.ON)));
            list.add(new LandVariation("far", 1.25f, false, 0.3f, () -> {
                farLanding = true;
            }));
        } else if (style instanceof CardSpreadStyle) {
            CardSpreadStyle s = (CardSpreadStyle)style;
            list.add(new LandVariation("sliding", 1.25f, false, 0.1f, none));
            list.add(new LandVariation("flipping", 1.25f, false, 0.3f, none));
            list.add(new LandVariation("face_up", 1.25f, false, 0.55f, none));
            list.add(new LandVariation("sinking", 1.25f, false, 0.78f, none));
            list.add(new LandVariation("arc", 1.25f, false, 0.55f, () -> s.spread.set(CardSpreadStyle.Spread.ARC)));
            list.add(new LandVariation("cross", 1.25f, false, 0.55f, () -> s.spread.set(CardSpreadStyle.Spread.CROSS)));
            list.add(new LandVariation("cards_12", 1.25f, false, 0.55f, () -> s.cards.set(12.0)));
            list.add(new LandVariation("cards_4", 1.25f, false, 0.55f, () -> s.cards.set(4.0)));
            list.add(new LandVariation("floral_fate", 1.25f, false, 0.55f, () -> {
                s.design.set(Cards.Design.FLORAL);
                s.symbols.set(Cards.Symbols.FATE);
            }));
            list.add(new LandVariation("minimal_silver", 1.25f, false, 0.55f, () -> {
                s.design.set(Cards.Design.MINIMAL);
                s.foil.set(Cards.Foil.SILVER);
            }));
            list.add(new LandVariation("no_flip", 1.25f, false, 0.55f, () -> s.flip.set(false)));
            list.add(new LandVariation("far", 1.25f, false, 0.55f, () -> {
                farLanding = true;
            }));
        } else if (style instanceof ThudStyle) {
            ThudStyle s = (ThudStyle)style;
            list.add(new LandVariation("splat", 1.25f, false, 0.08f, none));
            list.add(new LandVariation("word", 1.25f, false, 0.24f, none));
            list.add(new LandVariation("holding", 1.25f, false, 0.5f, none));
            list.add(new LandVariation("popping", 1.25f, false, 0.82f, none));
            list.add(new LandVariation("boom", 6.0f, false, 0.45f, none));
            list.add(new LandVariation("one_word_whump", 1.25f, false, 0.45f, () -> {
                s.words.set(ThudStyle.Words.ONE);
                s.wordList.toggle(ThudStyle.Word.THUD);
            }));
            list.add(new LandVariation("custom", 1.25f, false, 0.45f, () -> {
                s.words.set(ThudStyle.Words.ONE);
                s.wordList.toggle(ThudStyle.Word.THUD);
                s.wordList.toggle(ThudStyle.Word.WHUMP);
                s.custom.set("SPLAT!");
            }));
            list.add(new LandVariation("no_halftone_no_puffs", 1.25f, false, 0.45f, () -> {
                s.halftone.set(false);
                s.puffs.set(false);
            }));
            list.add(new LandVariation("size_150", 1.25f, false, 0.45f, () -> s.size.set(150.0)));
            list.add(new LandVariation("size_50", 1.25f, false, 0.45f, () -> s.size.set(50.0)));
            list.add(new LandVariation("far", 1.25f, false, 0.45f, () -> {
                farLanding = true;
            }));
        } else if (style instanceof BrambleBloomStyle) {
            BrambleBloomStyle s = (BrambleBloomStyle)style;
            list.add(new LandVariation("growing", 1.25f, false, 0.1f, none));
            list.add(new LandVariation("blooming", 1.25f, false, 0.25f, none));
            list.add(new LandVariation("holding", 1.25f, false, 0.42f, none));
            list.add(new LandVariation("withering", 1.25f, false, 0.66f, none));
            list.add(new LandVariation("petals", 1.25f, false, 0.9f, none));
            list.add(new LandVariation("runners_10_long", 1.25f, false, 0.42f, () -> {
                s.runners.set(10.0);
                s.length.set(4.0);
            }));
            list.add(new LandVariation("runners_3_short", 1.25f, false, 0.42f, () -> {
                s.runners.set(3.0);
                s.length.set(1.0);
            }));
            list.add(new LandVariation("curl_0", 1.25f, false, 0.42f, () -> s.curl.set(0.0)));
            list.add(new LandVariation("curl_100", 1.25f, false, 0.42f, () -> s.curl.set(100.0)));
            list.add(new LandVariation("no_roses_no_thorns", 1.25f, false, 0.42f, () -> {
                s.roses.set(false);
                s.thornDensity.set(0.0);
            }));
            list.add(new LandVariation("far", 1.25f, false, 0.42f, () -> {
                farLanding = true;
            }));
        } else if (style instanceof BadSectorStyle) {
            BadSectorStyle s = (BadSectorStyle)style;
            list.add(new LandVariation("glitch_a", 1.25f, false, 0.12f, none));
            list.add(new LandVariation("glitch_b", 1.25f, false, 0.3f, none));
            list.add(new LandVariation("collapsing", 1.25f, false, 0.71f, none));
            list.add(new LandVariation("line", 1.25f, false, 0.81f, none));
            list.add(new LandVariation("dot", 1.25f, false, 0.92f, none));
            list.add(new LandVariation("radius_5", 1.25f, false, 0.3f, () -> s.radius.set(5.0)));
            list.add(new LandVariation("radius_1", 1.25f, false, 0.3f, () -> s.radius.set(1.0)));
            list.add(new LandVariation("intensity_100", 1.25f, false, 0.3f, () -> s.intensity.set(100.0)));
            list.add(new LandVariation("intensity_0", 1.25f, false, 0.3f, () -> s.intensity.set(0.0)));
            list.add(new LandVariation("hex", 1.25f, false, 0.3f, () -> s.glyphSet.set(CorruptStyle.GlyphSet.HEX)));
            list.add(new LandVariation("blocks", 1.25f, false, 0.3f, () -> s.glyphSet.set(CorruptStyle.GlyphSet.BLOCKS)));
            list.add(new LandVariation("custom", 1.25f, false, 0.3f, () -> {
                s.glyphSet.set(CorruptStyle.GlyphSet.CUSTOM);
                s.text.set("NO SIGNAL");
            }));
            list.add(new LandVariation("only_outlines", 1.25f, false, 0.3f, () -> {
                s.tiles.set(false);
                s.streaks.set(false);
                s.glyphs.set(false);
            }));
            list.add(new LandVariation("reduce_flashing", 1.25f, false, 0.3f, () -> FuriahsVisuals.instance.getReduceFlashing().set(true)));
            list.add(new LandVariation("reduce_flashing_line", 1.25f, false, 0.81f, () -> FuriahsVisuals.instance.getReduceFlashing().set(true)));
            list.add(new LandVariation("far", 1.25f, false, 0.3f, () -> {
                farLanding = true;
            }));
        } else if (style instanceof ChromeSplashStyle) {
            ChromeSplashStyle s = (ChromeSplashStyle)style;
            list.add(new LandVariation("rising", 1.25f, false, 0.1f, none));
            list.add(new LandVariation("breaking", 1.25f, false, 0.25f, none));
            list.add(new LandVariation("falling", 1.25f, false, 0.42f, none));
            list.add(new LandVariation("puddles", 1.25f, false, 0.66f, none));
            list.add(new LandVariation("shrinking", 1.25f, false, 0.86f, none));
            list.add(new LandVariation("droplets_16", 1.25f, false, 0.25f, () -> s.droplets.set(16.0)));
            list.add(new LandVariation("droplets_4", 1.25f, false, 0.25f, () -> s.droplets.set(4.0)));
            list.add(new LandVariation("crown_150", 1.25f, false, 0.18f, () -> s.crownHeight.set(150.0)));
            list.add(new LandVariation("gold", 1.25f, false, 0.18f, () -> s.material.set(Material.GOLD)));
            list.add(new LandVariation("custom_tint", 1.25f, false, 0.18f, () -> {
                s.material.set(Material.CUSTOM);
                s.color.setColorA(-8399617);
            }));
            list.add(new LandVariation("no_puddles", 1.25f, false, 0.66f, () -> s.puddles.set(false)));
            list.add(new LandVariation("merge_0", 1.25f, false, 0.66f, () -> s.merge.set(0.0)));
            list.add(new LandVariation("merge_100", 1.25f, false, 0.66f, () -> s.merge.set(100.0)));
            list.add(new LandVariation("quality_low", 1.25f, false, 0.25f, () -> s.quality.set(ChromeSplashStyle.Quality.LOW)));
            list.add(new LandVariation("quality_high", 1.25f, false, 0.25f, () -> s.quality.set(ChromeSplashStyle.Quality.HIGH)));
            list.add(new LandVariation("far", 1.25f, false, 0.25f, () -> {
                farLanding = true;
            }));
        } else if (style instanceof CathedralLightStyle) {
            CathedralLightStyle s = (CathedralLightStyle)style;
            list.add(new LandVariation("lighting", 1.25f, false, 0.08f, none));
            list.add(new LandVariation("lit", 1.25f, false, 0.2f, none));
            list.add(new LandVariation("holding", 1.25f, false, 0.45f, none));
            list.add(new LandVariation("fading", 1.25f, false, 0.8f, none));
            list.add(new LandVariation("mandala", 1.25f, false, 0.45f, () -> s.pattern.set(CathedralLightStyle.Pattern.MANDALA)));
            list.add(new LandVariation("lancet", 1.25f, false, 0.45f, () -> s.pattern.set(CathedralLightStyle.Pattern.LANCET)));
            list.add(new LandVariation("tinted", 1.25f, false, 0.45f, () -> s.glassColors.set(Glass.GlassColors.TINTED)));
            list.add(new LandVariation("size_150", 1.25f, false, 0.45f, () -> s.size.set(150.0)));
            list.add(new LandVariation("no_column", 1.25f, false, 0.45f, () -> s.column.set(false)));
            list.add(new LandVariation("no_motes", 1.25f, false, 0.45f, () -> s.motes.set(false)));
            list.add(new LandVariation("brightness_100", 1.25f, false, 0.45f, () -> s.brightness.set(100.0)));
            list.add(new LandVariation("brightness_20", 1.25f, false, 0.45f, () -> s.brightness.set(20.0)));
            list.add(new LandVariation("far", 1.25f, false, 0.45f, () -> {
                farLanding = true;
            }));
        } else if (style instanceof PopUpStyle) {
            PopUpStyle s = (PopUpStyle)style;
            list.add(new LandVariation("popping", 1.25f, false, 0.1f, none));
            list.add(new LandVariation("upright", 1.25f, false, 0.25f, none));
            list.add(new LandVariation("wobbling", 1.25f, false, 0.4f, none));
            list.add(new LandVariation("folding", 1.25f, false, 0.62f, none));
            list.add(new LandVariation("fading", 1.25f, false, 0.85f, none));
            list.add(new LandVariation("second_ring", 6.0f, false, 0.4f, none));
            list.add(new LandVariation("cutouts_16", 1.25f, false, 0.4f, () -> s.cutouts.set(16.0)));
            list.add(new LandVariation("cutouts_6", 1.25f, false, 0.4f, () -> s.cutouts.set(6.0)));
            list.add(new LandVariation("trees", 1.25f, false, 0.4f, () -> s.shapes.set(PopUpStyle.Shapes.TREES)));
            list.add(new LandVariation("hearts", 1.25f, false, 0.4f, () -> s.shapes.set(PopUpStyle.Shapes.HEARTS)));
            list.add(new LandVariation("one_color", 1.25f, false, 0.4f, () -> s.paperColors.set(PopUpStyle.PaperColors.ONE)));
            list.add(new LandVariation("gradient", 1.25f, false, 0.4f, () -> s.paperColors.set(PopUpStyle.PaperColors.GRADIENT)));
            list.add(new LandVariation("radius_3", 1.25f, false, 0.4f, () -> s.radius.set(3.0)));
            list.add(new LandVariation("radius_0_8", 1.25f, false, 0.4f, () -> s.radius.set(0.8)));
            list.add(new LandVariation("wobble_100", 1.25f, false, 0.33f, () -> s.wobble.set(100.0)));
            list.add(new LandVariation("no_texture", 1.25f, false, 0.4f, () -> s.texture.set(false)));
            list.add(new LandVariation("far", 1.25f, false, 0.4f, () -> {
                farLanding = true;
            }));
        } else if (style instanceof SketchRingsStyle) {
            SketchRingsStyle s = (SketchRingsStyle)style;
            list.add(new LandVariation("drawing", 1.25f, false, 0.08f, none));
            list.add(new LandVariation("drawn", 1.25f, false, 0.22f, none));
            list.add(new LandVariation("boiling", 1.25f, false, 0.45f, none));
            list.add(new LandVariation("erasing", 1.25f, false, 0.82f, none));
            list.add(new LandVariation("crack", 6.0f, false, 0.45f, none));
            list.add(new LandVariation("no_crack", 6.0f, false, 0.45f, () -> s.crack.set(false)));
            list.add(new LandVariation("rings_3", 1.25f, false, 0.45f, () -> s.rings.set(3.0)));
            list.add(new LandVariation("rings_1", 1.25f, false, 0.45f, () -> s.rings.set(1.0)));
            list.add(new LandVariation("marker", 1.25f, false, 0.45f, () -> s.tool.set(Sketch.Tool.MARKER)));
            list.add(new LandVariation("chalk", 1.25f, false, 0.45f, () -> s.tool.set(Sketch.Tool.CHALK)));
            list.add(new LandVariation("spirals", 1.25f, false, 0.45f, () -> s.doodles.set(SketchRingsStyle.Doodles.SPIRALS)));
            list.add(new LandVariation("hearts", 1.25f, false, 0.45f, () -> s.doodles.set(SketchRingsStyle.Doodles.HEARTS)));
            list.add(new LandVariation("no_doodles", 1.25f, false, 0.45f, () -> s.doodles.set(SketchRingsStyle.Doodles.NONE)));
            list.add(new LandVariation("width_200", 1.25f, false, 0.45f, () -> s.lineWidth.set(200.0)));
            list.add(new LandVariation("boil_0", 1.25f, false, 0.45f, () -> s.boil.set(0.0)));
            list.add(new LandVariation("far", 1.25f, false, 0.45f, () -> {
                farLanding = true;
            }));
        }
        return list;
    }

    private static TrailsModule trails() {
        return (TrailsModule)FuriahsVisuals.instance.getModules().get("trails");
    }

    private static void walk(float forward, float turn) {
        StyleTour.WALK.forward = forward;
        StyleTour.WALK.turn = turn;
    }

    private static void trailDefaults(TrailStyleBase style) {
        FuriahsVisuals.instance.getReduceFlashing().set(false);
        for (Setting s : style.getSettings()) {
            s.reset();
        }
        if (style instanceof DatamoshStyle) {
            ((DatamoshStyle)style).glyphEveryBurstForTest = false;
        }
        TrailsModule t = StyleTour.trails();
        t.combine.set(false);
        t.getStyle((TrailStyle)TrailStyle.EMBERS).on.reset();
        t.style.set(style.getType());
        t.showFor.reset();
        t.otherColor.reset();
        t.detailOthers.reset();
        t.maxDistance.reset();
    }

    private static String trailState(TrailStyleBase style) {
        TrailsModule t = StyleTour.trails();
        String own = style.stateForTest();
        return String.format(Locale.ROOT, "points %d, pieces %d, strength %.2f, cost %.3f ms a frame (CPU)%s", t.drawnPointsForTest(), t.piecesForTest(style.getType()), Float.valueOf(t.selfShownForTest()), Float.valueOf(t.renderMillisForTest()), own == null ? "" : "; " + own);
    }

    private static void trailShot(final String name, final TrailStyleBase style) {
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.screenshot(mc, "fx_" + name);
                SelfTest.report("fx " + name + ": " + StyleTour.trailState(style) + "; you at " + String.format(Locale.ROOT, "%.1f %.1f %.1f (%.0f, %.0f)", mc.field_71439_g.field_70165_t, mc.field_71439_g.field_70163_u, mc.field_71439_g.field_70161_v, Float.valueOf(mc.field_71439_g.field_70177_z % 360.0f), Float.valueOf(mc.field_71439_g.field_70125_A)));
                return 1;
            }
        });
    }

    private static void trailTour(final TrailStyle type) {
        final TrailStyleBase style = StyleTour.trails().getStyle(type);
        final String id = type.name().toLowerCase(Locale.ROOT);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.trailDefaults(style);
                SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f 0 0", 0.5, 4.0, 0.5));
                mc.field_71474_y.field_74320_O = 2;
                SelfTest.aim(mc, mc.field_71439_g.field_70177_z, -30.0f);
                mc.field_71439_g.func_70031_b(false);
                WALK.jumpOn = false;
                StyleTour.walk(1.0f, 4.5f);
                mc.field_71456_v.func_146158_b().func_146231_a();
                SelfTest.report(String.format(Locale.ROOT, "fx %s: %s, %s, %d settings", id, type.displayName(), type.tag(), style.getSettings().size()));
                return 70;
            }
        });
        StyleTour.trailShot(id + "_walk", style);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                mc.field_71439_g.func_70031_b(true);
                return 40;
            }
        });
        StyleTour.trailShot(id + "_sprint", style);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                mc.field_71439_g.func_70031_b(false);
                WALK.jumpOn = true;
                return 40;
            }
        });
        StyleTour.trailShot(id + "_jump", style);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                WALK.jumpOn = false;
                StyleTour.walk(0.0f, 0.0f);
                return 12;
            }
        });
        StyleTour.trailShot(id + "_stop", style);
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.walk(1.0f, 4.5f);
                return 40;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                mc.field_71474_y.field_74320_O = 0;
                SelfTest.aim(mc, mc.field_71439_g.field_70177_z, 70.0f);
                return 20;
            }
        });
        StyleTour.trailShot(id + "_mine", style);
        for (final TrailVariation v : StyleTour.trailVariations(style)) {
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    StyleTour.trailDefaults(style);
                    v.set.run();
                    mc.field_71474_y.field_74320_O = v.view;
                    SelfTest.aim(mc, mc.field_71439_g.field_70177_z, v.view == 1 ? 30.0f : -30.0f);
                    mc.field_71439_g.func_70031_b(v.sprint);
                    StyleTour.walk(1.0f, 4.5f);
                    return 50;
                }
            });
            StyleTour.trailShot(id + "_" + v.name, style);
        }
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.trailDefaults(style);
                mc.field_71439_g.func_70031_b(false);
                TrailsModule t = StyleTour.trails();
                t.combine.set(true);
                style.on.set(true);
                t.getStyle((TrailStyle)TrailStyle.EMBERS).on.set(true);
                return 50;
            }
        });
        StyleTour.trailShot(id + "_combined", style);
        if (StyleTour.darkTrail(type) || type == TrailStyle.STAINED_GLASS) {
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    StyleTour.trailDefaults(style);
                    SelfTest.command(mc, "/time set 18000");
                    return 50;
                }
            });
            StyleTour.trailShot(id + "_night", style);
            ACTS.add(new Act(){

                @Override
                public int run(Minecraft mc) {
                    SelfTest.command(mc, "/time set 6000");
                    return 20;
                }
            });
        }
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.trailDefaults(style);
                StyleTour.walk(0.0f, 0.0f);
                mc.field_71474_y.field_74320_O = 1;
                SelfTest.aim(mc, 0.0f, 40.0f);
                TrailsModule t = StyleTour.trails();
                t.showFor.set(TrailsModule.ShowFor.ALL);
                TestDummy.spawnQuietly(mc);
                TestDummy.runAround(mc, Long.MAX_VALUE, true);
                SelfTest.command(mc, "/scoreboard teams add fvtour");
                SelfTest.command(mc, "/scoreboard teams option fvtour color red");
                SelfTest.command(mc, "/scoreboard teams join fvtour Dummy");
                t.otherColor.set(TrailsModule.OtherColor.TEAM);
                return 70;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                EntityOtherPlayerMP d = TestDummy.get();
                SelfTest.screenshot(mc, "fx_" + id + "_other_team");
                SelfTest.report("fx " + id + "_other_team: " + (d == null ? "no dummy" : StyleTour.trails().otherStateForTest(d.func_145782_y())) + " (expected the red team's color)");
                TestDummy.runAround(mc.field_71439_g.field_70165_t + 20.0, mc.field_71439_g.field_70161_v, 2.0, Long.MAX_VALUE, false);
                SelfTest.aim(mc, -90.0f, 20.0f);
                return 70;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                EntityOtherPlayerMP d = TestDummy.get();
                SelfTest.screenshot(mc, "fx_" + id + "_other_far");
                SelfTest.report("fx " + id + "_other_far: " + (d == null ? "no dummy" : StyleTour.trails().otherStateForTest(d.func_145782_y())) + " (expected reduced)");
                SelfTest.command(mc, "/scoreboard teams remove fvtour");
                StyleTour.trails().otherColor.reset();
                TestDummy.runAround(mc, Long.MAX_VALUE, true);
                return 10;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.trailDefaults(style);
                StyleTour.trails().showFor.set(TrailsModule.ShowFor.ALL);
                TestDummy.remove(mc, false);
                mc.field_71474_y.field_74320_O = 2;
                SelfTest.aim(mc, mc.field_71439_g.field_70177_z, -30.0f);
                StyleTour.walk(1.0f, 4.5f);
                return 80;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.report(String.format(Locale.ROOT, "fx %s cost: %.3f ms a frame (your trail, CPU; budget 0.25 ms)", id, Float.valueOf(StyleTour.trails().renderMillisForTest())));
                TestDummy.spawnQuietly(mc);
                TestDummy.runAround(mc, Long.MAX_VALUE, true);
                TrailsSelfTest.runners(mc, mc.field_71439_g, 7);
                trailTicks = 0;
                return 1;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                TrailsSelfTest.moveRunners();
                if (++trailTicks < 80) {
                    next--;
                    return 0;
                }
                SelfTest.report(String.format(Locale.ROOT, "fx %s cost (you and 8 others): %.3f ms a frame (CPU; budget 0.6 ms); %s", id, Float.valueOf(StyleTour.trails().renderMillisForTest()), StyleTour.trails().othersForTest()));
                SelfTest.screenshot(mc, "fx_" + id + "_nine");
                TrailsSelfTest.removeRunners(mc);
                TestDummy.remove(mc, false);
                StyleTour.walk(0.0f, 0.0f);
                StyleTour.trails().showFor.reset();
                return 10;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                StyleTour.trailDefaults(style);
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 10;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.screen(mc).selectModuleForTest("trails");
                return 50;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.screenshot(mc, "fx_" + id + "_menu");
                SelfTest.screen(mc).searchForTest(style.getType().displayName());
                return 40;
            }
        });
        ACTS.add(new Act(){

            @Override
            public int run(Minecraft mc) {
                SelfTest.screenshot(mc, "fx_" + id + "_card");
                List<String> rows = SelfTest.screen(mc).searchRowsForTest();
                SelfTest.report("fx " + id + "_card: searching \"" + style.getType().displayName() + "\" shows " + rows.subList(0, Math.min(4, rows.size())) + "; the card's recorded points " + StyleTour.trails().cardSamplesForTest(type) + " (expected some)");
                SelfTest.screen(mc).searchForTest("");
                mc.func_147108_a(null);
                mc.field_71474_y.field_74320_O = 2;
                return 10;
            }
        });
    }

    private static boolean darkTrail(TrailStyle type) {
        return type == TrailStyle.ROSE_PATH || type == TrailStyle.BRUSHSTROKE || type == TrailStyle.WRAITH || type == TrailStyle.DOODLE_LINE;
    }

    private static List<TrailVariation> trailVariations(TrailStyleBase style) {
        ArrayList<TrailVariation> list = new ArrayList<TrailVariation>();
        if (style instanceof GildedChainStyle) {
            GildedChainStyle s = (GildedChainStyle)style;
            list.add(new TrailVariation("dragging", false, () -> s.variant.set(GildedChainStyle.Variant.DRAGGING)));
            list.add(new TrailVariation("dragging_sprint", true, () -> s.variant.set(GildedChainStyle.Variant.DRAGGING)));
            list.add(new TrailVariation("link_150", false, () -> s.linkSize.set(150.0)));
            list.add(new TrailVariation("link_50", false, () -> s.linkSize.set(50.0)));
            list.add(new TrailVariation("no_loose", false, () -> s.loose.set(false)));
            list.add(new TrailVariation("silver", false, () -> s.material.set(Material.SILVER)));
            list.add(new TrailVariation("custom_tint", false, () -> {
                s.material.set(Material.CUSTOM);
                s.color.setColorA(-8399617);
            }));
            list.add(new TrailVariation("feet", false, () -> s.anchor.set(TrailAnchor.FEET)));
            list.add(new TrailVariation("taper_70", false, () -> s.taper.set(70.0)));
        } else if (style instanceof BrushstrokeStyle) {
            BrushstrokeStyle s = (BrushstrokeStyle)style;
            list.add(new TrailVariation("facing", false, () -> s.orientation.set(BrushstrokeStyle.Orientation.FACING)));
            list.add(new TrailVariation("upright", false, () -> s.orientation.set(BrushstrokeStyle.Orientation.UPRIGHT)));
            list.add(new TrailVariation("dry_100", false, () -> s.dryness.set(100.0)));
            list.add(new TrailVariation("splatter_100", true, () -> {
                s.splatter.set(100.0);
                StyleTour.walk(1.0f, 12.0f);
            }));
            list.add(new TrailVariation("no_seal", false, () -> s.sealOn.set(false)));
            list.add(new TrailVariation("width_0_6", false, () -> s.size.set(0.6)));
            list.add(new TrailVariation("sprint", true, () -> {}));
        } else if (style instanceof WraithStyle) {
            WraithStyle s = (WraithStyle)style;
            list.add(new TrailVariation("tendrils_5", false, () -> s.tendrils.set(5.0)));
            list.add(new TrailVariation("tendrils_2", false, () -> s.tendrils.set(2.0)));
            list.add(new TrailVariation("width_150", false, () -> s.width.set(150.0)));
            list.add(new TrailVariation("curl_0", false, () -> s.curl.set(0.0)));
            list.add(new TrailVariation("curl_100", false, () -> s.curl.set(100.0)));
            list.add(new TrailVariation("embers_100", false, () -> s.embers.set(100.0)));
            list.add(new TrailVariation("edge_on", false, () -> s.edgeLight.set(Smoke.EdgeLight.ON)));
            list.add(new TrailVariation("sprint", true, () -> {}));
        } else if (style instanceof CardTrailStyle) {
            CardTrailStyle s = (CardTrailStyle)style;
            list.add(new TrailVariation("spacing_1", false, () -> s.spacing.set(1.0)));
            list.add(new TrailVariation("spacing_4", true, () -> s.spacing.set(4.0)));
            list.add(new TrailVariation("no_flip", false, () -> s.flip.set(false)));
            list.add(new TrailVariation("floral_fate", false, () -> {
                s.design.set(Cards.Design.FLORAL);
                s.symbols.set(Cards.Symbols.FATE);
            }));
            list.add(new TrailVariation("minimal_silver", false, () -> {
                s.design.set(Cards.Design.MINIMAL);
                s.foil.set(Cards.Foil.SILVER);
            }));
            list.add(new TrailVariation("sparkle_out", false, () -> s.exit.set(CardTrailStyle.Exit.SPARKLE)));
            list.add(new TrailVariation("fall", false, () -> s.exit.set(CardTrailStyle.Exit.FALL)));
            list.add(new TrailVariation("sprint", true, () -> {}));
        } else if (style instanceof CartoonDustStyle) {
            CartoonDustStyle s = (CartoonDustStyle)style;
            list.add(new TrailVariation("puff_150", false, () -> s.puffSize.set(150.0)));
            list.add(new TrailVariation("outline_200", false, () -> s.outlineWidth.set(200.0)));
            list.add(new TrailVariation("no_halftone", false, () -> s.halftone.set(false)));
            list.add(new TrailVariation("fade", false, () -> s.popOut.set(false)));
            list.add(new TrailVariation("skid", true, () -> StyleTour.walk(1.0f, 14.0f)));
            list.add(new TrailVariation("no_lines", true, () -> s.actionLines.set(false)));
            list.add(new TrailVariation("sprint", true, () -> {}));
            list.add(new TrailVariation("sprint_behind", true, () -> {}).behind());
        } else if (style instanceof CogsStyle) {
            CogsStyle s = (CogsStyle)style;
            list.add(new TrailVariation("smooth", false, () -> s.motion.set(CogsStyle.Motion.SMOOTH)));
            list.add(new TrailVariation("no_clusters", false, () -> s.clusters.set(false)));
            list.add(new TrailVariation("gear_150", false, () -> s.gearSize.set(150.0)));
            list.add(new TrailVariation("gear_50", false, () -> s.gearSize.set(50.0)));
            list.add(new TrailVariation("no_settle", false, () -> s.settle.set(false)));
            list.add(new TrailVariation("silver", false, () -> s.material.set(Material.SILVER)));
            list.add(new TrailVariation("custom_tint", false, () -> {
                s.material.set(Material.CUSTOM);
                s.color.setColorA(-8399617);
            }));
            list.add(new TrailVariation("sprint", true, () -> {}));
        } else if (style instanceof RosePathStyle) {
            RosePathStyle s = (RosePathStyle)style;
            list.add(new TrailVariation("stems_3", false, () -> s.stems.set(3.0)));
            list.add(new TrailVariation("stems_1", false, () -> s.stems.set(1.0)));
            list.add(new TrailVariation("roses_100", false, () -> s.roses.set(100.0)));
            list.add(new TrailVariation("roses_0", false, () -> s.roses.set(0.0)));
            list.add(new TrailVariation("thorns_100", false, () -> s.thornDensity.set(100.0)));
            list.add(new TrailVariation("no_wither", false, () -> s.wither.set(false)));
            list.add(new TrailVariation("thick", false, () -> s.size.set(0.15)));
            list.add(new TrailVariation("petals", true, () -> {
                s.roses.set(100.0);
                s.length.set(2.5);
            }));
            list.add(new TrailVariation("sprint", true, () -> {}));
            list.add(new TrailVariation("sprint_behind", true, () -> {}).behind());
        } else if (style instanceof DatamoshStyle) {
            DatamoshStyle s = (DatamoshStyle)style;
            list.add(new TrailVariation("bars_16", false, () -> s.bars.set(16.0)));
            list.add(new TrailVariation("bars_4", false, () -> s.bars.set(4.0)));
            list.add(new TrailVariation("band_2", false, () -> s.bandHeight.set(2.0)));
            list.add(new TrailVariation("jitter_100", false, () -> {
                s.jitter.set(100.0);
                s.glitchRate.set(6.0);
            }));
            list.add(new TrailVariation("no_scanlines", false, () -> s.scanlines.set(false)));
            list.add(new TrailVariation("hex", false, () -> {
                s.glyphSet.set(CorruptStyle.GlyphSet.HEX);
                s.glitchRate.set(6.0);
                s.glyphEveryBurstForTest = true;
            }));
            list.add(new TrailVariation("custom_text", false, () -> {
                s.glyphSet.set(CorruptStyle.GlyphSet.CUSTOM);
                s.glitchRate.set(6.0);
                s.glyphEveryBurstForTest = true;
            }));
            list.add(new TrailVariation("feet", false, () -> s.anchor.set(TrailAnchor.FEET)));
            list.add(new TrailVariation("reduce_flashing", false, () -> FuriahsVisuals.instance.getReduceFlashing().set(true)));
            list.add(new TrailVariation("sprint", true, () -> {}));
            list.add(new TrailVariation("sprint_behind", true, () -> {}).behind());
        } else if (style instanceof PaperTrailStyle) {
            PaperTrailStyle s = (PaperTrailStyle)style;
            list.add(new TrailVariation("planes", false, () -> s.shapes.set(PaperTrailStyle.Shapes.PLANES)));
            list.add(new TrailVariation("cranes", false, () -> s.shapes.set(PaperTrailStyle.Shapes.CRANES)));
            list.add(new TrailVariation("stars", false, () -> s.shapes.set(PaperTrailStyle.Shapes.STARS)));
            list.add(new TrailVariation("confetti", false, () -> s.shapes.set(PaperTrailStyle.Shapes.CONFETTI)));
            list.add(new TrailVariation("tumble", false, () -> s.flight.set(PaperTrailStyle.Flight.TUMBLE)));
            list.add(new TrailVariation("no_settle", false, () -> s.settle.set(false)));
            list.add(new TrailVariation("one_color", false, () -> s.paperColors.set(PaperTrailStyle.PaperColors.ONE)));
            list.add(new TrailVariation("gradient", false, () -> s.paperColors.set(PaperTrailStyle.PaperColors.GRADIENT)));
            list.add(new TrailVariation("no_texture", false, () -> s.paperTexture.set(false)));
            list.add(new TrailVariation("big", false, () -> s.size.set(0.3)));
            list.add(new TrailVariation("sprint", true, () -> {}));
            list.add(new TrailVariation("sprint_behind", true, () -> {}).behind());
        } else if (style instanceof StainedGlassStyle) {
            StainedGlassStyle s = (StainedGlassStyle)style;
            list.add(new TrailVariation("floor", false, () -> s.variant.set(StainedGlassStyle.Variant.FLOOR)));
            list.add(new TrailVariation("tinted", false, () -> s.glassColors.set(Glass.GlassColors.TINTED)));
            list.add(new TrailVariation("height_2", false, () -> s.height.set(2.0)));
            list.add(new TrailVariation("cells_50", false, () -> s.cellSize.set(50.0)));
            list.add(new TrailVariation("cells_150", false, () -> s.cellSize.set(150.0)));
            list.add(new TrailVariation("lead_200", false, () -> s.leadWidth.set(200.0)));
            list.add(new TrailVariation("glass_40", false, () -> s.glassOpacity.set(40.0)));
            list.add(new TrailVariation("no_ground_light", false, () -> s.groundLight.set(false)));
            list.add(new TrailVariation("motes", false, () -> s.motes.set(true)));
            list.add(new TrailVariation("sprint", true, () -> {}));
            list.add(new TrailVariation("sprint_behind", true, () -> {}).behind());
        } else if (style instanceof DoodleLineStyle) {
            DoodleLineStyle s = (DoodleLineStyle)style;
            list.add(new TrailVariation("ground", false, () -> s.orientation.set(DoodleLineStyle.Orientation.GROUND)));
            list.add(new TrailVariation("marker", false, () -> s.tool.set(Sketch.Tool.MARKER)));
            list.add(new TrailVariation("chalk_ground", false, () -> {
                s.tool.set(Sketch.Tool.CHALK);
                s.orientation.set(DoodleLineStyle.Orientation.GROUND);
            }));
            list.add(new TrailVariation("stars", false, () -> s.doodles.set(DoodleLineStyle.Doodles.STARS)));
            list.add(new TrailVariation("spirals", false, () -> s.doodles.set(DoodleLineStyle.Doodles.SPIRALS)));
            list.add(new TrailVariation("loops", false, () -> s.doodles.set(DoodleLineStyle.Doodles.LOOPS)));
            list.add(new TrailVariation("hearts", false, () -> s.doodles.set(DoodleLineStyle.Doodles.HEARTS)));
            list.add(new TrailVariation("spacing_1", false, () -> s.doodleSpacing.set(1.0)));
            list.add(new TrailVariation("wobble_100", false, () -> s.wobble.set(100.0)));
            list.add(new TrailVariation("no_boil", false, () -> s.boil.set(0.0)));
            list.add(new TrailVariation("sprint", true, () -> {}));
            list.add(new TrailVariation("sprint_behind", true, () -> {}).behind());
        } else if (style instanceof MercuryStyle) {
            MercuryStyle s = (MercuryStyle)style;
            list.add(new TrailVariation("drop_150", false, () -> s.dropSize.set(150.0)));
            list.add(new TrailVariation("merge_0", false, () -> s.mergeStrength.set(0.0)));
            list.add(new TrailVariation("merge_100", false, () -> s.mergeStrength.set(100.0)));
            list.add(new TrailVariation("no_puddles", false, () -> s.puddles.set(false)));
            list.add(new TrailVariation("low", false, () -> s.quality.set(MercuryStyle.Quality.LOW)));
            list.add(new TrailVariation("high", false, () -> s.quality.set(MercuryStyle.Quality.HIGH)));
            list.add(new TrailVariation("gold", false, () -> s.material.set(Material.GOLD)));
            list.add(new TrailVariation("custom_tint", false, () -> {
                s.material.set(Material.CUSTOM);
                s.color.setColorA(-8399617);
            }));
            list.add(new TrailVariation("sprint", true, () -> {}));
            list.add(new TrailVariation("sprint_behind", true, () -> {}).behind());
        }
        return list;
    }

    private static void ceiling(boolean on) {
        ceilingPlaced = on;
        int x = MathHelper.func_76128_c((double)0.5);
        int y = MathHelper.func_76128_c((double)4.0) + 3;
        int z = MathHelper.func_76128_c((double)3.5);
        SelfTest.command(Minecraft.func_71410_x(), String.format(Locale.ROOT, "/fill %d %d %d %d %d %d %s", x - 1, y, z - 1, x + 1, y, z + 1, on ? "stone" : "air"));
    }

    private static void lookUp(boolean up) {
        lookingUp = up;
        Minecraft mc = Minecraft.func_71410_x();
        if (up) {
            SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f 0 -22", 0.5, 4.0, 0.5));
        } else {
            StyleTour.toSpot(mc);
        }
    }

    private static void defaults(HitStyleBase style) {
        FuriahsVisuals.instance.getReduceFlashing().set(false);
        for (Setting s : style.getSettings()) {
            s.reset();
        }
        HitEffectModule hits = StyleTour.hits();
        for (Setting s : new Setting[]{hits.size, hits.duration, hits.speed, hits.opacity, hits.density, hits.closeRange, hits.inWayOpacity}) {
            s.reset();
        }
        hits.keepVisible.set(true);
    }

    private static void apply(HitStyleBase style, int look) {
        SliderSetting size = StyleTour.hits().size;
        size.set(StartingLookWidget.value(size, look));
        for (SliderSetting s : style.lookTargets()) {
            s.set(StartingLookWidget.value(s, look));
        }
    }

    private static List<Variation> variations(HitStyleBase style) {
        ArrayList<Variation> list = new ArrayList<Variation>();
        if (style instanceof ShackleStyle) {
            ShackleStyle s = (ShackleStyle)style;
            list.add(new Variation("chest", false, 0.42f, () -> s.wrapHeight.set(ShackleStyle.WrapHeight.CHEST)));
            list.add(new Variation("waist", false, 0.42f, () -> s.wrapHeight.set(ShackleStyle.WrapHeight.WAIST)));
            list.add(new Variation("links_36_size_150", false, 0.42f, () -> {
                s.links.set(36.0);
                s.linkSize.set(150.0);
            }));
            list.add(new Variation("links_12_size_50", false, 0.42f, () -> {
                s.links.set(12.0);
                s.linkSize.set(50.0);
            }));
            list.add(new Variation("no_padlock_no_glint", false, 0.42f, () -> {
                s.padlock.set(false);
                s.glint.set(false);
            }));
            list.add(new Variation("chrome", false, 0.42f, () -> s.material.set(Material.CHROME)));
            list.add(new Variation("custom_toon", false, 0.42f, () -> {
                s.material.set(Material.CUSTOM);
                s.finish.set(Finish.TOON);
            }));
            list.add(new Variation("custom_glass", false, 0.42f, () -> {
                s.material.set(Material.CUSTOM);
                s.finish.set(Finish.GLASS);
            }));
            list.add(new Variation("burst_landed", false, 0.95f, () -> {}));
            list.add(new Variation("crit_burst", true, 0.7f, () -> {}));
        } else if (style instanceof InkSlashStyle) {
            InkSlashStyle s = (InkSlashStyle)style;
            list.add(new Variation("curved", false, 0.3f, () -> s.stroke.set(InkSlashStyle.Shape.CURVED)));
            list.add(new Variation("hooked", false, 0.3f, () -> s.stroke.set(InkSlashStyle.Shape.HOOKED)));
            list.add(new Variation("width_40", false, 0.3f, () -> s.brushWidth.set(0.4)));
            list.add(new Variation("width_05", false, 0.3f, () -> s.brushWidth.set(0.05)));
            list.add(new Variation("dry_0", false, 0.3f, () -> s.dryness.set(0.0)));
            list.add(new Variation("dry_100", false, 0.3f, () -> s.dryness.set(100.0)));
            list.add(new Variation("splatter_100", false, 0.4f, () -> s.splatter.set(100.0)));
            list.add(new Variation("splatter_0", false, 0.4f, () -> s.splatter.set(0.0)));
            list.add(new Variation("diffusing", false, 0.75f, () -> {}));
            list.add(new Variation("seal_waves", true, 0.5f, () -> s.sealDesign.set(Ink.SealDesign.WAVES)));
            list.add(new Variation("seal_pine", true, 0.5f, () -> s.sealDesign.set(Ink.SealDesign.PINE)));
            list.add(new Variation("seal_lattice", true, 0.5f, () -> s.sealDesign.set(Ink.SealDesign.LATTICE)));
            list.add(new Variation("crit_no_seal", true, 0.5f, () -> s.seal.set(false)));
            list.add(new Variation("blue_ink", false, 0.3f, () -> s.color.setColorA(-14009716)));
        } else if (style instanceof GearBurstStyle) {
            GearBurstStyle s = (GearBurstStyle)style;
            list.add(new Variation("popping", false, 0.08f, () -> {}));
            list.add(new Variation("roman", false, 0.3f, () -> s.dial.set(GearBurstStyle.Dial.ROMAN)));
            list.add(new Variation("stars", false, 0.3f, () -> s.dial.set(GearBurstStyle.Dial.STARS)));
            list.add(new Variation("smooth", false, 0.3f, () -> s.sweep.set(GearBurstStyle.Sweep.SMOOTH)));
            list.add(new Variation("gears_16_size_150", false, 0.62f, () -> {
                s.gears.set(16.0);
                s.size.set(150.0);
            }));
            list.add(new Variation("gears_4_size_50", false, 0.62f, () -> {
                s.gears.set(4.0);
                s.size.set(50.0);
            }));
            list.add(new Variation("no_springs", false, 0.62f, () -> s.springs.set(false)));
            list.add(new Variation("chrome", false, 0.3f, () -> s.material.set(Material.CHROME)));
            list.add(new Variation("custom_toon", false, 0.3f, () -> {
                s.material.set(Material.CUSTOM);
                s.finish.set(Finish.TOON);
            }));
            list.add(new Variation("custom_glass", false, 0.3f, () -> {
                s.material.set(Material.CUSTOM);
                s.finish.set(Finish.GLASS);
            }));
            list.add(new Variation("burst", false, 0.5f, () -> {}));
            list.add(new Variation("landed", false, 0.93f, () -> {}));
            list.add(new Variation("crit_dials", true, 0.3f, () -> s.dial.set(GearBurstStyle.Dial.ROMAN)));
            list.add(new Variation("crit_burst", true, 0.65f, () -> {}));
        } else if (style instanceof ThornLashStyle) {
            ThornLashStyle s = (ThornLashStyle)style;
            list.add(new Variation("whipping", false, 0.1f, () -> {}));
            list.add(new Variation("vines_1", false, 0.4f, () -> s.vines.set(1.0)));
            list.add(new Variation("vines_4", false, 0.4f, () -> s.vines.set(4.0)));
            list.add(new Variation("turns_2", false, 0.4f, () -> s.coilTurns.set(2.0)));
            list.add(new Variation("turns_05", false, 0.4f, () -> s.coilTurns.set(0.5)));
            list.add(new Variation("thorns_0", false, 0.4f, () -> s.thornDensity.set(0.0)));
            list.add(new Variation("thorns_100", false, 0.4f, () -> s.thornDensity.set(100.0)));
            list.add(new Variation("snapping", false, 0.52f, () -> {}));
            list.add(new Variation("petals_30_drift_100", false, 0.75f, () -> {
                s.petals.set(30.0);
                s.drift.set(100.0);
            }));
            list.add(new Variation("petals_0", false, 0.6f, () -> s.petals.set(0.0)));
            list.add(new Variation("crit_rose", true, 0.5f, () -> {}));
            list.add(new Variation("crit_petals", true, 0.72f, () -> {}));
        } else if (style instanceof CardFlurryStyle) {
            CardFlurryStyle s = (CardFlurryStyle)style;
            list.add(new Variation("fanning", false, 0.12f, () -> {}));
            list.add(new Variation("cards_6", false, 0.3f, () -> s.cards.set(6.0)));
            list.add(new Variation("cards_2", false, 0.3f, () -> s.cards.set(2.0)));
            list.add(new Variation("floral_fate", false, 0.35f, () -> {
                s.design.set(Cards.Design.FLORAL);
                s.symbols.set(Cards.Symbols.FATE);
            }));
            list.add(new Variation("minimal_mixed", false, 0.35f, () -> {
                s.design.set(Cards.Design.MINIMAL);
                s.symbols.set(Cards.Symbols.MIXED);
            }));
            list.add(new Variation("spin_0", false, 0.45f, () -> s.spin.set(0.0)));
            list.add(new Variation("spin_100", false, 0.45f, () -> s.spin.set(100.0)));
            list.add(new Variation("silver", false, 0.3f, () -> s.foil.set(Cards.Foil.SILVER)));
            list.add(new Variation("custom_foil", false, 0.3f, () -> {
                s.foil.set(Cards.Foil.CUSTOM);
                s.foilTint.setColorA(-8399873);
            }));
            list.add(new Variation("burning", false, 0.8f, () -> {}));
            list.add(new Variation("sparkle_out", false, 0.8f, () -> s.exit.set(CardFlurryStyle.Exit.SPARKLE)));
            list.add(new Variation("fade_out", false, 0.8f, () -> s.exit.set(CardFlurryStyle.Exit.FADE)));
            list.add(new Variation("crit_eye", true, 0.25f, () -> {}));
            list.add(new Variation("crit_flight", true, 0.5f, () -> {}));
        } else if (style instanceof PowStyle) {
            PowStyle s = (PowStyle)style;
            list.add(new Variation("popping", false, 0.08f, () -> {}));
            list.add(new Variation("slam", false, 0.2f, () -> {}));
            list.add(new Variation("popping_away", false, 0.85f, () -> {}));
            list.add(new Variation("cloud", false, 0.5f, () -> s.shape.set(PowStyle.Shape.CLOUD)));
            list.add(new Variation("round", false, 0.5f, () -> s.shape.set(PowStyle.Shape.ROUND)));
            list.add(new Variation("no_halftone_no_lines", false, 0.5f, () -> {
                s.halftone.set(false);
                s.actionLines.set(false);
            }));
            list.add(new Variation("size_150", false, 0.5f, () -> s.size.set(150.0)));
            list.add(new Variation("size_50_fill_40", false, 0.5f, () -> {
                s.size.set(50.0);
                s.fill.set(40.0);
            }));
            list.add(new Variation("one_word_bonk", false, 0.5f, () -> {
                s.wordList.set(Collections.singletonList(PowStyle.Word.BONK.name()));
                s.words.set(PowStyle.Words.ONE);
            }));
            list.add(new Variation("custom_word", false, 0.5f, () -> {
                s.wordList.set(Collections.emptyList());
                s.custom.set("ZAP!, KABLOOEY");
                s.words.set(PowStyle.Words.ONE);
            }));
            list.add(new Variation("crit_kapow", true, 0.4f, () -> {}));
            list.add(new Variation("crit_stars", true, 0.7f, () -> {}));
        } else if (style instanceof CorruptStyle) {
            CorruptStyle s = (CorruptStyle)style;
            list.add(new Variation("bursting", false, 0.2f, () -> {}));
            list.add(new Variation("sweeping", false, 0.58f, () -> {}));
            list.add(new Variation("fading", false, 0.85f, () -> {}));
            list.add(new Variation("intensity_100_split_100", false, 0.2f, () -> {
                s.intensity.set(100.0);
                s.split.set(100.0);
            }));
            list.add(new Variation("slices_8", false, 0.2f, () -> s.slices.set(8.0)));
            list.add(new Variation("slices_0_no_sort", false, 0.2f, () -> {
                s.slices.set(0.0);
                s.pixelSort.set(false);
            }));
            list.add(new Variation("hex", false, 0.3f, () -> s.glyphSet.set(CorruptStyle.GlyphSet.HEX)));
            list.add(new Variation("blocks", false, 0.3f, () -> s.glyphSet.set(CorruptStyle.GlyphSet.BLOCKS)));
            list.add(new Variation("custom_text", false, 0.3f, () -> {
                s.glyphSet.set(CorruptStyle.GlyphSet.CUSTOM);
                s.text.set("SYS FAIL");
            }));
            list.add(new Variation("crit_second_burst", true, 0.4f, () -> {}));
            list.add(new Variation("reduce_flashing_twice", false, 0.2f, () -> FuriahsVisuals.instance.getReduceFlashing().set(true)).twice());
            list.add(new Variation("reduce_flashing_crit", true, 0.4f, () -> FuriahsVisuals.instance.getReduceFlashing().set(true)));
        } else if (style instanceof ShadowBurstStyle) {
            ShadowBurstStyle s = (ShadowBurstStyle)style;
            list.add(new Variation("bursting", false, 0.15f, () -> {}));
            list.add(new Variation("billowing", false, 0.45f, () -> {}));
            list.add(new Variation("thinning", false, 0.8f, () -> {}));
            list.add(new Variation("density_100_puffs_24", false, 0.35f, () -> {
                s.density.set(100.0);
                s.puffs.set(24.0);
            }));
            list.add(new Variation("puffs_6", false, 0.35f, () -> s.puffs.set(6.0)));
            list.add(new Variation("spread_120", false, 0.35f, () -> s.spread.set(120.0)));
            list.add(new Variation("spread_30", false, 0.35f, () -> s.spread.set(30.0)));
            list.add(new Variation("embers_100_edge_on", false, 0.3f, () -> {
                s.embers.set(100.0);
                s.edgeLight.set(Smoke.EdgeLight.ON);
            }));
            list.add(new Variation("crit_ring", true, 0.35f, () -> {}));
            list.add(new Variation("crit_ring_far", true, 0.65f, () -> {}));
        } else if (style instanceof QuicksilverStyle) {
            QuicksilverStyle s = (QuicksilverStyle)style;
            list.add(new Variation("landing", false, 0.04f, () -> {}));
            list.add(new Variation("spreading", false, 0.15f, () -> {}));
            list.add(new Variation("rippling", false, 0.35f, () -> {}));
            list.add(new Variation("breaking_up", false, 0.59f, () -> {}));
            list.add(new Variation("flying", false, 0.75f, () -> {}));
            list.add(new Variation("droplets_10_size_150", false, 0.72f, () -> {
                s.droplets.set(10.0);
                s.size.set(150.0);
            }));
            list.add(new Variation("droplets_3_size_50", false, 0.72f, () -> {
                s.droplets.set(3.0);
                s.size.set(50.0);
            }));
            list.add(new Variation("merge_0", false, 0.7f, () -> s.merge.set(0.0)));
            list.add(new Variation("merge_100", false, 0.7f, () -> s.merge.set(100.0)));
            list.add(new Variation("no_disc", false, 0.3f, () -> s.disc.set(false)));
            list.add(new Variation("quality_low", false, 0.35f, () -> s.quality.set(QuicksilverStyle.Quality.LOW)));
            list.add(new Variation("quality_high", false, 0.35f, () -> s.quality.set(QuicksilverStyle.Quality.HIGH)));
            list.add(new Variation("gold", false, 0.35f, () -> s.material.set(Material.GOLD)));
            list.add(new Variation("custom_toon", false, 0.35f, () -> {
                s.material.set(Material.CUSTOM);
                s.finish.set(Finish.TOON);
            }));
            list.add(new Variation("custom_glass", false, 0.35f, () -> {
                s.material.set(Material.CUSTOM);
                s.finish.set(Finish.GLASS);
            }));
            list.add(new Variation("crit_gathered", true, 0.53f, () -> {}));
            list.add(new Variation("crit_spike", true, 0.63f, () -> {}));
            list.add(new Variation("crit_burst", true, 0.78f, () -> {}));
        } else if (style instanceof MosaicStyle) {
            MosaicStyle s = (MosaicStyle)style;
            list.add(new Variation("assembling", false, 0.07f, () -> {}));
            list.add(new Variation("glowing", false, 0.25f, () -> {}));
            list.add(new Variation("dropping", false, 0.5f, () -> {}));
            list.add(new Variation("bounced", false, 0.78f, () -> {}));
            list.add(new Variation("quatrefoil", false, 0.25f, () -> s.pattern.set(MosaicStyle.Pattern.QUATREFOIL)));
            list.add(new Variation("star", false, 0.25f, () -> s.pattern.set(MosaicStyle.Pattern.STAR)));
            list.add(new Variation("cells_48_size_120", false, 0.25f, () -> {
                s.cells.set(48.0);
                s.size.set(1.2);
            }));
            list.add(new Variation("cells_12_size_30", false, 0.25f, () -> {
                s.cells.set(12.0);
                s.size.set(0.3);
            }));
            list.add(new Variation("tinted_opacity_40", false, 0.25f, () -> {
                s.glassColors.set(Glass.GlassColors.TINTED);
                s.opacity.set(40.0);
            }));
            list.add(new Variation("no_flecks", false, 0.4f, () -> s.flecks.set(false)));
            list.add(new Variation("crit_beam", true, 0.3f, () -> {}));
            list.add(new Variation("crit_dropping", true, 0.55f, () -> {}));
        } else if (style instanceof PaperBurstStyle) {
            PaperBurstStyle s = (PaperBurstStyle)style;
            list.add(new Variation("bursting", false, 0.08f, () -> {}));
            list.add(new Variation("folding", false, 0.22f, () -> {}));
            list.add(new Variation("fluttering", false, 0.6f, () -> {}));
            list.add(new Variation("cranes", false, 0.45f, () -> s.shapes.set(PaperBurstStyle.Shapes.CRANES)));
            list.add(new Variation("stars", false, 0.45f, () -> s.shapes.set(PaperBurstStyle.Shapes.STARS)));
            list.add(new Variation("hearts", false, 0.45f, () -> s.shapes.set(PaperBurstStyle.Shapes.HEARTS)));
            list.add(new Variation("planes", false, 0.45f, () -> s.shapes.set(PaperBurstStyle.Shapes.PLANES)));
            list.add(new Variation("pieces_16", false, 0.45f, () -> s.pieces.set(16.0)));
            list.add(new Variation("pieces_4_no_fold", false, 0.15f, () -> {
                s.pieces.set(4.0);
                s.fold.set(false);
            }));
            list.add(new Variation("one_color", false, 0.45f, () -> s.paperColors.set(PaperBurstStyle.PaperColors.ONE)));
            list.add(new Variation("gradient", false, 0.45f, () -> s.paperColors.set(PaperBurstStyle.PaperColors.GRADIENT)));
            list.add(new Variation("flutter_0", false, 0.6f, () -> s.flutter.set(0.0)));
            list.add(new Variation("flutter_100_no_texture", false, 0.6f, () -> {
                s.flutter.set(100.0);
                s.paperTexture.set(false);
            }));
            list.add(new Variation("crit_crane", true, 0.4f, () -> {}));
        } else if (style instanceof ScribbleStyle) {
            ScribbleStyle s = (ScribbleStyle)style;
            list.add(new Variation("drawing", false, 0.1f, () -> {}));
            list.add(new Variation("boiling", false, 0.4f, () -> {}));
            list.add(new Variation("erasing", false, 0.75f, () -> {}));
            list.add(new Variation("marker", false, 0.4f, () -> s.tool.set(Sketch.Tool.MARKER)));
            list.add(new Variation("chalk", false, 0.4f, () -> s.tool.set(Sketch.Tool.CHALK)));
            list.add(new Variation("stars", false, 0.4f, () -> s.doodles.set(ScribbleStyle.Doodles.STARS)));
            list.add(new Variation("swirls", false, 0.4f, () -> s.doodles.set(ScribbleStyle.Doodles.SWIRLS)));
            list.add(new Variation("hearts", false, 0.4f, () -> s.doodles.set(ScribbleStyle.Doodles.HEARTS)));
            list.add(new Variation("no_doodles", false, 0.4f, () -> s.doodles.set(ScribbleStyle.Doodles.NONE)));
            list.add(new Variation("width_200_wobble_100", false, 0.4f, () -> {
                s.lineWidth.set(200.0);
                s.wobble.set(100.0);
            }));
            list.add(new Variation("width_50_no_boil", false, 0.4f, () -> {
                s.lineWidth.set(50.0);
                s.boil.set(0.0);
            }));
            list.add(new Variation("crit_bang", true, 0.4f, () -> {}));
        }
        return list;
    }

    static {
        KILL_TIMELINE = new float[]{0.08f, 0.2f, 0.35f, 0.5f, 0.65f, 0.8f, 0.92f};
        KILL_CRIT = new float[]{0.3f, 0.6f, 0.85f};
        LAND_TIMELINE = new float[]{0.06f, 0.15f, 0.3f, 0.45f, 0.6f, 0.75f, 0.9f};
        WALK = new TrailsSelfTest.TestInput();
    }

    private static final class TrailVariation {
        final String name;
        final boolean sprint;
        final Runnable set;
        int view = 2;

        TrailVariation(String name, boolean sprint, Runnable set) {
            this.name = name;
            this.sprint = sprint;
            this.set = set;
        }

        TrailVariation behind() {
            this.view = 1;
            return this;
        }
    }

    private static final class LandVariation {
        final String name;
        final float fall;
        final boolean jump;
        final float at;
        final Runnable set;

        LandVariation(String name, float fall, boolean jump, float at, Runnable set) {
            this.name = name;
            this.fall = fall;
            this.jump = jump;
            this.at = at;
            this.set = set;
        }
    }

    private static final class KillVariation {
        final String name;
        final boolean crit;
        final float at;
        final Runnable set;

        KillVariation(String name, boolean crit, float at, Runnable set) {
            this.name = name;
            this.crit = crit;
            this.at = at;
            this.set = set;
        }
    }

    private static final class Variation {
        final String name;
        final Runnable set;
        final boolean crit;
        final float at;
        boolean twice;

        Variation(String name, boolean crit, float at, Runnable set) {
            this.name = name;
            this.set = set;
            this.crit = crit;
            this.at = at;
        }

        Variation twice() {
            this.twice = true;
            return this;
        }
    }

    private static interface Act {
        public int run(Minecraft var1);
    }
}

