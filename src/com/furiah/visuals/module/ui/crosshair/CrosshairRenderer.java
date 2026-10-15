/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Gui
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 */
package com.furiah.visuals.module.ui.crosshair;

import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.module.ui.crosshair.CrosshairDef;
import com.furiah.visuals.module.ui.crosshair.CrosshairState;
import com.furiah.visuals.module.ui.crosshair.CrosshairStyle;
import com.furiah.visuals.render.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

final class CrosshairRenderer {
    private static final int MAX = 96;
    private static final int LINE = 0;
    private static final int ARC = 1;
    private static final int DOT_ROUND = 2;
    private static final int DOT_SQUARE = 3;
    private static final int[] type = new int[96];
    private static final float[] a = new float[96];
    private static final float[] b = new float[96];
    private static final float[] c = new float[96];
    private static final float[] d = new float[96];
    private static final float[] e = new float[96];
    private static final float[] f = new float[96];
    private static final float[] alpha = new float[96];
    private static final boolean[] round = new boolean[96];
    private static int n;

    private CrosshairRenderer() {
    }

    private static void line(float x0, float y0, float x1, float y1, float th, boolean roundEnds, float al) {
        if (n == 96 || al <= 0.002f) {
            return;
        }
        CrosshairRenderer.type[CrosshairRenderer.n] = 0;
        CrosshairRenderer.a[CrosshairRenderer.n] = x0;
        CrosshairRenderer.b[CrosshairRenderer.n] = y0;
        CrosshairRenderer.c[CrosshairRenderer.n] = x1;
        CrosshairRenderer.d[CrosshairRenderer.n] = y1;
        CrosshairRenderer.e[CrosshairRenderer.n] = th;
        CrosshairRenderer.round[CrosshairRenderer.n] = roundEnds;
        CrosshairRenderer.alpha[CrosshairRenderer.n] = al;
        ++n;
    }

    private static void arc(float r, float th, float start, float sweep, boolean roundEnds, float al) {
        if (n == 96 || al <= 0.002f) {
            return;
        }
        CrosshairRenderer.type[CrosshairRenderer.n] = 1;
        CrosshairRenderer.a[CrosshairRenderer.n] = 0.0f;
        CrosshairRenderer.b[CrosshairRenderer.n] = 0.0f;
        CrosshairRenderer.c[CrosshairRenderer.n] = r;
        CrosshairRenderer.d[CrosshairRenderer.n] = th;
        CrosshairRenderer.e[CrosshairRenderer.n] = start;
        CrosshairRenderer.f[CrosshairRenderer.n] = sweep;
        CrosshairRenderer.round[CrosshairRenderer.n] = roundEnds;
        CrosshairRenderer.alpha[CrosshairRenderer.n] = al;
        ++n;
    }

    private static void arcAt(float x, float y, float r, float th, float al) {
        if (n == 96 || al <= 0.002f) {
            return;
        }
        CrosshairRenderer.type[CrosshairRenderer.n] = 1;
        CrosshairRenderer.a[CrosshairRenderer.n] = x;
        CrosshairRenderer.b[CrosshairRenderer.n] = y;
        CrosshairRenderer.c[CrosshairRenderer.n] = r;
        CrosshairRenderer.d[CrosshairRenderer.n] = th;
        CrosshairRenderer.e[CrosshairRenderer.n] = 0.0f;
        CrosshairRenderer.f[CrosshairRenderer.n] = 360.0f;
        CrosshairRenderer.round[CrosshairRenderer.n] = false;
        CrosshairRenderer.alpha[CrosshairRenderer.n] = al;
        ++n;
    }

    private static void dot(float x, float y, float diameter, boolean roundDot, float al) {
        if (n == 96 || al <= 0.002f || diameter <= 0.0f) {
            return;
        }
        CrosshairRenderer.type[CrosshairRenderer.n] = roundDot ? 2 : 3;
        CrosshairRenderer.a[CrosshairRenderer.n] = x;
        CrosshairRenderer.b[CrosshairRenderer.n] = y;
        CrosshairRenderer.c[CrosshairRenderer.n] = diameter;
        CrosshairRenderer.alpha[CrosshairRenderer.n] = al;
        ++n;
    }

    static void draw(CrosshairDef def, CrosshairState st, Reactions rx, float cx, float cy, float opacity, float morph) {
        CrosshairRenderer.draw(def, def.style.get(), st, rx, cx, cy, opacity, morph);
    }

    static void draw(CrosshairDef def, CrosshairStyle style, CrosshairState st, Reactions rx, float cx, float cy, float opacity, float morph) {
        if (opacity <= 0.003f) {
            return;
        }
        float k = st.scale * morph;
        float t = st.time;
        float pulse = def.pulseAmount.getFloat();
        float wave = pulse > 0.0f ? (float)Math.sin((double)t * Math.PI * 2.0 * def.pulseSpeed.get()) : 0.0f;
        float sizeK = 1.0f + pulse * 0.22f * wave;
        float alphaK = 1.0f - pulse * 0.3f * (0.5f + 0.5f * wave);
        float onTarget = rx.target ? st.target * rx.targetStrength : 0.0f;
        float clickBump = rx.clickPulse && style != CrosshairStyle.CLASSIC ? st.click * rx.clickStrength : 0.0f;
        float moveSpread = rx.moveSpread && style != CrosshairStyle.CLASSIC ? Math.min(1.4f, st.move) * rx.moveStrength : 0.0f;
        float lowPulse = rx.lowHealth ? st.lowHealth * rx.lowHealthStrength * (0.75f + 0.25f * (float)Math.sin((double)t * 9.0)) : 0.0f;
        float s = def.size.getFloat() * k * (sizeK *= 1.0f + clickBump * 0.18f + lowPulse * 0.08f);
        float th = def.thickness.getFloat() * k;
        float g = (def.gap.getFloat() * (1.0f - 0.5f * onTarget) + 6.0f * moveSpread) * k * sizeK;
        double time = t;
        int base = def.color.getColor(0.5f, time);
        if (onTarget > 0.0f) {
            base = ColorUtil.lerp(base, st.targetPlayer ? rx.targetPlayerColor : rx.targetMobColor, Math.min(1.0f, onTarget));
        }
        if (moveSpread > 0.0f) {
            base = ColorUtil.lerp(base, rx.moveColor, Math.min(1.0f, moveSpread) * 0.6f);
        }
        if (clickBump > 0.0f) {
            base = ColorUtil.lerp(base, rx.clickColor, Math.min(1.0f, clickBump));
        }
        if (lowPulse > 0.0f) {
            base = ColorUtil.lerp(base, rx.lowHealthColor, Math.min(1.0f, lowPulse));
        }
        float alphaAll = opacity * def.opacity.getFloat() * alphaK;
        CrosshairDef.Blend blend = def.blend.get();
        float spin = def.spinSpeed.getFloat() * (def.spinDirection.get() == CrosshairDef.Spin.CLOCKWISE ? 1.0f : -1.0f);
        float rot = def.rotation.getFloat() + spin * t;
        if (style == CrosshairStyle.HEX) {
            rot += 20.0f * t;
        }
        boolean snap = def.pixelPerfect.get() && rot % 360.0f == 0.0f;
        n = 0;
        boolean rounded = def.ends.get() == CrosshairDef.Ends.ROUNDED;
        switch (style) {
            case CLASSIC: {
                CrosshairRenderer.classic(def, st, k, snap);
                break;
            }
            case DOT: {
                CrosshairRenderer.dot(0.0f, 0.0f, s, true, 1.0f);
                break;
            }
            case CIRCLE: {
                CrosshairRenderer.arc(s, th, 0.0f, 360.0f, false, 1.0f);
                break;
            }
            case CIRCLE_CROSS: {
                CrosshairRenderer.arc(s, th, 0.0f, 360.0f, false, 1.0f);
                float l0 = s - s * 0.55f;
                float l1 = s + s * 0.55f;
                CrosshairRenderer.line(l0, 0.0f, l1, 0.0f, th, false, 1.0f);
                CrosshairRenderer.line(-l0, 0.0f, -l1, 0.0f, th, false, 1.0f);
                CrosshairRenderer.line(0.0f, l0, 0.0f, l1, th, false, 1.0f);
                CrosshairRenderer.line(0.0f, -l0, 0.0f, -l1, th, false, 1.0f);
                break;
            }
            case BRACKETS: {
                float ext = s * 0.55f + g * (1.0f - 0.6f * onTarget) + 2.0f * k;
                float arm = s * 0.6f;
                for (int sx = -1; sx <= 1; sx += 2) {
                    for (int sy = -1; sy <= 1; sy += 2) {
                        float px = (float)sx * ext;
                        float py = (float)sy * ext;
                        CrosshairRenderer.line(px, py, px - (float)sx * arm, py, th, true, 1.0f);
                        CrosshairRenderer.line(px, py, px, py - (float)sy * arm, th, true, 1.0f);
                    }
                }
                break;
            }
            case CHEVRON: {
                float arm = s * 1.1f;
                CrosshairRenderer.line(0.0f, 0.0f, -arm, arm, th, true, 1.0f);
                CrosshairRenderer.line(0.0f, 0.0f, arm, arm, th, true, 1.0f);
                break;
            }
            case TRIANGLE: {
                for (int i = 0; i < 3; ++i) {
                    double ang = Math.toRadians(-90 + i * 120);
                    float cs = (float)Math.cos(ang);
                    float sn = (float)Math.sin(ang);
                    float r0 = g + 1.0f * k;
                    float r1 = g + s;
                    CrosshairRenderer.line(cs * r1, sn * r1, cs * r0, sn * r0, th, true, 1.0f);
                }
                break;
            }
            case TRI_DOT: {
                for (int i = 0; i < 3; ++i) {
                    double ang = Math.toRadians(-90 + i * 120);
                    float r = g + s * 0.5f;
                    CrosshairRenderer.dot((float)Math.cos(ang) * r, (float)Math.sin(ang) * r, Math.max(2.0f * k, th * 1.6f), true, 1.0f);
                }
                break;
            }
            case DIAMOND: {
                float r = s;
                CrosshairRenderer.line(0.0f, -r, r, 0.0f, th, true, 1.0f);
                CrosshairRenderer.line(r, 0.0f, 0.0f, r, th, true, 1.0f);
                CrosshairRenderer.line(0.0f, r, -r, 0.0f, th, true, 1.0f);
                CrosshairRenderer.line(-r, 0.0f, 0.0f, -r, th, true, 1.0f);
                if (def.dot.get()) break;
                CrosshairRenderer.dot(0.0f, 0.0f, Math.max(2.0f * k, th * 1.4f), true, 1.0f);
                break;
            }
            case HEX: {
                float r = s;
                for (int i = 0; i < 6; ++i) {
                    double a0 = Math.toRadians(i * 60 - 90);
                    double a1 = Math.toRadians(i * 60 - 30);
                    CrosshairRenderer.line((float)Math.cos(a0) * r, (float)Math.sin(a0) * r, (float)Math.cos(a1) * r, (float)Math.sin(a1) * r, th, true, 1.0f);
                }
                if (def.dot.get()) break;
                CrosshairRenderer.dot(0.0f, 0.0f, Math.max(2.0f * k, th * 1.4f), true, 1.0f);
                break;
            }
            case SHOTGUN: {
                float r = s * 1.8f + g;
                CrosshairRenderer.arc(r, Math.max(0.75f * k, th * 0.75f), 0.0f, 360.0f, false, 1.0f);
                float tick = 3.5f * k;
                CrosshairRenderer.line(r - tick, 0.0f, r + tick, 0.0f, th, false, 1.0f);
                CrosshairRenderer.line(-r + tick, 0.0f, -r - tick, 0.0f, th, false, 1.0f);
                CrosshairRenderer.line(0.0f, r - tick, 0.0f, r + tick, th, false, 1.0f);
                CrosshairRenderer.line(0.0f, -r + tick, 0.0f, -r - tick, th, false, 1.0f);
                break;
            }
            case RED_DOT: {
                CrosshairRenderer.arc(s * 1.5f, Math.max(0.75f * k, th * 0.6f), 0.0f, 360.0f, false, 0.35f);
                CrosshairRenderer.dot(0.0f, 0.0f, Math.max(3.0f * k, s * 0.75f), true, 1.0f);
                break;
            }
            case SPINNER: {
                int segs = def.segments.getInt();
                float turn = (120.0f + 360.0f * onTarget) * t;
                float each = 360.0f / (float)segs;
                for (int i = 0; i < segs; ++i) {
                    CrosshairRenderer.arc(s, th, turn + (float)i * each, each * 0.62f, true, 1.0f);
                }
                break;
            }
            case ORBIT: {
                CrosshairRenderer.dot(0.0f, 0.0f, Math.max(2.0f * k, th * 1.4f), true, 1.0f);
                int dots = def.orbiters.getInt();
                float r = s * (1.0f - 0.45f * onTarget);
                float base0 = 200.0f * t;
                for (int i = 0; i < dots; ++i) {
                    double ang = Math.toRadians(base0 + (float)i * 360.0f / (float)dots);
                    CrosshairRenderer.dot((float)Math.cos(ang) * r, (float)Math.sin(ang) * r, Math.max(1.5f * k, th * 1.2f), true, 0.9f);
                }
                break;
            }
            case PULSE: {
                CrosshairRenderer.dot(0.0f, 0.0f, Math.max(2.0f * k, th * 1.4f), true, 1.0f);
                float phase = t * 0.8f % 1.0f;
                CrosshairRenderer.arc(Math.max(0.5f, s * 2.0f * phase), Math.max(0.75f * k, th * 0.8f), 0.0f, 360.0f, false, (1.0f - phase) * 0.9f);
                break;
            }
            case RETICLE: {
                float l0 = g + 1.0f * k;
                float l1 = g + s * 2.6f;
                CrosshairRenderer.line(l0, 0.0f, l1, 0.0f, th, false, 1.0f);
                CrosshairRenderer.line(-l0, 0.0f, -l1, 0.0f, th, false, 1.0f);
                CrosshairRenderer.line(0.0f, l0, 0.0f, l1, th, false, 1.0f);
                CrosshairRenderer.line(0.0f, -l0, 0.0f, -l1, th, false, 1.0f);
                CrosshairRenderer.arc(s * 1.3f, Math.max(0.75f * k, th * 0.75f), 0.0f, 360.0f, false, 0.8f);
                break;
            }
        }
        if (def.dot.get() && style != CrosshairStyle.CLASSIC && style != CrosshairStyle.VANILLA) {
            CrosshairRenderer.dot(0.0f, 0.0f, def.dotSize.getFloat() * k, def.dotShape.get() == CrosshairDef.Ends.ROUNDED, def.dotOpacity.getFloat());
        }
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b((float)cx, (float)cy, (float)0.0f);
        if (rot % 360.0f != 0.0f) {
            GlStateManager.func_179114_b((float)rot, (float)0.0f, (float)0.0f, (float)1.0f);
        }
        GlStateManager.func_179090_x();
        if (def.glow.get() || style == CrosshairStyle.RED_DOT) {
            float gs = def.glow.get() ? def.glowStrength.getFloat() : 0.45f;
            CrosshairRenderer.setBlend(CrosshairDef.Blend.ADDITIVE);
            int gc = base;
            for (int layer = 0; layer < 2; ++layer) {
                float grow = (layer == 0 ? 3.0f : 7.0f) * k;
                float ga = alphaAll * gs * (layer == 0 ? 0.4f : 0.18f);
                CrosshairRenderer.emit(gc, ga, grow, snap, false, rounded);
            }
        }
        if (def.outline.get()) {
            CrosshairRenderer.setBlend(CrosshairDef.Blend.NORMAL);
            int oc = def.outlineColor.getColor(0.5f, time);
            float ot = def.outlineThickness.getFloat() * k;
            CrosshairRenderer.emit(oc, alphaAll * def.outlineOpacity.getFloat(), ot * 2.0f, snap, true, rounded);
        }
        CrosshairRenderer.setBlend(blend);
        CrosshairRenderer.emit(blend == CrosshairDef.Blend.INVERT ? ColorUtil.lerp(base, -1, 0.0f) : base, alphaAll, 0.0f, snap, false, rounded);
        GlStateManager.func_179098_w();
        GlStateManager.func_179121_F();
        Ui.premultiplied(false);
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
    }

    static void drawExtras(CrosshairDef def, CrosshairState st, Reactions rx, float cx, float cy, float opacity) {
        float k = st.scale;
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b((float)cx, (float)cy, (float)0.0f);
        GlStateManager.func_179090_x();
        CrosshairRenderer.setBlend(CrosshairDef.Blend.NORMAL);
        float ring = Math.max(10.0f, CrosshairRenderer.extent(def) + 6.0f) * k;
        if (rx.bowCharge && st.bow >= 0.0f) {
            float flash;
            float strength = rx.bowStrength;
            Ui.arc(0.0f, 0.0f, ring, 2.5f * k, 0.0f, 360.0f, false, ColorUtil.mulAlpha(-16777216, 0.35f * opacity * strength));
            Ui.arc(0.0f, 0.0f, ring, 1.6f * k, 0.0f, 360.0f, false, ColorUtil.mulAlpha(rx.bowColor, 0.22f * opacity * strength));
            if (st.bow > 0.001f) {
                Ui.arc(0.0f, 0.0f, ring, 1.6f * k, 0.0f, 360.0f * Math.min(1.0f, st.bow), true, ColorUtil.mulAlpha(rx.bowColor, opacity * strength));
            }
            if (st.bow >= 1.0f && (flash = Math.max(0.0f, 1.0f - st.bowFull / 0.35f)) > 0.0f) {
                Ui.arc(0.0f, 0.0f, ring + 2.0f * k * flash, (1.6f + 4.0f * flash) * k, 0.0f, 360.0f, false, ColorUtil.mulAlpha(-1, flash * 0.8f * opacity * strength));
            }
        }
        if (rx.blocking && st.blocking > 0.01f) {
            float under = (CrosshairRenderer.extent(def) + 5.0f) * k;
            float w = 5.0f * k;
            float top = under;
            float mid = under + 6.0f * k;
            float bottom = under + 11.0f * k;
            int col = ColorUtil.mulAlpha(rx.blockColor, st.blocking * opacity * rx.blockStrength);
            float th = 1.5f * k;
            Ui.line(-w, top, w, top, th, true, col);
            Ui.line(-w, top, -w, mid, th, true, col);
            Ui.line(w, top, w, mid, th, true, col);
            Ui.line(-w, mid, 0.0f, bottom, th, true, col);
            Ui.line(w, mid, 0.0f, bottom, th, true, col);
        }
        GlStateManager.func_179098_w();
        GlStateManager.func_179121_F();
    }

    static float extent(CrosshairDef def) {
        return CrosshairRenderer.extent(def, def.style.get());
    }

    static float reachWithExtras(CrosshairDef def, CrosshairState st, Reactions rx) {
        float r = CrosshairRenderer.extent(def);
        if (rx.bowCharge && st.bow >= 0.0f) {
            r = Math.max(r, Math.max(10.0f, r + 6.0f) + 4.0f);
        }
        return r;
    }

    static float extent(CrosshairDef def, CrosshairStyle style) {
        switch (style) {
            case CLASSIC: {
                float r = 0.0f;
                if (def.inner.show.get()) {
                    r = Math.max(r, def.inner.offset.getFloat() + def.inner.length.getFloat());
                }
                if (def.outer.show.get()) {
                    r = Math.max(r, def.outer.offset.getFloat() + def.outer.length.getFloat());
                }
                return Math.max(4.0f, r);
            }
            case VANILLA: {
                return 8.0f;
            }
            case SHOTGUN: {
                return def.size.getFloat() * 1.8f + def.gap.getFloat() + 3.5f;
            }
            case RETICLE: {
                return def.gap.getFloat() + def.size.getFloat() * 2.6f;
            }
            case RED_DOT: {
                return def.size.getFloat() * 1.5f;
            }
            case PULSE: {
                return def.size.getFloat() * 2.0f;
            }
        }
        return def.size.getFloat() + Math.max(0.0f, def.gap.getFloat());
    }

    private static void classic(CrosshairDef def, CrosshairState st, float k, boolean snap) {
        boolean rounded = def.ends.get() == CrosshairDef.Ends.ROUNDED;
        for (int set = 0; set < 2; ++set) {
            CrosshairDef.LineSet ls;
            CrosshairDef.LineSet lineSet = ls = set == 0 ? def.inner : def.outer;
            if (!ls.show.get()) continue;
            float err = 0.0f;
            float spread = 0.0f;
            if (ls.moveError.get()) {
                float m = Math.min(1.4f, st.move);
                err += m;
                spread += 8.0f * k * m * ls.moveMult.getFloat();
            }
            if (ls.clickError.get()) {
                err += st.click;
                spread += 6.0f * k * st.click * ls.clickMult.getFloat();
            }
            err = Math.min(1.0f, err);
            float al = ls.opacity.getFloat() * (ls.fade.get() ? 1.0f - 0.65f * err : 1.0f);
            float off = ls.offset.getFloat() * k + spread;
            float len = ls.length.getFloat() * k;
            float lenV = ls.linked.get() ? len : ls.lengthV.getFloat() * k;
            float lt = ls.thickness.getFloat() * k;
            if (snap) {
                lt = Math.max(1.0f, (float)Math.round(lt));
                off = Math.round(off);
                len = Math.max(0.0f, (float)Math.round(len));
                lenV = Math.max(0.0f, (float)Math.round(lenV));
            }
            boolean split = set == 0 && def.split.get() && err > 0.01f;
            float drift = split ? def.splitDistance.getFloat() * k * err : 0.0f;
            float ratio = def.splitRatio.getFloat();
            for (int dir = 0; dir < 4; ++dir) {
                float sy;
                float sx;
                float l;
                boolean show;
                boolean bl = dir == 0 ? def.right.get() : (dir == 1 ? def.left.get() : (show = dir == 2 ? def.bottom.get() : def.top.get()));
                if (!show) continue;
                float f = l = dir < 2 ? len : lenV;
                if (l <= 0.0f) continue;
                float f2 = dir == 0 ? 1.0f : (sx = dir == 1 ? -1.0f : 0.0f);
                float f3 = dir == 2 ? 1.0f : (sy = dir == 3 ? -1.0f : 0.0f);
                if (split) {
                    float innerLen = l * (1.0f - ratio);
                    CrosshairRenderer.seg(sx, sy, off, off + innerLen, lt, rounded, al * CrosshairRenderer.lerp(1.0f, def.splitInner.getFloat(), err), snap);
                    CrosshairRenderer.seg(sx, sy, off + innerLen + drift, off + l + drift, lt, rounded, al * def.splitOuter.getFloat(), snap);
                    continue;
                }
                CrosshairRenderer.seg(sx, sy, off, off + l, lt, rounded, al, snap);
            }
        }
        if (def.dot.get()) {
            float ds = def.dotSize.getFloat() * k;
            if (snap) {
                ds = Math.max(1.0f, (float)Math.round(ds));
            }
            CrosshairRenderer.dot(0.0f, 0.0f, ds, def.dotShape.get() == CrosshairDef.Ends.ROUNDED, def.dotOpacity.getFloat());
        }
    }

    private static void seg(float sx, float sy, float r0, float r1, float th, boolean roundEnds, float al, boolean snap) {
        if (r1 <= r0) {
            return;
        }
        CrosshairRenderer.line(sx * r0, sy * r0, sx * r1, sy * r1, th, roundEnds, al);
    }

    private static float lerp(float x, float y, float t) {
        return x + (y - x) * t;
    }

    private static void emit(int color, float alphaAll, float grow, boolean snap, boolean outlinePass, boolean rounded) {
        block5: for (int i = 0; i < n; ++i) {
            int col = ColorUtil.mulAlpha(color | 0xFF000000, Math.min(1.0f, alphaAll * alpha[i]));
            if (col >>> 24 == 0) continue;
            switch (type[i]) {
                case 0: {
                    float dy;
                    float dx;
                    float l;
                    float th = e[i] + grow;
                    float x0 = a[i];
                    float y0 = b[i];
                    float x1 = c[i];
                    float y1 = d[i];
                    if (grow > 0.0f && (l = (float)Math.sqrt((dx = x1 - x0) * dx + (dy = y1 - y0) * dy)) > 0.0f) {
                        float ex = dx / l * grow / 2.0f;
                        float ey = dy / l * grow / 2.0f;
                        x0 -= ex;
                        y0 -= ey;
                        x1 += ex;
                        y1 += ey;
                    }
                    if (snap && (y0 == y1 || x0 == x1) && !round[i]) {
                        float lx = Math.min(x0, x1);
                        float rx = Math.max(x0, x1);
                        float ty = Math.min(y0, y1);
                        float by = Math.max(y0, y1);
                        if (y0 == y1) {
                            float y = Math.round(y0 - th / 2.0f);
                            Ui.rect(Math.round(lx), y, Math.max(1.0f, (float)(Math.round(rx) - Math.round(lx))), Math.max(1.0f, (float)Math.round(th)), col);
                            continue block5;
                        }
                        float x = Math.round(x0 - th / 2.0f);
                        Ui.rect(x, Math.round(ty), Math.max(1.0f, (float)Math.round(th)), Math.max(1.0f, (float)(Math.round(by) - Math.round(ty))), col);
                        continue block5;
                    }
                    Ui.line(x0, y0, x1, y1, th, round[i], col);
                    continue block5;
                }
                case 1: {
                    if (a[i] != 0.0f || b[i] != 0.0f) {
                        GlStateManager.func_179094_E();
                        GlStateManager.func_179109_b((float)a[i], (float)b[i], (float)0.0f);
                        Ui.arc(0.0f, 0.0f, c[i], d[i] + grow, e[i], f[i], round[i], col);
                        GlStateManager.func_179121_F();
                        continue block5;
                    }
                    Ui.arc(0.0f, 0.0f, c[i], d[i] + grow, e[i], f[i], round[i], col);
                    continue block5;
                }
                case 2: {
                    float r = (c[i] + grow) / 2.0f;
                    Ui.roundRect(a[i] - r, b[i] - r, r * 2.0f, r * 2.0f, r, col);
                    continue block5;
                }
                default: {
                    float h = (c[i] + grow) / 2.0f;
                    float x = a[i] - h;
                    float y = b[i] - h;
                    float w = h * 2.0f;
                    if (snap) {
                        x = Math.round(x);
                        y = Math.round(y);
                        w = Math.max(1.0f, (float)Math.round(w));
                    }
                    Ui.rect(x, y, w, w, col);
                    continue block5;
                }
            }
        }
    }

    private static void setBlend(CrosshairDef.Blend blend) {
        GlStateManager.func_179147_l();
        Ui.premultiplied(true);
        switch (blend) {
            case INVERT: {
                GlStateManager.func_179120_a((int)775, (int)771, (int)1, (int)771);
                break;
            }
            case ADDITIVE: {
                GlStateManager.func_179120_a((int)1, (int)1, (int)1, (int)771);
                break;
            }
            default: {
                GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
            }
        }
    }

    static void drawVanilla(float cx, float cy, float scale, float opacity) {
        Minecraft mc = Minecraft.func_71410_x();
        mc.func_110434_K().func_110577_a(Gui.field_110324_m);
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)775, (int)769, (int)1, (int)0);
        GlStateManager.func_179141_d();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)opacity);
        float x = cx - 7.0f * scale;
        float y = cy - 7.0f * scale;
        float s = 16.0f * scale;
        float u0 = 0.0f;
        float v0 = 0.0f;
        float u1 = 0.0625f;
        float v1 = 0.0625f;
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
        wr.func_181662_b((double)x, (double)(y + s), 0.0).func_181673_a((double)u0, (double)v1).func_181675_d();
        wr.func_181662_b((double)(x + s), (double)(y + s), 0.0).func_181673_a((double)u1, (double)v1).func_181675_d();
        wr.func_181662_b((double)(x + s), (double)y, 0.0).func_181673_a((double)u1, (double)v0).func_181675_d();
        wr.func_181662_b((double)x, (double)y, 0.0).func_181673_a((double)u0, (double)v0).func_181675_d();
        tess.func_78381_a();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
    }

    static final class Reactions {
        boolean target = true;
        boolean clickPulse = true;
        boolean bowCharge = true;
        boolean moveSpread;
        boolean lowHealth;
        boolean blocking;
        int targetPlayerColor = -50373;
        int targetMobColor = -20165;
        int clickColor = -1;
        int bowColor = -1;
        int moveColor = -1;
        int lowHealthColor = -57312;
        int blockColor = -7351297;
        float targetStrength = 1.0f;
        float clickStrength = 0.6f;
        float bowStrength = 1.0f;
        float moveStrength = 1.0f;
        float lowHealthStrength = 1.0f;
        float blockStrength = 1.0f;

        Reactions() {
        }
    }
}

