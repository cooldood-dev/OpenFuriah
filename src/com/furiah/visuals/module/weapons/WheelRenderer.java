/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.hud.HudGl;
import com.furiah.visuals.hud.HudGlint;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.module.watermark.IslandGlass;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponWheel;
import com.furiah.visuals.module.weapons.WheelContent;
import com.furiah.visuals.module.weapons.WheelSettings;
import com.furiah.visuals.module.weapons.WheelShapes;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.ColorSetting;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

final class WheelRenderer {
    static final long OPEN_NANOS = 190000000L;
    static final long CLOSE_NANOS = 150000000L;
    static final long STAGGER_NANOS = 150000000L;
    static final long PAGE_NANOS = 260000000L;
    private static final float PAGE_TURN = 0.75f;
    private static final float MIN_RADIUS = 70.0f;
    private final WeaponWheel wheel;
    private final WheelSettings s;
    private final WheelContent content;
    private final HudLook look = new HudLook();
    private final HudGlint.Shine shine = new HudGlint.Shine();
    private final int[] shown = new int[24];
    private final float[] lit = new float[48];
    private long lastNanos;
    private float dt;
    private int pageFrom = -1;
    private int pageDir;
    private long pageAt;
    private float selectorShown;
    float sw;
    float sh;
    float cx;
    float cy;
    float radius;
    float inner;
    private boolean fitShrunk;
    private float iconPx;
    private float bigPx;
    private long picturesNanos;
    private long backdropNanos;
    private long costPictures;
    private long costBackdrop;
    private long costWheel;
    private long costMax;
    private long costFrames;
    private int bg;
    private int slotFill;
    private int slotEdge;
    private int outline;
    private int accent;
    private int text;
    private int dim;
    private int muted;
    private int glassTint;
    private boolean glass;
    private boolean border;
    private boolean shadow;
    private boolean glint;
    private boolean minimal;

    WheelRenderer(WeaponWheel wheel, WheelSettings settings, WheelContent content) {
        this.wheel = wheel;
        this.s = settings;
        this.content = content;
    }

    void opened() {
        Arrays.fill(this.lit, 0.0f);
        this.lastNanos = 0L;
        this.pageFrom = -1;
        this.selectorShown = 0.0f;
    }

    void closed() {
        this.content.idle();
    }

    void pageTurn(int from, int to, int dir) {
        this.pageFrom = from;
        this.pageDir = dir;
        this.pageAt = ClientClock.nanos();
    }

    float visibility() {
        long now = ClientClock.nanos();
        float open = Math.min(1.0f, (float)(now - this.wheel.openedAt) / 1.9E8f);
        float v = Easing.outCubic(Math.max(0.0f, open));
        if (this.wheel.state == WeaponWheel.State.CLOSING) {
            float c = Math.min(1.0f, (float)(now - this.wheel.closedAt) / 1.5E8f);
            v *= 1.0f - Easing.inCubic(c);
        } else if (this.wheel.state == WeaponWheel.State.CLOSED || this.wheel.state == WeaponWheel.State.PENDING) {
            v = 0.0f;
        }
        return v;
    }

    private float scale() {
        long now = ClientClock.nanos();
        float open = Math.min(1.0f, Math.max(0.0f, (float)(now - this.wheel.openedAt) / 1.9E8f));
        float k = 0.84f + 0.16f * Easing.outBack(open);
        if (this.wheel.state == WeaponWheel.State.CLOSING) {
            float c = Math.min(1.0f, (float)(now - this.wheel.closedAt) / 1.5E8f);
            k *= this.wheel.picked >= 0 ? 1.0f + 0.05f * Easing.outCubic(c) : 1.0f - 0.08f * Easing.inCubic(c);
        }
        return k;
    }

    private float popIn(int k, int n) {
        long since = ClientClock.nanos() - this.wheel.openedAt - (n <= 1 ? 0L : 150000000L * (long)k / (long)n);
        return Math.max(0.0f, Math.min(1.0f, (float)since / 1.52E8f));
    }

    private static float textSize(float size, float min, float max) {
        return (float)Math.round(Math.max(min, Math.min(max, size)) * 2.0f) / 2.0f;
    }

    private void layout(float w, float h, boolean inGame) {
        float max;
        this.sw = w;
        this.sh = h;
        this.cx = w / 2.0f;
        this.cy = h / 2.0f;
        float r = this.s.size.getFloat() / 100.0f * h / 2.0f;
        this.fitShrunk = false;
        if (inGame && (max = this.roomInGame(r)) < r) {
            r = Math.max(70.0f, max);
            this.fitShrunk = true;
        }
        this.radius = r;
        this.inner = r * this.s.hole.getFloat() / 100.0f;
    }

    private float roomInGame(float wanted) {
        WaterMarkModule wm;
        float[] island;
        Minecraft mc = Minecraft.func_71410_x();
        float sf = WheelRenderer.scaleFactor(mc);
        float k = sf / Ui.px;
        float best = Float.MAX_VALUE;
        float[] hotbar = WheelRenderer.hotbarGui(mc, sf);
        if (hotbar != null) {
            best = Math.min(best, this.clearOf(hotbar, k, this.wheel.pages() > 1 ? 34.0f : 16.0f));
        }
        float[] fArray = island = (wm = FuriahsVisuals.instance.getWaterMark()) == null ? null : wm.islandBounds();
        if (island != null) {
            best = Math.min(best, this.clearOf(island, k, 16.0f));
        }
        return best == Float.MAX_VALUE ? wanted : best;
    }

    private float clearOf(float[] gui, float k, float margin) {
        float x0 = gui[0] * k;
        float y0 = gui[1] * k;
        float x1 = (gui[0] + gui[2]) * k;
        float y1 = (gui[1] + gui[3]) * k;
        float dx = Math.max(x0 - this.cx, Math.max(0.0f, this.cx - x1));
        float dy = Math.max(y0 - this.cy, Math.max(0.0f, this.cy - y1));
        float d = (float)Math.sqrt(dx * dx + dy * dy);
        return (d - margin) / 1.1f;
    }

    private static float[] hotbarGui(Minecraft mc, float sf) {
        float[] b;
        UiModule ui = FuriahsVisuals.instance.getUi();
        if (ui != null && ui.itemHud() != null && ui.itemHud().on() && (b = ui.itemHud().boundsGui()) != null) {
            return b;
        }
        float gw = (float)mc.field_71443_c / sf;
        float gh = (float)mc.field_71440_d / sf;
        float tall = mc.field_71442_b != null && mc.field_71442_b.func_78755_b() ? 29.0f : 22.0f;
        return new float[]{(float)((int)gw / 2) - 91.0f, gh - tall, 182.0f, tall};
    }

    private static float scaleFactor(Minecraft mc) {
        int f;
        int limit = mc.field_71474_y.field_74335_Z == 0 ? 1000 : mc.field_71474_y.field_74335_Z;
        for (f = 1; f < limit && mc.field_71443_c / (f + 1) >= 320 && mc.field_71440_d / (f + 1) >= 240; ++f) {
        }
        if (mc.func_152349_b() && f % 2 != 0 && f != 1) {
            --f;
        }
        return f;
    }

    private float slotIcon(float r0, float r1, int n) {
        float ring = r1 - r0;
        float mid = r0 + ring / 2.0f;
        float chord = (float)(2.0 * (double)mid * Math.sin(Math.PI / (double)Math.max(2, n)));
        float size = Math.max(14.0f, Math.min(ring * 0.86f, chord * 0.85f));
        return this.s.labels.get() == WeaponOptions.WheelLabels.UNDER ? size * 0.78f : size;
    }

    private float discOf(float r0, float R) {
        float pad = Math.max(3.0f, R * 0.035f);
        return Math.max(10.0f, r0 - pad - Math.max(4.0f, this.s.gap.getFloat() * 0.9f + 2.0f));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void prepare() {
        int[] pages;
        int[] nArray;
        long start = System.nanoTime();
        Minecraft mc = Minecraft.func_71410_x();
        float px = (float)mc.field_71440_d / 1080.0f;
        if (px <= 0.0f) {
            return;
        }
        float saved = Ui.px;
        Ui.px = px;
        try {
            this.layout((float)mc.field_71443_c / px, (float)mc.field_71440_d / px, !this.wheel.inMenu);
        }
        finally {
            Ui.px = saved;
        }
        int n = 0;
        boolean live = this.s.icons.get() == WeaponOptions.WheelIcons.LIVE;
        this.iconPx = this.slotIcon(this.inner, this.radius, this.wheel.pageCount(this.wheel.page)) * 1.15f * px;
        if (this.pageFrom >= 0 && this.pageFrom != this.wheel.page && ClientClock.nanos() - this.pageAt < 260000000L) {
            int[] nArray2 = new int[2];
            nArray2[0] = this.wheel.page;
            nArray = nArray2;
            nArray2[1] = this.pageFrom;
        } else {
            int[] nArray3 = new int[1];
            nArray = nArray3;
            nArray3[0] = this.wheel.page;
        }
        for (int p : pages = nArray) {
            int first = this.wheel.pageStart(p);
            int count = this.wheel.pageCount(p);
            for (int i = 0; i < count && n < this.shown.length; ++i) {
                this.shown[n++] = first + i;
            }
        }
        int middle = this.s.labels.get() == WeaponOptions.WheelLabels.CENTER ? (this.wheel.selected >= 0 && this.wheel.selected < this.wheel.size() ? this.wheel.selected : -1) : -2;
        this.bigPx = this.discOf(this.inner, this.radius) * 0.95f * px;
        this.content.prepare(this.shown, n, this.wheel.selected, middle, Math.round(this.iconPx), Math.round(this.bigPx), live, ClientClock.seconds());
        this.picturesNanos = System.nanoTime() - start;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void drawBackdropHud() {
        long start = System.nanoTime();
        Minecraft mc = Minecraft.func_71410_x();
        float px = (float)mc.field_71440_d / 1080.0f;
        float savedPx = Ui.px;
        GlStateManager.func_179128_n((int)5889);
        GlStateManager.func_179094_E();
        GlStateManager.func_179096_D();
        GlStateManager.func_179130_a((double)0.0, (double)mc.field_71443_c, (double)mc.field_71440_d, (double)0.0, (double)1000.0, (double)3000.0);
        GlStateManager.func_179128_n((int)5888);
        GlStateManager.func_179094_E();
        GlStateManager.func_179096_D();
        GlStateManager.func_179109_b((float)0.0f, (float)0.0f, (float)-2000.0f);
        GlStateManager.func_179152_a((float)px, (float)px, (float)1.0f);
        Ui.px = px;
        Ui.beginFrameQuick(HudGl.program());
        try {
            GlStateManager.func_179118_c();
            GlStateManager.func_179143_c((int)519);
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
            this.backdrop((float)mc.field_71443_c / px, (float)mc.field_71440_d / px, this.visibility());
        }
        finally {
            Ui.endFrame();
            Ui.px = savedPx;
            GlStateManager.func_179128_n((int)5889);
            GlStateManager.func_179121_F();
            GlStateManager.func_179128_n((int)5888);
            GlStateManager.func_179121_F();
            GlStateManager.func_179143_c((int)515);
            WheelRenderer.restoreHudState();
        }
        this.backdropNanos = System.nanoTime() - start;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void drawHud() {
        long start = System.nanoTime();
        Minecraft mc = Minecraft.func_71410_x();
        float px = (float)mc.field_71440_d / 1080.0f;
        float sf = WheelRenderer.scaleFactor(mc);
        float savedPx = Ui.px;
        GlStateManager.func_179094_E();
        GlStateManager.func_179152_a((float)(px / sf), (float)(px / sf), (float)1.0f);
        Ui.px = px;
        Ui.ensureFonts();
        Ui.beginFrameQuick(HudGl.program());
        try {
            GlStateManager.func_179118_c();
            GlStateManager.func_179143_c((int)519);
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
            this.layout((float)mc.field_71443_c / px, (float)mc.field_71440_d / px, true);
            this.wheel(this.visibility());
        }
        finally {
            Ui.endFrame();
            Ui.px = savedPx;
            GlStateManager.func_179121_F();
            GlStateManager.func_179143_c((int)515);
            WheelRenderer.restoreHudState();
        }
        this.noteCost(System.nanoTime() - start);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void drawInMenu(float menuPx) {
        long start = System.nanoTime();
        Minecraft mc = Minecraft.func_71410_x();
        float px = (float)mc.field_71440_d / 1080.0f;
        float savedPx = Ui.px;
        GlStateManager.func_179094_E();
        GlStateManager.func_179152_a((float)(px / menuPx), (float)(px / menuPx), (float)1.0f);
        Ui.px = px;
        try {
            float w = (float)mc.field_71443_c / px;
            float h = (float)mc.field_71440_d / px;
            float v = this.visibility();
            long b = System.nanoTime();
            this.backdrop(w, h, Math.max(v, 1.0E-4f));
            this.backdropNanos = System.nanoTime() - b;
            this.layout(w, h, false);
            this.wheel(v);
        }
        finally {
            Ui.px = savedPx;
            GlStateManager.func_179121_F();
        }
        this.noteCost(System.nanoTime() - start - this.backdropNanos);
    }

    private void noteCost(long wheelNanos) {
        long total = this.picturesNanos + this.backdropNanos + wheelNanos;
        this.costPictures += this.picturesNanos;
        this.costBackdrop += this.backdropNanos;
        this.costWheel += wheelNanos;
        this.costMax = Math.max(this.costMax, total);
        ++this.costFrames;
        this.backdropNanos = 0L;
        this.picturesNanos = 0L;
    }

    private static void restoreHudState() {
        GlStateManager.func_179141_d();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
        GlStateManager.func_179098_w();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    private void backdrop(float w, float h, float v) {
        boolean glass;
        if (v <= 0.002f) {
            return;
        }
        if (!this.s.blur.get()) {
            Ui.rect(0.0f, 0.0f, w, h, ColorUtil.withAlpha(-16777216, 0.16f * v));
            return;
        }
        float strength = this.s.blurStrength.getFloat() / 100.0f;
        if (!IslandGlass.hasScreen()) {
            IslandGlass.captureScreen();
        }
        boolean bl = glass = IslandGlass.hasScreen() && IslandGlass.draw(0.0f, 0.0f, w, h, 0.0f, ColorUtil.withAlpha(-16382198, 0.5f), 0, v * strength);
        if (!glass) {
            Ui.rect(0.0f, 0.0f, w, h, ColorUtil.withAlpha(-16777216, 0.4f * strength * v));
        }
    }

    private void colors(float dtSec) {
        WeaponOptions.WheelTheme theme = this.s.theme.get();
        this.look.update(HudLook.Mode.SAME, true, 1.0f, 0.0f, true, null, HudLook.Glint.SAME, Ui.px, dtSec);
        this.text = this.look.colors.text;
        this.dim = this.look.colors.dim;
        this.muted = this.look.colors.muted;
        boolean bl = this.minimal = theme == WeaponOptions.WheelTheme.MINIMAL;
        if (theme == WeaponOptions.WheelTheme.CUSTOM) {
            float opacity = this.s.backgroundOpacity.getFloat() / 100.0f;
            this.bg = ColorUtil.withAlpha(this.s.background.getColor(0.0f), opacity);
            int slot = this.s.slotColor.getColor(0.0f);
            this.slotFill = ColorUtil.withAlpha(slot, Math.max(0.35f, Math.min(1.0f, opacity + 0.12f)));
            this.slotEdge = ColorUtil.withAlpha(ColorUtil.lerp(slot, -1, 0.25f), 0.5f);
            this.accent = this.s.highlight.getColor(0.0f) | 0xFF000000;
            this.outline = this.look.colors.outline;
            this.border = this.s.border.get();
            this.glass = this.s.glass.get();
            this.glassTint = ColorUtil.withAlpha(this.s.background.getColor(0.0f), Math.max(0.3f, opacity));
            this.shadow = true;
            this.glint = false;
        } else {
            this.bg = this.look.colors.bg;
            int solid = this.bg | 0xFF000000;
            float a = (float)ColorUtil.alpha(this.bg) / 255.0f;
            this.slotFill = ColorUtil.withAlpha(ColorUtil.lerp(solid, this.text, this.look.colors.light ? 0.06f : 0.1f), Math.min(1.0f, a * 0.85f + 0.12f));
            this.slotEdge = ColorUtil.withAlpha(this.look.colors.outline, 0.7f);
            this.accent = this.look.colors.accent;
            this.outline = this.look.colors.outline;
            this.border = this.look.outline;
            this.glass = this.look.glass;
            this.glassTint = this.look.colors.glassTint;
            this.shadow = this.look.shadow;
            this.glint = this.look.glint;
        }
    }

    private int accentAt(float fraction) {
        if (this.s.theme.get() == WeaponOptions.WheelTheme.CUSTOM && this.s.highlight.getMode() != ColorSetting.Mode.STATIC) {
            return this.s.highlight.getColor(fraction) | 0xFF000000;
        }
        return this.accent;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void wheel(float v) {
        long now = ClientClock.nanos();
        this.dt = this.lastNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastNanos) / 1.0E9f);
        this.lastNanos = now;
        if (v <= 0.002f || !WheelShapes.ready()) {
            return;
        }
        this.colors(this.dt);
        float k = this.scale();
        float R = this.radius * k;
        float r0 = this.inner * k;
        float pad = Math.max(3.0f, R * 0.035f);
        float ringIn = r0 - pad;
        float ringOut = R + pad;
        float disc = this.discOf(r0, R);
        float gap = this.s.gap.getFloat() * k;
        float round = Math.max(2.0f, Math.min(12.0f, (R - r0) * 0.14f));
        Ui.pushAlphaAbsolute(1.0f);
        try {
            float turn;
            int line;
            if (!this.minimal) {
                if (this.shadow) {
                    WheelShapes.draw(this.cx, this.cy, ringIn, ringOut, 0.0, 0.0, 0.0f, 0.0f, 0.0f, 0.0f, 2, 22.0f * k, ColorUtil.withAlpha(-16777216, (this.look.colors.light ? 0.18f : 0.38f) * v));
                }
                this.panel(ringIn, ringOut, v);
                this.panel(0.0f, disc, v);
                if (this.glint) {
                    this.glintOver(ringIn, ringOut, disc, v);
                }
                if (this.border) {
                    line = ColorUtil.mulAlpha(this.outline, v);
                    WheelShapes.draw(this.cx, this.cy, ringIn, ringOut, 0.0, 0.0, 0.0f, 0.0f, 0.0f, 0.0f, 1, 1.0f / Ui.px, line);
                    WheelShapes.draw(this.cx, this.cy, 0.0f, disc, 0.0, 0.0, 0.0f, 0.0f, 0.0f, 0.0f, 1, 1.0f / Ui.px, line);
                }
            } else {
                line = ColorUtil.withAlpha(this.text, 0.3f * v);
                WheelShapes.draw(this.cx, this.cy, R - 0.75f, R + 0.75f, 0.0, 0.0, 0.0f, 0.0f, 0.0f, 0.0f, 0, 0.0f, line);
                WheelShapes.draw(this.cx, this.cy, r0 - 0.75f, r0 + 0.75f, 0.0, 0.0, 0.0f, 0.0f, 0.0f, 0.0f, 0, 0.0f, line);
            }
            float f = turn = this.pageFrom >= 0 && this.pageFrom != this.wheel.page ? Math.min(1.0f, (float)(now - this.pageAt) / 2.6E8f) : 1.0f;
            if (turn < 1.0f) {
                float e = Easing.inOutCubic(turn);
                this.slotsOf(this.pageFrom, R, r0, gap, round, v * (1.0f - e), (float)this.pageDir * e * 0.75f);
                this.slotsOf(this.wheel.page, R, r0, gap, round, v * e, (float)(-this.pageDir) * (1.0f - e) * 0.75f);
            } else {
                this.pageFrom = -1;
                this.slotsOf(this.wheel.page, R, r0, gap, round, v, 0.0f);
            }
            this.selector(r0, ringIn, v);
            this.middle(disc, v);
            if (this.wheel.pages() > 1) {
                this.dots(ringOut, v);
            }
        }
        finally {
            Ui.popAlpha();
        }
    }

    private void panel(float r0, float r1, float v) {
        boolean drawn;
        boolean bl = drawn = this.glass && WheelShapes.glass(this.cx, this.cy, r0, r1, 0.0, 0.0, 0.0f, 0.0f, 0.0f, 0.0f, this.glassTint, v);
        if (!drawn) {
            WheelShapes.draw(this.cx, this.cy, r0, r1, 0.0, 0.0, 0.0f, 0.0f, 0.0f, 0.0f, 0, 0.0f, ColorUtil.mulAlpha(this.bg, v));
        }
    }

    private void glintOver(float ringIn, float ringOut, float disc, float v) {
        float px = Ui.px;
        if (!HudGlint.shine(this.cx * px, this.cy * px, ringOut * 2.0f * px, ringOut * 2.0f * px, this.look.colors.accent, this.look.global, this.look.colors.light, 1.6f, this.shine)) {
            return;
        }
        int color = ColorUtil.mulAlpha(this.shine.color, v);
        WheelShapes.glint(this.cx, this.cy, ringIn, ringOut, 0.0, 0.0, 0.0f, 0.0f, this.shine.band, this.shine.halfWidth, this.shine.angle, this.shine.trail, color);
        WheelShapes.glint(this.cx, this.cy, 0.0f, disc, 0.0, 0.0, 0.0f, 0.0f, this.shine.band, this.shine.halfWidth, this.shine.angle, this.shine.trail, color);
    }

    private void slotsOf(int page, float R, float r0, float gap, float round, float v, float rotation) {
        int first = this.wheel.pageStart(page);
        int n = this.wheel.pageCount(page);
        if (n <= 0 || v <= 0.002f) {
            return;
        }
        double step = Math.PI * 2 / (double)n;
        double half = n == 1 ? 0.0 : step / 2.0;
        float ring = R - r0;
        float icon = this.slotIcon(r0, R, n);
        boolean under = this.s.labels.get() == WeaponOptions.WheelLabels.UNDER;
        float ts = WheelRenderer.textSize((this.radius - this.inner) * 0.1f, 7.5f, 11.0f);
        for (int i = 0; i < n; ++i) {
            int index = first + i;
            boolean on = index == this.wheel.selected && this.wheel.state != WeaponWheel.State.CLOSING || index == this.wheel.picked;
            this.lit[index] = Easing.approach(this.lit[index], on ? 1.0f : 0.0f, 18.0f, this.dt);
            float l = this.lit[index];
            float pop = this.popIn(i, n);
            float pv = v * Easing.outCubic(pop);
            if (pv <= 0.002f) continue;
            double mid = (double)i * step + (double)rotation;
            float dx = (float)Math.sin(mid);
            float dy = (float)(-Math.cos(mid));
            float lift = l * ring * 0.08f - (1.0f - Easing.outBack(pop)) * ring * 0.18f;
            float lx = dx * lift;
            float ly = dy * lift;
            int hl = this.accentAt((float)i / (float)n);
            if (!this.minimal) {
                if (l > 0.01f) {
                    WheelShapes.draw(this.cx, this.cy, r0, R, mid, half, gap, round, lx, ly, 2, 16.0f, ColorUtil.withAlpha(hl, 0.55f * l * pv));
                }
                int fill = ColorUtil.lerp(this.slotFill, ColorUtil.withAlpha(ColorUtil.lerp(this.slotFill | 0xFF000000, hl, 0.32f), Math.max((float)ColorUtil.alpha(this.slotFill) / 255.0f, 0.85f)), l);
                int edge = l > 0.01f ? ColorUtil.lerp(this.border ? this.slotEdge : this.slotEdge & 0xFFFFFF, hl, l) : (this.border ? this.slotEdge : 0);
                float width = l > 0.01f ? Math.max(1.0f, (float)Math.round(2.0f * Ui.px)) / Ui.px : 1.0f / Ui.px;
                WheelShapes.fillBorder(this.cx, this.cy, r0, R, mid, half, gap, round, lx, ly, ColorUtil.mulAlpha(fill, pv), width, ColorUtil.mulAlpha(edge, pv));
            } else {
                if (n > 1) {
                    double b = mid - half;
                    float bx = (float)Math.sin(b);
                    float by = (float)(-Math.cos(b));
                    Ui.line(this.cx + bx * (r0 + 2.0f), this.cy + by * (r0 + 2.0f), this.cx + bx * (R - 2.0f), this.cy + by * (R - 2.0f), 1.2f, true, ColorUtil.withAlpha(this.text, 0.28f * pv));
                }
                if (l > 0.01f) {
                    WheelShapes.draw(this.cx, this.cy, r0, R, mid, half, gap, round, lx, ly, 2, 14.0f, ColorUtil.withAlpha(hl, 0.18f * l * pv));
                    float sweep = (float)Math.toDegrees(step) - 6.0f;
                    Ui.arc(this.cx + lx, this.cy + ly, R + 3.0f, 3.0f, (float)Math.toDegrees(mid) - sweep / 2.0f, sweep, true, ColorUtil.withAlpha(hl, l * pv));
                }
            }
            float rad = r0 + ring * 0.5f + lift;
            float ix = this.cx + dx * rad;
            float iy = this.cy + dy * rad;
            if (under) {
                iy -= ts * 0.6f;
            }
            float size = icon * (1.0f + 0.12f * l) * (0.6f + 0.4f * Easing.outBack(pop));
            this.picture(index, ix, iy, size, pv);
            if (!under) continue;
            String name = this.content.name(index);
            float chord = (float)(2.0 * (double)rad * Math.sin(Math.max(half, 0.2))) * 0.82f;
            name = Ui.ellipsize(name, ts, Math.max(20.0f, chord), false);
            float nw = Ui.width(name, ts);
            Ui.textMiddle(name, ix - nw / 2.0f, iy + icon * 0.5f + ts * 0.55f, ts, ColorUtil.mulAlpha(ColorUtil.lerp(this.dim, this.text, l), pv), false);
        }
    }

    private void picture(int index, float x, float y, float size, float a) {
        if (this.content.picture(index, x, y, size, a)) {
            return;
        }
        String name = this.content.name(index);
        Ui.circle(x, y, size * 0.22f, ColorUtil.withAlpha(this.text, 0.12f * a));
        String letter = name == null || name.isEmpty() ? "?" : name.substring(0, 1);
        float ts = WheelRenderer.textSize((this.radius - this.inner) * 0.16f, 9.0f, 16.0f);
        Ui.textMiddle(letter, x - Ui.width(letter, ts) / 2.0f, y, ts, ColorUtil.withAlpha(this.dim, a), false);
    }

    private void selector(float r0, float ringIn, float v) {
        float len = (float)Math.sqrt(this.wheel.selX * this.wheel.selX + this.wheel.selY * this.wheel.selY);
        boolean mouse = this.s.freezeCamera.get() || this.wheel.inMenu;
        this.selectorShown = Easing.approach(this.selectorShown, mouse && this.wheel.state == WeaponWheel.State.OPEN ? Math.min(1.0f, len / 0.34f) : 0.0f, 20.0f, this.dt);
        if (this.selectorShown < 0.02f) {
            return;
        }
        float deg = (float)Math.toDegrees(Math.atan2(this.wheel.selX, -this.wheel.selY));
        int color = ColorUtil.withAlpha(this.wheel.selected >= 0 ? this.accentAt(0.0f) : this.text, (this.wheel.selected >= 0 ? 0.95f : 0.45f) * this.selectorShown * v);
        float r = Math.max(6.0f, ringIn - 3.5f);
        Ui.arc(this.cx, this.cy, r, 2.6f, deg - 13.0f, 26.0f, true, color);
    }

    private void middle(float disc, float v) {
        float steady = this.discOf(this.inner, this.radius);
        String rule = "\u2192 " + this.content.target();
        float rs = WheelRenderer.textSize(steady * 0.12f, 8.0f, 11.0f);
        rule = Ui.ellipsize(rule, rs, steady * 1.5f, false);
        if (this.s.labels.get() != WeaponOptions.WheelLabels.CENTER) {
            Ui.textMiddle(rule, this.cx - Ui.width(rule, rs) / 2.0f, this.cy, rs, ColorUtil.mulAlpha(this.muted, v), false);
            return;
        }
        int sel = this.wheel.selected >= 0 && this.wheel.selected < this.wheel.size() ? this.wheel.selected : -1;
        boolean current = sel < 0;
        float a = current ? 0.6f : 1.0f;
        float big = disc * 1.02f;
        this.content.bigPicture(sel, this.cx, this.cy - disc * 0.3f, big, v * a);
        String name = this.content.name(sel);
        float ns = WheelRenderer.textSize(steady * 0.2f, 11.0f, 20.0f);
        name = Ui.ellipsize(name, ns, steady * 1.6f, true);
        float ny = this.cy + steady * 0.3f;
        Ui.textMiddle(name, this.cx - Ui.widthBold(name, ns) / 2.0f, ny, ns, ColorUtil.mulAlpha(this.text, v * (current ? 0.75f : 1.0f)), true);
        String sub = this.content.detail(sel);
        if (current) {
            sub = "Now: " + sub;
        }
        float ss = WheelRenderer.textSize(steady * 0.13f, 8.0f, 12.0f);
        sub = Ui.ellipsize(sub, ss, steady * 1.6f, false);
        Ui.textMiddle(sub, this.cx - Ui.width(sub, ss) / 2.0f, ny + ns * 0.95f, ss, ColorUtil.mulAlpha(this.dim, v), false);
        Ui.textMiddle(rule, this.cx - Ui.width(rule, rs) / 2.0f, this.cy + steady * 0.74f, rs, ColorUtil.mulAlpha(this.muted, v), false);
    }

    private void dots(float ringOut, float v) {
        int n = this.wheel.pages();
        float y = this.cy + ringOut + 16.0f;
        float w = 0.0f;
        for (int i = 0; i < n; ++i) {
            w += (i == this.wheel.page ? 18.0f : 7.0f) + (i > 0 ? 6.0f : 0.0f);
        }
        float x = this.cx - w / 2.0f;
        for (int i = 0; i < n; ++i) {
            boolean on = i == this.wheel.page;
            float dw = on ? 18.0f : 7.0f;
            Ui.roundRect(x, y - 3.5f, dw, 7.0f, 3.5f, on ? ColorUtil.withAlpha(this.accentAt(0.0f), v) : ColorUtil.withAlpha(this.text, 0.35f * v));
            x += dw + 6.0f;
        }
    }

    String layoutForTest() {
        return String.format(Locale.ROOT, "radius %.0f, hole %.0f, middle at %.0f,%.0f of %.0fx%.0f, shrunk %s, picture %.0f px, middle %.0f px", Float.valueOf(this.radius), Float.valueOf(this.inner), Float.valueOf(this.cx), Float.valueOf(this.cy), Float.valueOf(this.sw), Float.valueOf(this.sh), this.fitShrunk ? "yes" : "no", Float.valueOf(this.iconPx), Float.valueOf(this.bigPx));
    }

    String costForTest() {
        double f = Math.max(1L, this.costFrames);
        String out = String.format(Locale.ROOT, "%.3f ms a frame (pictures %.3f, backdrop %.3f, wheel %.3f; max %.3f, %d frames)", this.costFrames == 0L ? 0.0 : (double)(this.costPictures + this.costBackdrop + this.costWheel) / 1000000.0 / f, (double)this.costPictures / 1000000.0 / f, (double)this.costBackdrop / 1000000.0 / f, (double)this.costWheel / 1000000.0 / f, (double)this.costMax / 1000000.0, this.costFrames);
        this.costFrames = 0L;
        this.costMax = 0L;
        this.costWheel = 0L;
        this.costBackdrop = 0L;
        this.costPictures = 0L;
        return out;
    }
}

