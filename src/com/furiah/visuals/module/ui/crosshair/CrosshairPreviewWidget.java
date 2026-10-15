/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.client.renderer.texture.ITextureObject
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.module.ui.crosshair;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.module.misc.skins.SkinHooks;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.module.ui.crosshair.CrosshairDef;
import com.furiah.visuals.module.ui.crosshair.CrosshairElement;
import com.furiah.visuals.module.ui.crosshair.CrosshairRenderer;
import com.furiah.visuals.module.ui.crosshair.CrosshairState;
import com.furiah.visuals.module.ui.crosshair.CrosshairStyle;
import com.furiah.visuals.module.ui.crosshair.HitMarkers;
import com.furiah.visuals.module.ui.crosshair.MenuPixels;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.util.ResourceLocation;

final class CrosshairPreviewWidget
extends RowWidget {
    private static final float CHIPS_H = 20.0f;
    private static final float BOX_H = 120.0f;
    private static final float BG_H = 16.0f;
    private static final float TEXT = 8.4f;
    private static final String[] BACKGROUNDS = new String[]{"Sky", "Grass", "Cave", "Nether", "Snow", "Player"};
    private static final int PLAYER = 5;
    private static final String[] TESTS = new String[]{"On Target", "Hit", "Crit", "Combo", "Kill", "Move", "Click", "Bow Charge", "Zoom", "Low Health"};
    private static final int T_TARGET = 0;
    private static final int T_HIT = 1;
    private static final int T_CRIT = 2;
    private static final int T_COMBO = 3;
    private static final int T_KILL = 4;
    private static final int T_MOVE = 5;
    private static final int T_CLICK = 6;
    private static final int T_BOW = 7;
    private static final int T_ZOOM = 8;
    private static final int T_LOW = 9;
    private static int background;
    private static DynamicTexture[] textures;
    private final CrosshairElement element;
    private final CrosshairState st = new CrosshairState();
    private final HitMarkers markers = new HitMarkers();
    private boolean target;
    private boolean move;
    private boolean zoom;
    private boolean low;
    private long bowStart = -1L;
    private final List<Long> pendingHits = new ArrayList<Long>();
    private final Pill[] testPills = new Pill[TESTS.length];
    private final float[] chipHover = new float[CrosshairElement.COUNT];
    private final float[] bgHover = new float[BACKGROUNDS.length];
    private final float[] chipX = new float[CrosshairElement.COUNT];
    private final float[] chipW = new float[CrosshairElement.COUNT];
    private final float[] bgX = new float[BACKGROUNDS.length];
    private final float[] bgW = new float[BACKGROUNDS.length];
    private float testsH = 20.0f;

    CrosshairPreviewWidget(CrosshairElement element) {
        this.element = element;
        for (int i = 0; i < this.testPills.length; ++i) {
            this.testPills[i] = new Pill();
        }
        element.lastPreview = this;
    }

    static void backgroundForTest(int which) {
        background = Math.max(0, Math.min(BACKGROUNDS.length - 1, which));
    }

    private float boxY() {
        return this.y + 20.0f + 5.0f;
    }

    private float bgY() {
        return this.boxY() + 120.0f + 5.0f;
    }

    private float testsY() {
        return this.bgY() + 16.0f + 6.0f;
    }

    @Override
    public float height() {
        return this.testsY() - this.y + this.testsH + 4.0f;
    }

    private CrosshairDef shownDef() {
        int e = this.element.editing();
        if (this.zoom) {
            switch (this.element.zoom.get()) {
                case OWN: {
                    return this.element.defs[CrosshairElement.ZOOMED];
                }
                case HIDDEN: {
                    return null;
                }
            }
        }
        return this.element.defs[e];
    }

    private void update(float dt, long now) {
        this.st.time = (float)ColorSetting.clock();
        this.st.target = Easing.approach(this.st.target, this.target ? 1.0f : 0.0f, 12.0f, dt);
        this.st.targetPlayer = background == 5;
        this.st.move = Easing.approach(this.st.move, this.move ? 1.2f : 0.0f, this.move ? 10.0f : 6.0f, dt);
        this.st.lowHealth = Easing.approach(this.st.lowHealth, this.low ? 1.0f : 0.0f, 5.0f, dt);
        this.st.click = Math.max(0.0f, this.st.click - dt / 0.15f);
        this.st.blocking = 0.0f;
        if (this.bowStart < 0L && this.element.editing() == CrosshairElement.AIMING && !this.zoom) {
            this.bowStart = now;
        }
        if (this.bowStart >= 0L) {
            float t = (float)(now - this.bowStart) / 1.0E9f;
            if (t > 1.9f) {
                this.bowStart = this.element.editing() == CrosshairElement.AIMING ? now + 400000000L : -1L;
                this.st.bow = -1.0f;
            } else if (t >= 0.0f) {
                this.st.bow = Math.min(1.0f, (t * t + 2.0f * t) / 3.0f);
                this.st.bowFull = this.st.bow >= 1.0f ? t - 1.0f : 0.0f;
            } else {
                this.st.bow = -1.0f;
            }
        } else {
            this.st.bow = -1.0f;
        }
        for (int i = this.pendingHits.size() - 1; i >= 0; --i) {
            if (now < this.pendingHits.get(i)) continue;
            this.pendingHits.remove(i);
            this.markers.hit(null, false, now);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void render(float mx, float my, float dt, int accent) {
        long now = ClientClock.nanos();
        this.update(dt, now);
        Ui.textMiddle("Editing", this.x, this.y + 10.0f, 8.4f, Theme.TEXT_MUTED, false);
        float cx = this.x + Ui.width("Editing", 8.4f) + 10.0f;
        int editing = this.element.editing();
        for (int i = 0; i < CrosshairElement.COUNT; ++i) {
            this.chipW[i] = 0.0f;
            if (!this.element.inUse(i)) continue;
            String label = CrosshairElement.title(i);
            float cw = Ui.width(label, 8.4f) + 16.0f;
            if (cx + cw > this.x + this.w) break;
            this.chipX[i] = cx;
            this.chipW[i] = cw;
            boolean over = mx >= cx && mx < cx + cw && my >= this.y && my < this.y + 20.0f;
            this.chipHover[i] = Easing.approach(this.chipHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            if (i == editing) {
                Ui.roundRect(cx, this.y, cw, 20.0f, 10.0f, Theme.ACCENT_SOFT);
                Ui.accentOutline(cx, this.y, cw, 20.0f, 10.0f, 0.9f, accent);
            } else {
                Ui.surface(cx, this.y, cw, 20.0f, 10.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.chipHover[i]));
            }
            Ui.textMiddle(label, cx + 8.0f, this.y + 10.0f, 8.4f, i == editing ? Theme.TEXT : Theme.TEXT_DIM, i == editing);
            cx += cw + 5.0f;
        }
        float bx = this.x;
        float by = this.boxY();
        float bw = this.w;
        float bh = 120.0f;
        this.drawBackground(bx, by, bw, bh);
        CrosshairDef def = this.shownDef();
        Ui.pushScissor(bx, by, bw, bh);
        MenuPixels.begin(bx + bw / 2.0f, by + bh / 2.0f);
        try {
            CrosshairRenderer.Reactions rx = this.element.reactions();
            if (def != null) {
                this.st.scale = CrosshairElement.scaleOf(def);
                float keep = 1.0f - this.markers.skullCover(this.element, now);
                if (def.style.get() == CrosshairStyle.VANILLA) {
                    float sf = new ScaledResolution(Minecraft.func_71410_x()).func_78325_e();
                    CrosshairRenderer.drawVanilla(-sf, -sf, sf, keep);
                } else {
                    CrosshairRenderer.draw(def, this.st, rx, 0.0f, 0.0f, keep, 1.0f);
                }
                CrosshairRenderer.drawExtras(def, this.st, rx, 0.0f, 0.0f, keep);
            }
            CrosshairDef markerDef = def != null ? def : this.element.defs[0];
            this.markers.draw(this.element, 0.0f, 0.0f, CrosshairElement.scaleOf(markerDef), def != null ? CrosshairRenderer.reachWithExtras(def, this.st, rx) : 0.0f, 0.0f, now);
        }
        finally {
            MenuPixels.end();
            Ui.popScissor();
        }
        Ui.outline(bx, by, bw, bh, 8.0f, 0.8f, 0x30FFFFFF);
        String what = def == null ? (this.zoom ? "Hidden while zoomed" : "Hidden") : (this.zoom && this.element.zoom.get() == CrosshairElement.ZoomUse.OWN ? "Zoomed crosshair" : CrosshairElement.title(editing) + (editing == 0 ? " crosshair" : ""));
        float lw = Ui.width(what, 7.6f) + 12.0f;
        Ui.roundRect(bx + 5.0f, by + 5.0f, lw, 13.0f, 6.5f, -1946157056);
        Ui.textMiddle(what, bx + 11.0f, by + 11.5f, 7.6f, -251658241, false);
        float gx = bx;
        float gy = this.bgY();
        Ui.textMiddle("Background", gx, gy + 8.0f, 7.6f, Theme.TEXT_MUTED, false);
        gx += Ui.width("Background", 7.6f) + 8.0f;
        for (int i = 0; i < BACKGROUNDS.length; ++i) {
            float tw = Ui.width(BACKGROUNDS[i], 7.6f) + 12.0f;
            this.bgX[i] = gx;
            this.bgW[i] = tw;
            boolean over = mx >= gx && mx < gx + tw && my >= gy && my < gy + 16.0f;
            this.bgHover[i] = Easing.approach(this.bgHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            if (i == background) {
                Ui.roundRect(gx, gy, tw, 16.0f, 8.0f, Theme.ACCENT_SOFT);
            } else if (this.bgHover[i] > 0.01f) {
                Ui.roundRect(gx, gy, tw, 16.0f, 8.0f, ColorUtil.withAlpha(Theme.TEXT, 0.06f * this.bgHover[i]));
            }
            Ui.textMiddle(BACKGROUNDS[i], gx + 6.0f, gy + 8.0f, 7.6f, i == background ? Theme.TEXT : Theme.TEXT_DIM, false);
            gx += tw + 2.0f;
        }
        float tx = this.x;
        float ty = this.testsY();
        for (int i = 0; i < TESTS.length; ++i) {
            float tw = Ui.width(TESTS[i], 8.8f) + 20.0f;
            if (tx > this.x && tx + tw > this.x + this.w) {
                tx = this.x;
                ty += 25.0f;
            }
            this.testPills[i].layout(tx, ty, TESTS[i]);
            this.testPills[i].draw(TESTS[i], mx, my, dt, accent, this.toggled(i), true);
            tx += tw + 5.0f;
        }
        this.testsH = ty - this.testsY() + 20.0f;
    }

    private boolean toggled(int test) {
        switch (test) {
            case 0: {
                return this.target;
            }
            case 5: {
                return this.move;
            }
            case 8: {
                return this.zoom;
            }
            case 9: {
                return this.low;
            }
            case 7: {
                return this.bowStart >= 0L;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        long now = ClientClock.nanos();
        if (my >= this.y && my < this.y + 20.0f) {
            for (int i = 0; i < CrosshairElement.COUNT; ++i) {
                if (!(this.chipW[i] > 0.0f) || !(mx >= this.chipX[i]) || !(mx < this.chipX[i] + this.chipW[i])) continue;
                this.element.edit(i);
                this.zoom = false;
                this.bowStart = -1L;
                ModSounds.gui(Sfx.SELECT);
                return true;
            }
            return true;
        }
        float gy = this.bgY();
        if (my >= gy && my < gy + 16.0f) {
            for (int i = 0; i < BACKGROUNDS.length; ++i) {
                if (!(mx >= this.bgX[i]) || !(mx < this.bgX[i] + this.bgW[i])) continue;
                background = i;
                ModSounds.gui(Sfx.SELECT);
                return true;
            }
            return true;
        }
        for (int i = 0; i < TESTS.length; ++i) {
            if (!this.testPills[i].contains(mx, my)) continue;
            this.test(i, now);
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        return true;
    }

    void test(int i, long now) {
        switch (i) {
            case 0: {
                this.target = !this.target;
                break;
            }
            case 1: {
                this.markers.hit(null, false, now);
                break;
            }
            case 2: {
                this.markers.hit(null, true, now);
                break;
            }
            case 3: {
                for (int k = 0; k < 4; ++k) {
                    this.pendingHits.add(now + (long)k * 110000000L);
                }
                break;
            }
            case 4: {
                this.markers.kill(now);
                break;
            }
            case 5: {
                this.move = !this.move;
                break;
            }
            case 6: {
                this.st.click = 1.0f;
                break;
            }
            case 7: {
                this.bowStart = this.bowStart >= 0L ? -1L : now;
                break;
            }
            case 8: {
                this.zoom = !this.zoom;
                break;
            }
            case 9: {
                this.low = !this.low;
                break;
            }
        }
    }

    @Override
    public String tooltip(float mx, float my) {
        if (my >= this.y && my < this.y + 20.0f) {
            for (int i = 0; i < CrosshairElement.COUNT; ++i) {
                if (!(this.chipW[i] > 0.0f) || !(mx >= this.chipX[i]) || !(mx < this.chipX[i] + this.chipW[i])) continue;
                return "Edit the " + CrosshairElement.title(i).toLowerCase(Locale.ROOT) + " crosshair (the options below change it)";
            }
            return "Situational crosshairs set to Own show here too";
        }
        for (int i = 0; i < TESTS.length; ++i) {
            if (!this.testPills[i].contains(mx, my)) continue;
            switch (i) {
                case 0: {
                    return "A player (Player background) or mob under the crosshair: on and off";
                }
                case 3: {
                    return "Four quick hits";
                }
                case 8: {
                    return "As if zoomed in: on and off";
                }
                case 7: {
                    return "Draws a bow: the charge ring fills, then flashes";
                }
                case 5: {
                    return "As if moving: on and off";
                }
                case 9: {
                    return "As if at low health: on and off";
                }
            }
            return null;
        }
        return null;
    }

    private void drawBackground(float bx, float by, float bw, float bh) {
        DynamicTexture tex = CrosshairPreviewWidget.texture(background);
        float aspect = bw / bh;
        float u0 = 0.0f;
        float u1 = 1.0f;
        float v0 = 0.0f;
        float v1 = 1.0f;
        float texAspect = 3.0f;
        if (aspect >= texAspect) {
            float span = texAspect / aspect;
            v0 = 0.5f - span / 2.0f;
            v1 = 0.5f + span / 2.0f;
        } else {
            float span = aspect / texAspect;
            u0 = 0.5f - span / 2.0f;
            u1 = 0.5f + span / 2.0f;
        }
        Ui.roundedImage(tex.func_110552_b(), bx, by, bw, bh, 8.0f, u0, v0, u1, v1, -1);
        if (background == 5) {
            CrosshairPreviewWidget.drawFace(bx + bw / 2.0f, by + bh / 2.0f, bh * 0.78f);
        }
    }

    private static void drawFace(float cx, float cy, float size) {
        Minecraft mc = Minecraft.func_71410_x();
        ResourceLocation skin = SkinHooks.ownSkin();
        mc.func_110434_K().func_110577_a(skin);
        ITextureObject t = mc.func_110434_K().func_110581_b(skin);
        if (t == null) {
            return;
        }
        int id = t.func_110552_b();
        float x = cx - size / 2.0f;
        float y = cy - size / 2.0f;
        Ui.image(id, x, y, size, size, 0.125f, 0.125f, 0.25f, 0.25f, -1);
        float hat = size * 1.125f;
        Ui.image(id, cx - hat / 2.0f, cy - hat / 2.0f, hat, hat, 0.625f, 0.125f, 0.75f, 0.25f, -1);
    }

    private static DynamicTexture texture(int which) {
        if (textures == null) {
            textures = new DynamicTexture[BACKGROUNDS.length];
        }
        if (textures[which] == null) {
            DynamicTexture t = new DynamicTexture(96, 32);
            int[] px = t.func_110565_c();
            for (int y = 0; y < 32; ++y) {
                for (int x = 0; x < 96; ++x) {
                    px[y * 96 + x] = CrosshairPreviewWidget.pixel(which, x, y);
                }
            }
            t.func_110564_a();
            CrosshairPreviewWidget.textures[which] = t;
        }
        return textures[which];
    }

    private static int pixel(int which, int x, int y) {
        float n = CrosshairPreviewWidget.hash(x, y, which * 977);
        float n2 = CrosshairPreviewWidget.hash(x / 3, y / 3, which * 131 + 7);
        switch (which) {
            case 1: {
                float k = 0.82f + 0.18f * n + (n2 > 0.86f ? -0.12f : 0.0f);
                return CrosshairPreviewWidget.rgb(84.0f * k, 146.0f * k, 50.0f * k);
            }
            case 2: {
                float k = 0.35f + 0.1f * n;
                if (n2 > 0.93f && n > 0.4f) {
                    return CrosshairPreviewWidget.rgb(28.0f, 28.0f, 30.0f);
                }
                return CrosshairPreviewWidget.rgb(125.0f * k, 125.0f * k, 130.0f * k);
            }
            case 3: {
                float k = 0.7f + 0.3f * n;
                float glow = Math.max(0.0f, (float)(y - 22) / 10.0f);
                return CrosshairPreviewWidget.rgb(110.0f * k + 140.0f * glow, 38.0f * k + 70.0f * glow, 38.0f * k);
            }
            case 4: {
                float k = 0.93f + 0.07f * n;
                return CrosshairPreviewWidget.rgb(236.0f * k, 242.0f * k, 252.0f * k);
            }
        }
        float t = (float)y / 31.0f;
        int r = (int)(110.0f + 60.0f * t);
        int g = (int)(160.0f + 45.0f * t);
        int b = 255;
        if (which == 0 && y >= 2 && y <= 12) {
            float band = 1.0f - Math.abs((float)y - 7.0f) / 6.0f;
            float c = CrosshairPreviewWidget.valueNoise((float)x / 10.0f, (float)y / 4.0f, 41) * band;
            if (c > 0.42f) {
                float shade = y > 8 ? 0.93f : 1.0f;
                return CrosshairPreviewWidget.rgb(246.0f * shade, 249.0f * shade, 255.0f * shade);
            }
        }
        return CrosshairPreviewWidget.rgb(r, g, b);
    }

    private static float valueNoise(float x, float y, int seed) {
        int xi = (int)Math.floor(x);
        int yi = (int)Math.floor(y);
        float fx = x - (float)xi;
        float fy = y - (float)yi;
        float sx = fx * fx * (3.0f - 2.0f * fx);
        float sy = fy * fy * (3.0f - 2.0f * fy);
        float a = CrosshairPreviewWidget.hash(xi, yi, seed);
        float b = CrosshairPreviewWidget.hash(xi + 1, yi, seed);
        float c = CrosshairPreviewWidget.hash(xi, yi + 1, seed);
        float d = CrosshairPreviewWidget.hash(xi + 1, yi + 1, seed);
        float top = a + (b - a) * sx;
        float bottom = c + (d - c) * sx;
        return top + (bottom - top) * sy;
    }

    private static float hash(int x, int y, int seed) {
        int h = x * 374761393 + y * 668265263 + seed * Integer.MAX_VALUE;
        h = (h ^ h >>> 13) * 1274126177;
        h ^= h >>> 16;
        return (float)(h & 0xFFFF) / 65535.0f;
    }

    private static int rgb(float r, float g, float b) {
        int ri = Math.max(0, Math.min(255, Math.round(r)));
        int gi = Math.max(0, Math.min(255, Math.round(g)));
        int bi = Math.max(0, Math.min(255, Math.round(b)));
        return 0xFF000000 | ri << 16 | gi << 8 | bi;
    }
}

