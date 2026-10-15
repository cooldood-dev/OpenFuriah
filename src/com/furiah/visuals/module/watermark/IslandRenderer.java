/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.entity.boss.BossStatus
 *  org.lwjgl.input.Mouse
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.UiProbe;
import com.furiah.visuals.hud.HudEditor;
import com.furiah.visuals.hud.HudGlint;
import com.furiah.visuals.hud.HudPanel;
import com.furiah.visuals.module.ui.UiHooks;
import com.furiah.visuals.module.watermark.ChatDetect;
import com.furiah.visuals.module.watermark.DiscordView;
import com.furiah.visuals.module.watermark.FvItem;
import com.furiah.visuals.module.watermark.IslandCheck;
import com.furiah.visuals.module.watermark.IslandDraw;
import com.furiah.visuals.module.watermark.IslandGlass;
import com.furiah.visuals.module.watermark.IslandItem;
import com.furiah.visuals.module.watermark.IslandStyle;
import com.furiah.visuals.module.watermark.ModulesPanel;
import com.furiah.visuals.module.watermark.SettingsItem;
import com.furiah.visuals.module.watermark.SettingsView;
import com.furiah.visuals.module.watermark.Spring;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.sound.ModSounds;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.boss.BossStatus;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

final class IslandRenderer {
    private static final float MARGIN = 10.0f;
    private static final float OMEGA = 17.0f;
    private static final float CROSSFADE = 0.3f;
    private static final float MOVE = 0.3f;
    private static final float VIS_FADE = 0.18f;
    private static final float TOOLTIP_DELAY = 0.35f;
    private static final float MAX_NOTICE = 420.0f;
    private static final Object NORMAL = new Object();
    private static final Object SETTINGS = new Object();
    private static final Object DISCORD = new Object();
    private static final float PANEL_BAR_FADE = 0.1f;
    private static final float PANEL_CONTENT_FADE = 0.08f;
    private static final int ACT_NOTICE = 900;
    private final WaterMarkModule wm;
    private final IslandDraw d = new IslandDraw();
    private final IslandStyle s = new IslandStyle();
    private final SettingsView settings;
    private final ModulesPanel panel;
    private final DiscordView discord;
    private final IslandItem.Hit hover = new IslandItem.Hit();
    private long lastNanos;
    private long idleFrame = -1L;
    private long idleNanos;
    private float dt;
    private float p = 1.0f;
    private int cachedSf;
    private int sfWidth;
    private int sfHeight;
    private int sfScale;
    private boolean sfUnicode;
    private float vis;
    private WaterMarkModule.Anchor shownAnchor;
    private WaterMarkModule.Anchor fromAnchor;
    private WaterMarkModule.Anchor align = WaterMarkModule.Anchor.TOP_CENTER;
    private float moveT = 1.0f;
    private final Spring avoidTop = new Spring();
    private final Spring avoidBottom = new Spring();
    private Object layer = NORMAL;
    private Object oldLayer;
    private float mix = 1.0f;
    private final Spring middle = new Spring();
    private boolean locked = true;
    private boolean narrow;
    private WaterMarkModule.Notice capsule;
    private float capsuleA;
    private final Spring grow = new Spring();
    private boolean panelWanted;
    private boolean rowsStarted;
    private float barFade = 1.0f;
    private float panelHeaderA;
    private float panelRowsA;
    private float panelRowsT = -1.0f;
    private float grownFrom;
    private float barPillW;
    private float pillX;
    private float pillY;
    private float pillW;
    private float pillH;
    private float cy;
    private float fvBlock;
    private float middleX;
    private float middleW;
    private float gearX;
    private float normalW;
    private float settingsW;
    private float discordW;
    private float layerX;
    private float capX;
    private float capY;
    private float capW;
    private float capH;
    private boolean laidOut;
    private float screenX;
    private float screenY;
    private float screenW;
    private float screenH;
    private float screenPillW;
    private float screenPillH;
    private long screenAtMs;
    private long interactiveUntilMs;
    private boolean interactiveNow;
    private float hoverA;
    private float hx;
    private float hy;
    private float hw;
    private float hh;
    private float lastMx = Float.NaN;
    private float lastMy = Float.NaN;
    private long lastProbeMs;
    private String tooltip;
    private float tooltipTime;
    private boolean pressedOnIsland;
    private boolean glDepth;
    private boolean glCull;
    private boolean glBlend;
    private boolean glAlpha;
    private boolean glLighting;
    private int glShade;
    private int glSrcRgb;
    private int glDstRgb;
    private int glSrcA;
    private int glDstA;
    private float costMs = -1.0f;
    private long costShownMs;
    private String costText;
    private float previewX;
    private float previewY;
    private float previewU;
    float roomForTest = Float.NaN;
    int panelSwitchColor;

    IslandRenderer(WaterMarkModule wm) {
        this.wm = wm;
        this.settings = new SettingsView(wm);
        this.panel = new ModulesPanel(wm);
        this.discord = new DiscordView(wm);
        this.grow.snap(0.0f);
    }

    IslandDraw draw() {
        return this.d;
    }

    SettingsView settingsView() {
        return this.settings;
    }

    ModulesPanel modulesPanel() {
        return this.panel;
    }

    private boolean panelShowing() {
        return this.panelWanted && this.grow.value >= 0.98f && this.panelHeaderA >= 0.5f;
    }

    DiscordView discordView() {
        return this.discord;
    }

    boolean isInteractive() {
        return ClientClock.millis() < this.interactiveUntilMs;
    }

    void renderHud() {
        boolean want;
        Minecraft mc = Minecraft.func_71410_x();
        GuiScreen screen = mc.field_71462_r;
        boolean chat = ChatDetect.isChat(screen);
        boolean editor = HudEditor.is(screen);
        if (screen != null && !chat && !editor && this.wm.showInMenus.get()) {
            return;
        }
        if (chat || editor) {
            want = true;
        } else if (screen != null) {
            want = false;
        } else {
            boolean bl = want = !(this.wm.hideF3.get() && mc.field_71474_y.field_74330_P || this.wm.hideTab.get() && IslandRenderer.tabListShown(mc));
        }
        if (!want && this.vis <= 0.002f) {
            this.idle(ClientClock.nanos());
            return;
        }
        this.render(true, chat, want);
    }

    void renderOverScreen(GuiScreen screen) {
        if (screen == null || screen instanceof FuriahScreen || HudEditor.is(screen)) {
            return;
        }
        if (ChatDetect.isChat(screen)) {
            if (this.tooltip != null && this.tooltipTime >= 0.35f && this.laidOut) {
                this.drawTooltipPass();
            }
            return;
        }
        if (this.wm.showInMenus.get()) {
            this.render(false, false, true);
        }
    }

    boolean mouseInput(GuiScreen screen) {
        IslandItem.Hit h;
        float my;
        int button = Mouse.getEventButton();
        if (button < 0) {
            int wheel = Mouse.getEventDWheel();
            if (wheel != 0 && this.panelWanted && ChatDetect.isChat(screen) && this.laidOut) {
                float my2;
                Minecraft mc = Minecraft.func_71410_x();
                float mx = (float)Mouse.getEventX() / this.p;
                if (this.onIsland(mx, my2 = (float)(mc.field_71440_d - Mouse.getEventY() - 1) / this.p)) {
                    this.panel.wheel(wheel);
                    this.lastProbeMs = 0L;
                    return true;
                }
            }
            return false;
        }
        boolean down = Mouse.getEventButtonState();
        if (!down) {
            if (this.pressedOnIsland) {
                this.pressedOnIsland = false;
                return true;
            }
            return false;
        }
        if (!ChatDetect.isChat(screen) || !this.laidOut || this.vis < 0.5f || this.moveT < 1.0f) {
            return false;
        }
        Minecraft mc = Minecraft.func_71410_x();
        float mx = (float)Mouse.getEventX() / this.p;
        if (!this.onIsland(mx, my = (float)(mc.field_71440_d - Mouse.getEventY() - 1) / this.p)) {
            if (this.wm.isModulesRowOpen()) {
                this.wm.openModulesRow(false);
                this.pressedOnIsland = true;
                return true;
            }
            return false;
        }
        this.pressedOnIsland = true;
        if (button == 0 && this.hitTest(mx, my, h = new IslandItem.Hit()) && h.clickable) {
            this.click(h, mx, my);
            this.lastProbeMs = 0L;
        }
        return true;
    }

    void renderPreview(float x, float y, float w, float h, float mx, float my) {
        boolean over;
        Minecraft mc = Minecraft.func_71410_x();
        if (IslandRenderer.minimized(mc)) {
            this.idle(ClientClock.nanos());
            return;
        }
        this.wm.ensureTicked();
        this.tick(ClientClock.nanos());
        this.p = (float)mc.field_71440_d / 1080.0f * this.wm.scale.getFloat();
        float u = this.p / Ui.px;
        boolean bl = over = mx >= x && mx < x + w && my >= y && my < y + h;
        if (over) {
            this.interactiveUntilMs = ClientClock.millis() + 400L;
        }
        this.interactiveNow = over;
        this.d.place(x, y, u, u);
        this.update(0.0f, 0.0f);
        float fit = Math.min(1.0f, (w - 28.0f) / Math.max(1.0f, this.pillW * u));
        float uu = u * fit;
        float boxW = w / uu;
        float boxH = h / uu;
        WaterMarkModule.Anchor a = this.wm.anchor.get();
        float px0 = a.isLeft() ? 14.0f / uu : (a.isRight() ? boxW - 14.0f / uu - this.pillW : (boxW - this.pillW) / 2.0f);
        float py0 = (boxH - this.pillH) / 2.0f;
        this.previewX = x;
        this.previewY = y;
        this.previewU = uu;
        this.d.place(x, y, uu, u);
        this.d.setOuterAlpha(Ui.alpha());
        this.align = a;
        this.place(px0, py0);
        this.probeHover(over ? (mx - x) / uu : Float.NaN, over ? (my - y) / uu : Float.NaN, this.mix >= 1.0f);
        this.paint(1.0f, 0.0f);
    }

    boolean previewClick(float mx, float my) {
        if (!this.laidOut || this.previewU <= 0.0f) {
            return false;
        }
        float ix = (mx - this.previewX) / this.previewU;
        float iy = (my - this.previewY) / this.previewU;
        if (!this.onIsland(ix, iy)) {
            return false;
        }
        IslandItem.Hit h = new IslandItem.Hit();
        if (this.hitTest(ix, iy, h) && h.clickable) {
            this.click(h, ix, iy);
            this.lastProbeMs = 0L;
        }
        return true;
    }

    String previewTooltip() {
        return this.tooltip;
    }

    private static boolean minimized(Minecraft mc) {
        return mc.field_71443_c < 160 || mc.field_71440_d < 120;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void render(boolean hud, boolean chat, boolean want) {
        long start = System.nanoTime();
        long now = ClientClock.nanos();
        Minecraft mc = Minecraft.func_71410_x();
        if (IslandRenderer.minimized(mc)) {
            this.idle(now);
            return;
        }
        this.tick(now);
        this.p = (float)mc.field_71440_d / 1080.0f * this.wm.scale.getFloat();
        if (this.p <= 0.0f) {
            return;
        }
        if (chat) {
            this.interactiveUntilMs = ClientClock.millis() + 400L;
        }
        this.interactiveNow = chat;
        this.vis = Easing.approach(this.vis, want ? 1.0f : 0.0f, 16.666666f, this.dt);
        if (!want && this.vis < 0.002f) {
            this.vis = 0.0f;
            return;
        }
        float sf = this.scaleFactor(mc);
        float savedPx = Ui.px;
        float savedOffset = Ui.offsetY;
        Ui.ensureFonts();
        GlStateManager.func_179094_E();
        GlStateManager.func_179152_a((float)(this.p / sf), (float)(this.p / sf), (float)1.0f);
        this.saveGl();
        IslandRenderer.setupGl();
        Ui.px = this.p;
        Ui.offsetY = 0.0f;
        Ui.beginFrame();
        try {
            boolean probe;
            float slide;
            float moveA;
            boolean ready;
            float sw = (float)mc.field_71443_c / this.p;
            float sh = (float)mc.field_71440_d / this.p;
            this.d.place(0.0f, 0.0f, 1.0f);
            this.update(sw, sh);
            this.positionOnScreen(mc, sw, sh, hud && mc.field_71441_e != null, chat, sf);
            boolean bl = ready = this.vis >= 0.5f && this.moveT >= 1.0f && this.mix >= 1.0f;
            if (chat) {
                this.probeHover((float)Mouse.getX() / this.p, (float)(mc.field_71440_d - Mouse.getY() - 1) / this.p, ready);
            } else {
                this.probeHover(Float.NaN, Float.NaN, false);
            }
            if (this.moveT < 0.5f) {
                moveA = 1.0f - Easing.outCubic(this.moveT * 2.0f);
                slide = -10.0f * Easing.inCubic(this.moveT * 2.0f);
            } else {
                moveA = Easing.outCubic((this.moveT - 0.5f) * 2.0f);
                slide = -10.0f * (1.0f - moveA);
            }
            if (this.align.isBottom()) {
                slide = -slide;
            }
            boolean bl2 = probe = chat && IslandCheck.measuring() && ready;
            if (probe) {
                UiProbe.begin();
            }
            this.paint(this.vis * moveA, slide);
            if (probe) {
                UiProbe.end();
                IslandCheck.measured(UiProbe.items());
            }
        }
        finally {
            Ui.endFrame();
            this.restoreGl();
            GlStateManager.func_179121_F();
            Ui.px = savedPx;
            Ui.offsetY = savedOffset;
        }
        float ms = (float)(System.nanoTime() - start) / 1000000.0f;
        this.costMs = this.costMs < 0.0f ? ms : this.costMs + (ms - this.costMs) * 0.05f;
    }

    private void tick(long now) {
        if (this.idleFrame >= 0L && this.idleFrame != GameClock.frame() && this.idleNanos > this.lastNanos) {
            this.lastNanos = this.idleNanos;
        }
        this.dt = this.lastNanos == 0L ? 0.0f : Math.min(0.1f, Math.max(0.0f, (float)(now - this.lastNanos) / 1.0E9f));
        this.lastNanos = now;
    }

    private void idle(long now) {
        this.idleFrame = GameClock.frame();
        this.idleNanos = now;
    }

    private float scaleFactor(Minecraft mc) {
        boolean unicode = mc.func_152349_b();
        if (mc.field_71443_c != this.sfWidth || mc.field_71440_d != this.sfHeight || mc.field_71474_y.field_74335_Z != this.sfScale || unicode != this.sfUnicode || this.cachedSf == 0) {
            int f;
            this.sfWidth = mc.field_71443_c;
            this.sfHeight = mc.field_71440_d;
            this.sfScale = mc.field_71474_y.field_74335_Z;
            this.sfUnicode = unicode;
            int limit = this.sfScale == 0 ? 1000 : this.sfScale;
            for (f = 1; f < limit && this.sfWidth / (f + 1) >= 320 && this.sfHeight / (f + 1) >= 240; ++f) {
            }
            if (unicode && f % 2 != 0 && f != 1) {
                --f;
            }
            this.cachedSf = f;
        }
        return this.cachedSf;
    }

    private static boolean tabListShown(Minecraft mc) {
        if (!mc.field_71474_y.field_74321_H.func_151470_d() || mc.field_71439_g == null || mc.field_71441_e == null) {
            return false;
        }
        return !mc.func_71387_A() || mc.field_71439_g.field_71174_a.func_175106_d().size() > 1 || mc.field_71441_e.func_96441_U().func_96539_a(0) != null;
    }

    private void saveGl() {
        this.glDepth = GL11.glIsEnabled((int)2929);
        this.glCull = GL11.glIsEnabled((int)2884);
        this.glBlend = GL11.glIsEnabled((int)3042);
        this.glAlpha = GL11.glIsEnabled((int)3008);
        this.glLighting = GL11.glIsEnabled((int)2896);
        this.glShade = GL11.glGetInteger((int)2900);
        this.glSrcRgb = GL11.glGetInteger((int)32969);
        this.glDstRgb = GL11.glGetInteger((int)32968);
        this.glSrcA = GL11.glGetInteger((int)32971);
        this.glDstA = GL11.glGetInteger((int)32970);
    }

    private static void setupGl() {
        GlStateManager.func_179140_f();
        GlStateManager.func_179097_i();
        GlStateManager.func_179129_p();
        GlStateManager.func_179118_c();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
        GlStateManager.func_179098_w();
        GlStateManager.func_179103_j((int)7425);
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    private void restoreGl() {
        GlStateManager.func_179103_j((int)this.glShade);
        GlStateManager.func_179120_a((int)this.glSrcRgb, (int)this.glDstRgb, (int)this.glSrcA, (int)this.glDstA);
        if (this.glBlend) {
            GlStateManager.func_179147_l();
        } else {
            GlStateManager.func_179084_k();
        }
        if (this.glAlpha) {
            GlStateManager.func_179141_d();
        } else {
            GlStateManager.func_179118_c();
        }
        if (this.glDepth) {
            GlStateManager.func_179126_j();
        } else {
            GlStateManager.func_179097_i();
        }
        if (this.glCull) {
            GlStateManager.func_179089_o();
        } else {
            GlStateManager.func_179129_p();
        }
        if (this.glLighting) {
            GlStateManager.func_179145_e();
        }
        GlStateManager.func_179098_w();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    private void update(float sw, float sh) {
        float room;
        Object want;
        boolean viewOpen;
        long nowMs = ClientClock.millis();
        float speed = this.wm.speed.getFloat();
        float omega = 17.0f * speed;
        this.s.size(this.wm.fontSize.getFloat());
        double time = ColorSetting.clock();
        this.s.colors(FuriahsVisuals.instance.getTheme().get(), this.wm.accentNow(time), this.wm.opacity.getFloat(), this.dt);
        this.s.palette(this.wm.accent, this.wm.gradientsAcross(), time);
        float presenceRate = 3.0f / (0.22f / speed);
        FvItem fv = this.wm.fv;
        fv.frame(this.dt, this.d, this.s);
        this.fvBlock = this.s.pad + fv.measure(this.d, this.s) + this.s.pad;
        SettingsItem gear = this.wm.gear;
        boolean gearWanted = this.wm.isShown(gear);
        gear.frame(this.dt, this.d, this.s);
        gear.width.update(gearWanted ? this.s.pad + gear.measure(this.d, this.s) + this.s.pad : 0.0f, omega, this.dt);
        gear.presence = Easing.approach(gear.presence, gearWanted ? 1.0f : 0.0f, presenceRate, this.dt);
        if (!gearWanted && this.wm.isSettingsViewOpen()) {
            this.wm.closeSettingsView();
        }
        List<IslandItem> items = this.wm.middleItems();
        boolean quick = this.wm.isSettingsViewOpen();
        float sum = 0.0f;
        for (int i = 0; i < items.size(); ++i) {
            float target;
            float full;
            boolean want2;
            IslandItem item = items.get(i);
            if (!quick || !item.inBarKnown) {
                item.inBar = this.wm.isShown(item);
                item.inBarKnown = true;
            }
            boolean bl = want2 = item.inBar && item.available();
            if (!want2 && item.presence <= 0.001f && item.width.value <= 0.01f) {
                item.presence = 0.0f;
                item.width.snap(0.0f);
                item.resetHeld();
                continue;
            }
            item.frame(this.dt, this.d, this.s);
            item.full = full = this.s.pad + item.measure(this.d, this.s) + this.s.pad;
            float f = target = want2 ? item.settle(full, nowMs) : 0.0f;
            if (!item.width.isStarted()) {
                item.width.snap(0.0f);
            }
            item.width.update(target, omega, this.dt);
            if (item.width.value < 0.0f) {
                item.width.value = 0.0f;
            }
            item.presence = Easing.approach(item.presence, want2 ? 1.0f : 0.0f, presenceRate, this.dt);
            sum += item.width.value;
        }
        this.normalW = sum;
        WaterMarkModule.Notice notice = this.wm.notice(nowMs);
        boolean settingsOpen = this.wm.isSettingsViewOpen();
        boolean discordOpen = !settingsOpen && this.wm.isDiscordViewOpen();
        boolean bl = viewOpen = settingsOpen || discordOpen;
        Object object = settingsOpen ? SETTINGS : (discordOpen ? DISCORD : (want = notice != null ? notice : NORMAL));
        if (viewOpen && notice != null) {
            this.capsule = notice;
        }
        this.capsuleA = Easing.approach(this.capsuleA, viewOpen && notice != null ? 1.0f : 0.0f, 14.0f, this.dt);
        if (this.capsuleA < 0.01f && (!viewOpen || notice == null)) {
            this.capsule = null;
        }
        if (want != this.layer) {
            this.oldLayer = this.layer;
            this.layer = want;
            this.mix = 0.0f;
            this.locked = false;
        }
        this.mix = Math.min(1.0f, this.mix + this.dt / (0.3f / speed));
        if (this.mix >= 1.0f) {
            this.oldLayer = null;
        }
        float f = room = sw > 0.0f ? sw - 20.0f - 2.0f * this.s.endPad - this.fvBlock - gear.width.value : Float.MAX_VALUE;
        if (!Float.isNaN(this.roomForTest)) {
            room = Math.min(room, this.roomForTest);
        }
        if (this.layer == SETTINGS || this.oldLayer == SETTINGS) {
            float full = this.settings.measure(this.d, this.s, false);
            this.narrow = full > room;
            this.settings.setNarrow(this.narrow);
            float f2 = this.settingsW = this.narrow ? this.settings.measure(this.d, this.s, true) : full;
        }
        if (this.layer == DISCORD || this.oldLayer == DISCORD) {
            this.discordW = this.discord.measure(this.d, this.s);
        }
        float target = this.layerWidth(this.layer);
        if (this.layer == NORMAL && this.oldLayer == null && !this.locked && Math.abs(this.middle.value - this.normalW) < 0.5f) {
            this.locked = true;
        }
        if (this.locked) {
            this.middle.snap(this.normalW);
        } else {
            this.middle.update(target, omega, this.dt);
        }
        this.middleW = Math.max(0.0f, this.middle.value);
        this.pillW = this.s.endPad + this.fvBlock + this.middleW + gear.width.value + this.s.endPad;
        this.pillH = this.s.height;
        this.barPillW = this.pillW;
        this.updatePanel(settingsOpen, sw, sh, omega, speed);
        WaterMarkModule.Anchor a = this.wm.anchor.get();
        if (this.shownAnchor == null) {
            this.shownAnchor = a;
        } else if (a != this.shownAnchor && this.moveT >= 1.0f) {
            this.fromAnchor = this.shownAnchor;
            this.moveT = 0.0f;
        }
        if (this.moveT < 1.0f) {
            this.moveT = Math.min(1.0f, this.moveT + this.dt / (0.3f / speed));
            if (this.moveT >= 0.5f) {
                this.shownAnchor = a;
            }
        }
    }

    private void updatePanel(boolean settingsOpen, float sw, float sh, float omega, float speed) {
        float g;
        boolean open;
        boolean bl = open = settingsOpen && this.wm.isModulesRowOpen();
        if (open && !this.panelWanted) {
            this.panelWanted = true;
            this.rowsStarted = false;
            this.grownFrom = this.barPillW;
        } else if (!open && this.panelWanted) {
            this.panelWanted = false;
            this.rowsStarted = false;
            this.panelRowsT = -1.0f;
        }
        if (this.panelWanted) {
            this.barFade = Math.max(0.0f, this.barFade - this.dt / (0.1f / speed));
            if (this.barFade <= 0.0f) {
                this.grow.update(1.0f, omega, this.dt);
            }
            g = Easing.clamp01(this.grow.value);
            this.panelHeaderA = Easing.clamp01((g - 0.6f) / 0.3f);
            if (g >= 0.6f) {
                this.panelRowsT = this.rowsStarted ? this.panelRowsT + this.dt * speed : 0.0f;
                this.rowsStarted = true;
                this.panelRowsA = 1.0f;
            } else {
                this.panelRowsA = 0.0f;
            }
        } else {
            float rate = settingsOpen ? 0.08f : 0.04f;
            this.panelHeaderA = Math.max(0.0f, this.panelHeaderA - this.dt / (rate / speed));
            this.panelRowsA = Math.min(this.panelRowsA, this.panelHeaderA);
            if (this.panelHeaderA <= 0.0f || !settingsOpen) {
                this.grow.update(0.0f, omega, this.dt);
            }
            if (this.grow.value <= 0.02f) {
                this.grow.snap(0.0f);
                this.barFade = Math.min(1.0f, this.barFade + this.dt / (0.1f / speed));
            }
        }
        g = Easing.clamp01(this.grow.value);
        if (g <= 5.0E-4f && !this.panelWanted) {
            return;
        }
        float screenW = sw > 0.0f ? sw : 1920.0f / this.wm.scale.getFloat();
        float screenH = sh > 0.0f ? sh : 1080.0f / this.wm.scale.getFloat();
        float maxH = Math.min(screenH * 0.6f, screenH - 20.0f - 8.0f);
        float[] size = this.panel.measure(this.d, this.s, screenW, screenH, this.grownFrom, maxH);
        this.pillW = this.barPillW + (size[0] - this.barPillW) * g;
        this.pillH = this.s.height + (size[1] - this.s.height) * g;
    }

    private float layerWidth(Object l) {
        if (l == NORMAL) {
            return this.normalW;
        }
        if (l == SETTINGS) {
            return this.settingsW;
        }
        if (l == DISCORD) {
            return this.discordW;
        }
        return this.noticeWidth((WaterMarkModule.Notice)l);
    }

    private float noticeWidth(WaterMarkModule.Notice n) {
        int px = this.d.pixels(this.s.font);
        if (n.textW < 0.0f || n.measuredPx != px) {
            n.measuredPx = px;
            n.shown = n.text;
            n.textW = this.d.width(false, this.s.font, n.text);
            if (n.textW > 420.0f) {
                for (int end = n.text.length() - 1; end > 1; --end) {
                    String t = n.text.substring(0, end).trim() + "\u2026";
                    float w = this.d.width(false, this.s.font, t);
                    if (!(w <= 420.0f)) continue;
                    n.shown = t;
                    n.textW = w;
                    break;
                }
            }
        }
        float lead = n.dot != 0 ? 6.0f * this.s.font / 13.0f + this.s.gap : (n.icon != null ? this.s.icon + this.s.gap : 0.0f);
        return this.s.pad + lead + n.textW + this.s.pad;
    }

    private void positionOnScreen(Minecraft mc, float sw, float sh, boolean inWorld, boolean chat, float sf) {
        float y;
        float edge;
        float x;
        WaterMarkModule.Anchor a;
        this.align = a = this.moveT < 0.5f && this.fromAnchor != null ? this.fromAnchor : this.shownAnchor;
        float scale = this.wm.scale.getFloat();
        float offX = this.wm.offsetX.getFloat() / scale;
        float offY = this.wm.offsetY.getFloat() / scale;
        float omega = 17.0f * this.wm.speed.getFloat();
        switch (a) {
            case TOP_LEFT: 
            case BOTTOM_LEFT: {
                x = 10.0f + offX;
                break;
            }
            case TOP_RIGHT: 
            case BOTTOM_RIGHT: {
                x = sw - 10.0f - offX - this.pillW;
                break;
            }
            default: {
                x = (sw - this.pillW) / 2.0f + offX;
            }
        }
        boolean grown = this.grow.value > 0.001f;
        float f = edge = grown ? 4.0f : 2.0f;
        if (this.pillW < sw - 2.0f * edge) {
            x = Math.max(edge, Math.min(sw - this.pillW - edge, x));
        }
        if (!a.isBottom()) {
            float top = 10.0f + offY;
            float need = 0.0f;
            if (inWorld && a == WaterMarkModule.Anchor.TOP_CENTER && BossStatus.field_82827_c != null && BossStatus.field_82826_b > 0) {
                float bossBottom = 20.0f * sf / this.p;
                need = Math.max(0.0f, bossBottom + 2.0f - top);
            }
            this.avoidTop.update(need, omega, this.dt);
            this.avoidBottom.snap(0.0f);
            y = top + this.avoidTop.value;
        } else {
            float bottom = sh - 10.0f - offY;
            float need = 0.0f;
            if (inWorld) {
                float half;
                boolean overHotbar;
                if (chat) {
                    float[] row = UiHooks.chatTypingRow();
                    if (row == null) {
                        need = Math.max(need, bottom - (sh - UiHooks.chatInputClearance() * sf / this.p));
                    } else {
                        float g = sf / this.p;
                        float top = (row[1] - 3.0f) * g;
                        if (x < row[2] * g && x + this.pillW > row[0] * g && bottom > top && bottom - this.pillH < row[3] * g) {
                            need = Math.max(need, bottom - top);
                        }
                    }
                }
                boolean bl = overHotbar = x < sw / 2.0f + (half = 91.0f * sf / this.p + 4.0f) && x + this.pillW > sw / 2.0f - half;
                if (overHotbar) {
                    float rows = mc.field_71442_b != null && mc.field_71442_b.func_78755_b() ? 52.0f : 25.0f;
                    need = Math.max(need, bottom - (sh - (rows += UiHooks.itemHudLift()) * sf / this.p));
                }
            }
            this.avoidBottom.update(Math.max(0.0f, need), omega, this.dt);
            this.avoidTop.snap(0.0f);
            y = bottom - this.avoidBottom.value - this.pillH;
        }
        if (grown) {
            y = Math.max(4.0f, Math.min(sh - this.pillH - 4.0f, y));
        }
        this.place(x, y);
        float g = this.p / sf;
        this.screenX = this.pillX * g;
        this.screenY = this.pillY * g;
        this.screenW = this.pillW * g;
        this.screenH = this.pillH * g;
        this.screenPillW = this.pillW;
        this.screenPillH = this.pillH;
        this.screenAtMs = ClientClock.millis();
    }

    float[] boundsGui() {
        if (ClientClock.millis() - this.screenAtMs > 500L || this.vis < 0.05f || this.screenW <= 0.0f) {
            return null;
        }
        return new float[]{this.screenX, this.screenY, this.screenW, this.screenH};
    }

    float[] boundsAtGui(WaterMarkModule.Anchor a) {
        float x;
        if (this.screenPillW <= 0.0f) {
            return null;
        }
        Minecraft mc = Minecraft.func_71410_x();
        float sf = this.scaleFactor(mc);
        float scale = this.wm.scale.getFloat();
        float pp = (float)mc.field_71440_d / 1080.0f * scale;
        float sw = (float)mc.field_71443_c / pp;
        float sh = (float)mc.field_71440_d / pp;
        float offX = this.wm.offsetX.getFloat() / scale;
        float offY = this.wm.offsetY.getFloat() / scale;
        float w = this.screenPillW;
        float h = this.screenPillH;
        float f = a.isLeft() ? 10.0f + offX : (x = a.isRight() ? sw - 10.0f - offX - w : (sw - w) / 2.0f + offX);
        if (w < sw - 4.0f) {
            x = Math.max(2.0f, Math.min(sw - w - 2.0f, x));
        }
        float y = a.isBottom() ? sh - 10.0f - offY - h : 10.0f + offY;
        float g = pp / sf;
        return new float[]{x * g, y * g, w * g, h * g};
    }

    private void place(float x, float y) {
        float pu = this.d.u * Ui.px;
        float left = Math.round((this.d.ox + x * this.d.u) * Ui.px);
        float top = Math.round((this.d.oy + y * this.d.u) * Ui.px);
        this.pillX = (left / Ui.px - this.d.ox) / this.d.u;
        this.pillY = (top / Ui.px - this.d.oy) / this.d.u;
        this.pillW = (float)Math.round(this.pillW * pu) / pu;
        this.pillH = (float)Math.round(this.pillH * pu) / pu;
        this.cy = this.align.isBottom() ? this.pillY + this.pillH - this.s.height / 2.0f : this.pillY + this.s.height / 2.0f;
        this.middleX = this.pillX + this.s.endPad + this.fvBlock;
        this.gearX = this.middleX + this.middleW;
        this.s.span(this.pillX, this.pillW);
        this.laidOut = true;
    }

    private boolean glassOn() {
        WaterMarkModule.GlassMode mode = this.wm.glassMode.get();
        return mode == WaterMarkModule.GlassMode.ON || mode == WaterMarkModule.GlassMode.AUTO && this.s.glass;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void paint(float alpha, float slide) {
        boolean rowHover;
        boolean glass;
        float c;
        if (alpha <= 0.002f) {
            return;
        }
        float x = this.pillX;
        float y = this.pillY + slide;
        float w = this.pillW;
        float h = this.pillH;
        float r = this.s.height / 2.0f;
        float barY = this.align.isBottom() ? y + h - this.s.height : y;
        this.cy = c = barY + this.s.height / 2.0f;
        float onePx = 1.0f / this.p;
        this.d.setAlpha(alpha);
        boolean bl = glass = this.glassOn() && IslandGlass.capture(this.d.X(x), this.d.Y(y), this.d.L(w), this.d.L(h));
        if (this.wm.shadow.get()) {
            this.d.shadow(x, y + 2.5f, w, h, r, 9.0f, ColorUtil.mulAlpha(this.s.shadow, this.s.light ? 0.35f : 0.6f));
        }
        if (!glass || !IslandGlass.draw(this.d.X(x), this.d.Y(y), this.d.L(w), this.d.L(h), this.d.L(r), this.s.glassTint, this.s.glassRim, alpha)) {
            this.d.roundRectUnclipped(x, y, w, h, r, this.s.bg);
        }
        this.hoverA = Easing.approach(this.hoverA, this.hover.tooltip != null || this.hover.clickable ? 1.0f : 0.0f, 18.0f, this.dt);
        if (this.hover.tooltip != null || this.hover.clickable) {
            this.hx = this.hover.x;
            this.hy = this.hover.y;
            this.hw = this.hover.w;
            this.hh = this.hover.h;
        }
        boolean bl2 = rowHover = this.hover.action >= 610 && this.hover.action < 700;
        if (this.hoverA > 0.01f && this.hw > 0.0f && !rowHover) {
            float hr = Math.min(this.hh / 2.0f, r - 2.0f);
            int col = ColorUtil.mulAlpha(this.s.hover, this.hoverA * (this.hover.clickable ? 1.0f : 0.45f));
            this.d.roundRect(this.hx, this.hy + slide, this.hw, this.hh, hr, col);
        }
        float bar = alpha * this.barFade;
        float bh = this.s.height;
        float mX = x + this.s.endPad + this.fvBlock;
        if (bar > 0.002f) {
            this.d.setAlpha(bar);
            this.wm.fv.draw(this.d, this.s, x + this.s.endPad + this.s.pad, c);
            this.d.pushWindow(mX, mX + this.middleW, 6.0f);
            float e = Easing.inOutSine(this.mix);
            if (this.oldLayer != null) {
                this.drawLayer(this.oldLayer, mX, c, bar * (1.0f - e), 1.0f - 0.08f * e, false);
            }
            float inA = Easing.clamp01((this.mix - 0.12f) / 0.88f);
            this.drawLayer(this.layer, mX, c, bar * Easing.outCubic(inA), 0.94f + 0.06f * Easing.outCubic(this.mix), true);
            this.d.popWindow();
            this.d.scaleAround(1.0f, 0.0f, 0.0f);
            this.d.setAlpha(bar);
            if (this.wm.separators.get() && this.middleW > 0.05f) {
                this.d.hairline(mX, c - bh * 0.25f, bh * 0.5f, ColorUtil.mulAlpha(this.s.separator, Math.min(1.0f, this.middleW / 8.0f)));
            }
        }
        SettingsItem gear = this.wm.gear;
        float gw = gear.width.value;
        if (gw > 0.05f) {
            float gX;
            gear.blockX = gX = mX + this.middleW;
            gear.blockW = gw;
            if (bar > 0.002f) {
                this.d.setAlpha(bar);
                if (this.wm.separators.get()) {
                    this.d.hairline(gX, c - bh * 0.25f, bh * 0.5f, ColorUtil.mulAlpha(this.s.separator, gear.presence));
                }
                float full = this.s.pad + gear.measure(this.d, this.s) + this.s.pad;
                this.d.setAlpha(bar * gear.presence);
                if (gw < full - 0.5f) {
                    this.d.pushWindow(gX, gX + gw, 3.0f);
                    gear.draw(this.d, this.s, gX + (gw - full) / 2.0f + this.s.pad, c);
                    this.d.popWindow();
                } else {
                    gear.draw(this.d, this.s, gX + this.s.pad, c);
                }
            }
        }
        this.d.setAlpha(alpha);
        if (this.grow.value > 0.001f && (this.panelHeaderA > 0.002f || this.panelRowsA > 0.002f)) {
            this.d.flush();
            Ui.pushScissor(this.d.X(x), this.d.Y(y), this.d.L(w), this.d.L(h));
            try {
                this.panel.draw(this.d, this.s, x, y, w, h, this.panelHeaderA, this.panelRowsT, this.panelRowsA, this.hover, this.dt);
                this.d.flush();
            }
            finally {
                Ui.popScissor();
            }
            this.d.setAlpha(alpha);
        }
        if (this.wm.outline.get()) {
            this.d.outlineUnclipped(x, y, w, h, r, onePx, this.s.outline);
        }
        this.d.flush();
        this.drawGlint(x, y, w, h, r, alpha);
        this.drawCapsule(alpha, slide);
    }

    void glintForTest(float progress) {
        HudGlint.progressOverride = progress;
    }

    private void drawGlint(float x, float y, float w, float h, float r, float alpha) {
        if (!this.wm.glint.get() || alpha <= 0.01f || FvItem.colorCheck) {
            return;
        }
        float mid = x + w / 2.0f;
        HudPanel.glint(this.d.X(x), this.d.Y(y), this.d.L(w), this.d.L(h), this.d.L(r), this.s.accentAt(mid), this.s.globalAt(mid), this.s.light, alpha, this.wm.scale.getFloat());
    }

    private void drawLayer(Object l, float mX, float c, float alpha, float scale, boolean current) {
        if (alpha <= 0.003f) {
            return;
        }
        float lw = this.layerWidth(l);
        float slack = this.middleW - lw;
        WaterMarkModule.Anchor a = this.align;
        float lx = mX + (a.isLeft() ? 0.0f : (a.isRight() ? slack : slack / 2.0f));
        if (current) {
            this.layerX = lx;
        }
        this.d.scaleAround(scale, lx + lw / 2.0f, c);
        this.d.setAlpha(alpha);
        if (l == NORMAL) {
            this.drawItems(lx, c, alpha);
        } else if (l == SETTINGS) {
            this.settings.draw(this.d, this.s, lx, c, this.dt);
        } else if (l == DISCORD) {
            this.discord.draw(this.d, this.s, lx, c, this.dt);
        } else {
            this.drawNotice((WaterMarkModule.Notice)l, lx, c);
        }
    }

    private void drawItems(float x, float c, float alpha) {
        List<IslandItem> items = this.wm.middleItems();
        boolean lines = this.wm.separators.get();
        boolean first = true;
        for (int i = 0; i < items.size(); ++i) {
            IslandItem item = items.get(i);
            float bw = item.width.value;
            if (bw <= 0.05f) {
                item.blockW = 0.0f;
                continue;
            }
            float a = alpha * item.presence;
            this.d.setAlpha(a);
            if (lines && !first) {
                this.d.hairline(x, c - this.s.height * 0.25f, this.s.height * 0.5f, this.s.separator);
            }
            first = false;
            item.blockX = x;
            item.blockW = bw;
            float full = item.full;
            if (bw < full - 0.5f) {
                this.d.pushWindow(x, x + bw, 3.0f);
                item.draw(this.d, this.s, x + (bw - full) / 2.0f + this.s.pad, c);
                this.d.popWindow();
            } else {
                item.draw(this.d, this.s, x + (bw - full) / 2.0f + this.s.pad, c);
            }
            x += bw;
        }
        this.d.setAlpha(alpha);
    }

    private void drawNotice(WaterMarkModule.Notice n, float x, float c) {
        this.noticeWidth(n);
        float tx = x + this.s.pad;
        if (n.dot != 0) {
            float r = 3.0f * this.s.font / 13.0f;
            this.d.glow(tx + r, c, r * 5.0f, ColorUtil.withAlpha(n.dot, 0.45f));
            this.d.circle(tx + r, c, r, n.dot);
            tx += r * 2.0f + this.s.gap;
        } else if (n.icon != null) {
            this.d.icon(n.icon, tx, c - this.s.icon / 2.0f, this.s.icon, this.s.accentAt(tx + this.s.icon / 2.0f));
            tx += this.s.icon + this.s.gap;
        }
        this.d.textMiddle(false, this.s.font, n.shown != null ? n.shown : n.text, tx, c, this.s.text);
    }

    private void drawCapsule(float alpha, float slide) {
        WaterMarkModule.Notice n = this.capsule;
        if (n == null || this.capsuleA <= 0.01f) {
            this.capW = 0.0f;
            return;
        }
        float a = alpha * this.capsuleA;
        float w = this.noticeWidth(n);
        float h = this.pillH * 0.84f;
        float x = this.pillX + (this.pillW - w) / 2.0f;
        boolean below = !this.align.isBottom();
        float y = below ? this.pillY + this.pillH + 6.0f + slide - 4.0f * (1.0f - this.capsuleA) : this.pillY - 6.0f - h + slide + 4.0f * (1.0f - this.capsuleA);
        this.capX = x;
        this.capY = y;
        this.capW = w;
        this.capH = h;
        this.d.setAlpha(a);
        if (this.wm.shadow.get()) {
            this.d.shadow(x, y + 2.0f, w, h, h / 2.0f, 7.0f, ColorUtil.mulAlpha(this.s.shadow, this.s.light ? 0.3f : 0.5f));
        }
        this.d.roundRectUnclipped(x, y, w, h, h / 2.0f, this.glassOn() ? ColorUtil.mulAlpha(this.s.glassTint, 1.6f) : this.s.bg);
        if (this.wm.outline.get()) {
            this.d.outlineUnclipped(x, y, w, h, h / 2.0f, 1.0f / this.p, this.s.outline);
        }
        this.drawNotice(n, x, y + h / 2.0f);
        this.d.flush();
        this.d.setAlpha(alpha);
    }

    private boolean onIsland(float mx, float my) {
        if (mx >= this.pillX - 2.0f && mx <= this.pillX + this.pillW + 2.0f && my >= this.pillY - 2.0f && my <= this.pillY + this.pillH + 2.0f) {
            return true;
        }
        return this.capW > 0.0f && mx >= this.capX && mx <= this.capX + this.capW && my >= this.capY && my <= this.capY + this.capH;
    }

    private void probeHover(float mx, float my, boolean ready) {
        if (Float.isNaN(mx) || !this.interactiveNow || !ready) {
            this.hover.clear();
            this.tooltip = null;
            this.tooltipTime = 0.0f;
            this.lastMx = Float.NaN;
            return;
        }
        long now = System.currentTimeMillis();
        if (mx != this.lastMx || my != this.lastMy || now - this.lastProbeMs > 250L) {
            this.lastMx = mx;
            this.lastMy = my;
            this.lastProbeMs = now;
            String before = this.tooltip;
            if (!this.onIsland(mx, my) || !this.hitTest(mx, my, this.hover)) {
                this.hover.clear();
            }
            this.tooltip = this.hover.tooltip;
            if (this.tooltip == null || !this.tooltip.equals(before)) {
                float f = this.tooltipTime = before != null && this.tooltip != null && this.tooltipTime >= 0.35f ? 0.35f : 0.0f;
            }
        }
        if (this.tooltip != null) {
            this.tooltipTime += this.dt;
        }
    }

    private boolean hitTest(float mx, float my, IslandItem.Hit h) {
        h.clear();
        if (this.capW > 0.0f && mx >= this.capX && mx <= this.capX + this.capW && my >= this.capY && my <= this.capY + this.capH && this.capsule != null) {
            if (this.capsule.action != null) {
                h.set(null, this.capX, this.capY, this.capW, this.capH, 900, this.capsule.actionTip, true);
            } else {
                h.set(null, this.capX, this.capY, this.capW, this.capH, 0, this.capsule.tooltip != null ? this.capsule.tooltip : this.capsule.text, false);
            }
            return true;
        }
        if (this.panelShowing()) {
            return this.panel.hit(mx, my, this.s, h);
        }
        if (this.grow.value > 0.02f || this.barFade < 0.98f) {
            return false;
        }
        if (mx < this.middleX) {
            return this.wm.fv.hit(mx, my, this.pillX + this.s.endPad + this.s.pad, this.cy, this.s, h);
        }
        if (mx >= this.gearX && this.wm.gear.blockW > 0.0f) {
            return this.wm.gear.hit(mx, my, this.gearX + this.s.pad, this.cy, this.s, h);
        }
        if (this.layer == SETTINGS) {
            return this.settings.hit(mx, my, this.layerX, this.cy, this.s, h);
        }
        if (this.layer == DISCORD) {
            return this.discord.hit(mx, my, this.layerX, this.cy, this.s, h);
        }
        if (this.layer instanceof WaterMarkModule.Notice) {
            WaterMarkModule.Notice n = (WaterMarkModule.Notice)this.layer;
            if (n.action != null) {
                h.set(null, this.layerX, this.pillY, this.noticeWidth(n), this.pillH, 900, n.actionTip, true);
                return true;
            }
            h.set(null, this.layerX, this.pillY, this.noticeWidth(n), this.pillH, 0, n.tooltip, false);
            return n.tooltip != null;
        }
        List<IslandItem> items = this.wm.middleItems();
        for (int i = 0; i < items.size(); ++i) {
            IslandItem item = items.get(i);
            if (!(item.blockW > 0.0f) || !(item.presence > 0.9f) || !(mx >= item.blockX) || !(mx < item.blockX + item.blockW)) continue;
            return item.hit(mx, my, item.blockX + (item.blockW - item.full) / 2.0f + this.s.pad, this.cy, this.s, h);
        }
        return false;
    }

    private void click(IslandItem.Hit h, float mx, float my) {
        int sounds = ModSounds.requestCount();
        this.clickInner(h, mx, my);
        if (ModSounds.requestCount() == sounds) {
            this.wm.islandClick();
        }
    }

    private void clickInner(IslandItem.Hit h, float mx, float my) {
        if (h.item != null) {
            h.item.click(h, mx, my);
        } else if (h.action == 900) {
            WaterMarkModule.Notice n;
            WaterMarkModule.Notice notice = this.capsule != null && this.capW > 0.0f && my >= this.capY && my <= this.capY + this.capH ? this.capsule : (n = this.layer instanceof WaterMarkModule.Notice ? (WaterMarkModule.Notice)this.layer : null);
            if (n != null && n.action != null) {
                n.action.run();
            }
        } else if (h.action >= 500 && h.action <= 504) {
            this.discord.click(h.action);
        } else if (h.action >= 600 && h.action < 700) {
            this.panel.click(h.action);
        } else if (h.action >= 100) {
            this.settings.click(h.action);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawTooltipPass() {
        Minecraft mc = Minecraft.func_71410_x();
        float sf = this.scaleFactor(mc);
        float savedPx = Ui.px;
        float savedOffset = Ui.offsetY;
        GlStateManager.func_179094_E();
        GlStateManager.func_179152_a((float)(this.p / sf), (float)(this.p / sf), (float)1.0f);
        this.saveGl();
        IslandRenderer.setupGl();
        Ui.px = this.p;
        Ui.offsetY = 0.0f;
        Ui.beginFrame();
        try {
            this.d.place(0.0f, 0.0f, 1.0f);
            float mx = (float)Mouse.getX() / this.p;
            float my = (float)(mc.field_71440_d - Mouse.getY() - 1) / this.p;
            this.drawTooltip(this.tooltip, mx, my, (float)mc.field_71443_c / this.p, (float)mc.field_71440_d / this.p);
        }
        finally {
            Ui.endFrame();
            this.restoreGl();
            GlStateManager.func_179121_F();
            Ui.px = savedPx;
            Ui.offsetY = savedOffset;
        }
    }

    private void drawTooltip(String text, float mx, float my, float sw, float sh) {
        float a = Easing.clamp01((this.tooltipTime - 0.35f) / 0.12f);
        if (a <= 0.0f || text == null) {
            return;
        }
        float size = this.s.small;
        float w = this.d.width(false, size, text) + 16.0f;
        float h = this.d.lineHeight(false, size) + 10.0f;
        boolean below = !this.align.isBottom();
        float x = Math.max(4.0f, Math.min(sw - w - 4.0f, mx + 10.0f));
        float y = below ? Math.max(my + 16.0f, this.pillY + this.pillH + 6.0f) : Math.min(my - h - 10.0f, this.pillY - h - 6.0f);
        y = Math.max(4.0f, Math.min(sh - h - 4.0f, y));
        this.d.setAlpha(a);
        this.d.shadow(x, y + 2.0f, w, h, 6.0f, 8.0f, this.s.light ? 0x40000000 : -2013265920);
        this.d.roundRectUnclipped(x, y, w, h, 6.0f, this.s.light ? -117440513 : -233301212);
        this.d.outlineUnclipped(x, y, w, h, 6.0f, 1.0f / this.p, this.s.outline);
        this.d.textMiddle(false, size, text, x + 8.0f, y + h / 2.0f, this.s.text);
        this.d.flush();
        this.d.setAlpha(1.0f);
    }

    String costInfo() {
        if (this.costMs < 0.0f) {
            return null;
        }
        long now = System.currentTimeMillis();
        if (this.costText == null || now - this.costShownMs > 500L) {
            this.costShownMs = now;
            this.costText = String.format(Locale.ROOT, "WaterMark: %.3f ms per frame", Float.valueOf(this.costMs));
        }
        return this.costText;
    }

    float costForTest() {
        return this.costMs;
    }

    float[] pillForTest() {
        return new float[]{this.pillX, this.pillY, this.pillW, this.pillH, this.p, this.middleW, this.normalW};
    }

    IslandItem.Hit hitForTest(float x, float y) {
        IslandItem.Hit h = new IslandItem.Hit();
        return this.onIsland(x, y) && this.hitTest(x, y, h) ? h : null;
    }

    boolean clickForTest(float x, float y) {
        IslandItem.Hit h = new IslandItem.Hit();
        if (this.onIsland(x, y) && this.hitTest(x, y, h) && h.clickable) {
            this.click(h, x, y);
            return true;
        }
        return false;
    }

    float visibilityForTest() {
        return this.vis;
    }

    IslandStyle styleForTest() {
        return this.s;
    }

    float[] fvOffsetForTest() {
        return this.d.capsOffsetForTest(this.s.font, this.cy);
    }

    int layerForTest() {
        return this.layer == NORMAL ? 0 : (this.layer == SETTINGS ? (this.wm.isModulesRowOpen() ? 4 : 1) : (this.layer == DISCORD ? 3 : 2));
    }

    float[] panelForTest() {
        float[] l = this.panel.layoutForTest();
        return new float[]{l[0], l[1], l[2], l[3], l[4], l[5], this.grow.value, this.panelHeaderA, this.panelRowsA, this.pillX, this.pillY, this.pillW, this.pillH};
    }

    float[] panelRowForTest(String id) {
        return this.panel.rowForTest(id, this.s);
    }

    float[] panelButtonsForTest() {
        return this.panel.buttonsForTest(this.s);
    }

    float[] discordButtonForTest(int n) {
        float[] fArray;
        float x = this.discord.buttonCenterForTest(n, this.s);
        if (Float.isNaN(x)) {
            fArray = null;
        } else {
            float[] fArray2 = new float[2];
            fArray2[0] = this.layerX + x;
            fArray = fArray2;
            fArray2[1] = this.cy;
        }
        return fArray;
    }

    float[] blockForTest(IslandItem item) {
        return new float[]{item.blockX, item.blockW, item.presence};
    }

    float[] fvBoxForCheck() {
        float fx = this.pillX + this.s.endPad + this.s.pad;
        float fw = this.wm.fv.measure(this.d, this.s);
        float half = this.s.font * 0.42f;
        return new float[]{this.d.X(fx), this.d.Y(this.cy - half), this.d.L(fw), this.d.L(half * 2.0f)};
    }

    float[] panelSwitchForCheck(float x, float y, float w, float h) {
        this.d.place(x, y, 1.0f);
        this.d.setOuterAlpha(Ui.alpha());
        float sw = this.s.icon * 3.0f;
        float sh = this.s.icon * 1.65f;
        float sx = (w - sw) / 2.0f;
        float sy = (h - sh) / 2.0f;
        this.panelSwitchColor = this.s.accentAt(sx + sw / 2.0f);
        ModulesPanel.drawSwitch(this.d, this.s, sx, sy, sw, sh, 1.0f, this.panelSwitchColor);
        this.d.flush();
        return new float[]{this.d.X(sx + sh * 0.55f), this.d.Y(sy + sh / 2.0f - 1.0f), 2.0f, 2.0f};
    }

    float[] chipForTest(int n) {
        float[] fArray;
        float[] c = this.settings.chipCenterForTest(n);
        if (c == null) {
            fArray = null;
        } else {
            float[] fArray2 = new float[2];
            fArray2[0] = this.layerX + c[0];
            fArray = fArray2;
            fArray2[1] = this.cy;
        }
        return fArray;
    }
}

