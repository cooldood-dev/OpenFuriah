/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.entity.player.EntityPlayer$EnumChatVisibility
 *  org.lwjgl.input.Mouse
 */
package com.furiah.visuals.module.ui;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.hud.HudEditor;
import com.furiah.visuals.module.ui.LabyCompat;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.module.ui.chat.ChatElement;
import com.furiah.visuals.module.ui.itemhud.ItemHudElement;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardElement;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.input.Mouse;

public final class MoveHudScreen
extends GuiScreen
implements HudEditor {
    private static final float SNAP_PIXELS = 8.0f;
    private static final float LABEL_SIZE = 7.5f;
    private static final float LABEL_H = 13.0f;
    private static final float PANEL_W = 300.0f;
    private static final float DONE_W = 74.0f;
    private static final float DONE_H = 20.0f;
    private final UiModule ui;
    private final boolean fromMenu;
    private final GuiScreen menuParent;
    private final List<Target> targets = new ArrayList<Target>();
    private Target hover;
    private Target drag;
    private float grabX;
    private float grabY;
    private float ghostX;
    private float ghostY;
    private float ghostW;
    private float ghostH;
    private WaterMarkModule.Anchor nearest;
    private float guideX = Float.NaN;
    private float guideY = Float.NaN;
    private static final float EDGE_PIXELS = 6.0f;
    private Target resizing;
    private boolean resizeTop;
    private boolean resizeRight;
    private float fixLeft;
    private float fixBottom;
    private int hoverEdge;
    private float sf = 2.0f;
    private float sw = 1.0f;
    private float sh = 1.0f;
    private float mp = 1.0f;
    private long lastNanos;
    private float appear;
    private float panelA = 1.0f;
    private float doneHover;
    private float doneX;
    private float doneY;
    private boolean opened;
    private float[] testMouse;
    private float bestD;
    private float bestLine;
    private boolean testFree;

    public MoveHudScreen(UiModule ui, boolean fromMenu, GuiScreen menuParent) {
        this.ui = ui;
        this.fromMenu = fromMenu;
        this.menuParent = menuParent;
        this.targets.add(new ScoreboardTarget(ui.scoreboard()));
        this.targets.add(new ChatTarget(ui.chat()));
        this.targets.add(new ItemHudTarget(ui.itemHud()));
        this.targets.add(new BarsTarget(ui.itemHud()));
        this.targets.add(new IslandTarget(FuriahsVisuals.instance.getWaterMark()));
    }

    @Override
    public boolean isDragging(Object element) {
        return this.drag != null && this.drag.element() == element;
    }

    public void func_73866_w_() {
        if (!this.opened) {
            this.opened = true;
            ModSounds.gui(Sfx.GUI_OPEN);
        }
    }

    public boolean func_73868_f() {
        return false;
    }

    public void func_146281_b() {
        this.drag = null;
        FuriahsVisuals.instance.getConfig().saveIfDirty();
    }

    private void done() {
        if (this.fromMenu) {
            this.field_146297_k.func_147108_a((GuiScreen)new FuriahScreen(this.menuParent));
        } else {
            ModSounds.gui(Sfx.GUI_CLOSE);
            this.field_146297_k.func_147108_a(null);
        }
    }

    protected void func_73869_a(char typedChar, int keyCode) {
        if (keyCode == 1) {
            this.done();
        }
    }

    public void func_146274_d() {
        this.readScreen();
        int button = Mouse.getEventButton();
        boolean down = Mouse.getEventButtonState();
        int wheel = Mouse.getEventDWheel();
        float gx = (float)Mouse.getEventX() / this.sf;
        float gy = (float)(this.field_146297_k.field_71440_d - Mouse.getEventY() - 1) / this.sf;
        if (wheel != 0) {
            this.scroll(gx, gy, wheel > 0 ? 1 : -1);
        }
        if (button == 0) {
            if (down) {
                this.press(gx, gy);
            } else {
                this.release();
            }
        } else if (button == 1 && down) {
            this.rightPress(gx, gy);
        }
    }

    private void readScreen() {
        ScaledResolution res = new ScaledResolution(this.field_146297_k);
        this.sf = res.func_78325_e();
        this.sw = (float)res.func_78327_c();
        this.sh = (float)res.func_78324_d();
        this.mp = Math.max(0.75f, Math.min((float)this.field_146297_k.field_71440_d / 580.0f, (float)this.field_146297_k.field_71443_c / 900.0f));
    }

    private Target targetAt(float gx, float gy) {
        Target best = null;
        float bestArea = Float.MAX_VALUE;
        for (Target t : this.targets) {
            float area;
            float pad;
            float[] b = t.live();
            if (b == null || !(gx >= b[0] - (pad = 2.0f)) || !(gx <= b[0] + b[2] + pad) || !(gy >= b[1] - pad) || !(gy <= b[1] + b[3] + pad) || !((area = b[2] * b[3]) < bestArea)) continue;
            bestArea = area;
            best = t;
        }
        return best;
    }

    private boolean overDone(float gx, float gy) {
        float x = gx * this.sf / this.mp;
        float y = gy * this.sf / this.mp;
        return this.panelA > 0.5f && x >= this.doneX && x <= this.doneX + 74.0f && y >= this.doneY && y <= this.doneY + 20.0f;
    }

    private int edgeAt(Target t, float gx, float gy) {
        float[] b;
        float[] fArray = b = t == null || !t.resizable() ? null : t.live();
        if (b == null) {
            return 0;
        }
        float reach = 6.0f / this.sf;
        boolean inX = gx >= b[0] - reach && gx <= b[0] + b[2] + reach;
        boolean inY = gy >= b[1] - reach && gy <= b[1] + b[3] + reach;
        boolean top = inX && Math.abs(gy - b[1]) <= reach;
        boolean right = inY && Math.abs(gx - (b[0] + b[2])) <= reach;
        return (top ? 1 : 0) | (right ? 2 : 0);
    }

    private Target edgeTarget(float gx, float gy) {
        for (Target t : this.targets) {
            if (this.edgeAt(t, gx, gy) == 0) continue;
            return t;
        }
        return null;
    }

    private void press(float gx, float gy) {
        float[] b;
        if (this.overDone(gx, gy)) {
            this.done();
            return;
        }
        Target edged = this.edgeTarget(gx, gy);
        if (edged != null) {
            float[] b2 = edged.bounds();
            int edge = this.edgeAt(edged, gx, gy);
            this.resizing = edged;
            this.resizeTop = (edge & 1) != 0;
            this.resizeRight = (edge & 2) != 0;
            this.fixLeft = b2[0];
            this.fixBottom = b2[1] + b2[3];
            return;
        }
        Target t = this.targetAt(gx, gy);
        float[] fArray = b = t == null ? null : t.bounds();
        if (b == null) {
            return;
        }
        this.drag = t;
        this.grabX = gx - b[0];
        this.grabY = gy - b[1];
        this.ghostX = b[0];
        this.ghostY = b[1];
        this.ghostW = b[2];
        this.ghostH = b[3];
        this.nearest = t.island() ? FuriahsVisuals.instance.getWaterMark().islandAnchor() : null;
    }

    private void release() {
        WaterMarkModule wm;
        if (this.resizing != null) {
            this.resizing = null;
            ModSounds.gui(Sfx.SLIDER_RELEASE);
            return;
        }
        if (this.drag == null) {
            return;
        }
        if (this.drag.island() && this.nearest != null && (wm = FuriahsVisuals.instance.getWaterMark()).islandAnchor() != this.nearest) {
            wm.setIslandAnchor(this.nearest);
        }
        this.drag = null;
        this.nearest = null;
        this.guideY = Float.NaN;
        this.guideX = Float.NaN;
        ModSounds.gui(Sfx.SLIDER_RELEASE);
    }

    private void rightPress(float gx, float gy) {
        if (this.drag != null || this.resizing != null) {
            return;
        }
        Target t = this.targetAt(gx, gy);
        if (t != null) {
            t.reset();
            ModSounds.gui(Sfx.CLICK);
        }
    }

    private void scroll(float gx, float gy, int notches) {
        Target t;
        Target target = t = this.drag != null ? this.drag : this.targetAt(gx, gy);
        if (t == null) {
            return;
        }
        SliderSetting s = t.size();
        double before = s.get();
        s.set(before + (double)notches * s.getStep());
        if (s.get() != before) {
            ModSounds.gui(Sfx.SLIDER_TICK);
        }
    }

    private void resizeTo(float gx, float gy) {
        float[] b = this.resizing.bounds();
        if (b == null || this.resizing.unavailable() != null) {
            this.resizing = null;
            return;
        }
        float w = this.resizeRight ? Math.max(8.0f, gx - this.fixLeft) : b[2];
        float h = this.resizeTop ? Math.max(8.0f, this.fixBottom - gy) : b[3];
        this.resizing.resize(this.fixLeft, this.fixBottom, w, h, this.resizeRight, this.resizeTop);
    }

    private void dragTo(float gx, float gy) {
        float[] b = this.drag.bounds();
        if (b == null || this.drag.unavailable() != null) {
            this.drag = null;
            this.guideY = Float.NaN;
            this.guideX = Float.NaN;
            return;
        }
        float w = b[2];
        float h = b[3];
        float x = this.drag.vertical() ? b[0] : gx - this.grabX;
        float y = gy - this.grabY;
        x = MoveHudScreen.clamp(x, 0.0f, this.sw - w);
        y = MoveHudScreen.clamp(y, 0.0f, this.sh - h);
        this.guideY = Float.NaN;
        this.guideX = Float.NaN;
        if (!MoveHudScreen.func_146272_n() && !this.testFree) {
            if (!this.drag.vertical()) {
                x = this.snap(x, w, true);
            }
            y = this.snap(y, h, false);
        }
        if (this.drag.island()) {
            this.ghostX = x;
            this.ghostY = y;
            this.ghostW = w;
            this.ghostH = h;
            this.nearest = this.nearestPlace(x + w / 2.0f, y + h / 2.0f);
        } else {
            this.drag.move(x, y, w, h);
        }
    }

    private void consider(float at, float line) {
        float d = line - at;
        if (Math.abs(d) < Math.abs(this.bestD)) {
            this.bestD = d;
            this.bestLine = line;
        }
    }

    private float snap(float pos, float size, boolean x) {
        float screen = x ? this.sw : this.sh;
        this.bestD = Float.MAX_VALUE;
        this.bestLine = Float.NaN;
        this.consider(pos, 0.0f);
        this.consider(pos + size / 2.0f, screen / 2.0f);
        this.consider(pos + size, screen);
        for (Target t : this.targets) {
            float[] b;
            if (t == this.drag || (b = t.live()) == null) continue;
            float start = x ? b[0] : b[1];
            float length = x ? b[2] : b[3];
            for (int mine = 0; mine < 3; ++mine) {
                float at = pos + size * (float)mine / 2.0f;
                this.consider(at, start);
                this.consider(at, start + length / 2.0f);
                this.consider(at, start + length);
            }
        }
        if (Math.abs(this.bestD) <= 8.0f / this.sf) {
            if (x) {
                this.guideX = this.bestLine;
            } else {
                this.guideY = this.bestLine;
            }
            return MoveHudScreen.clamp(pos + this.bestD, 0.0f, screen - size);
        }
        return pos;
    }

    private WaterMarkModule.Anchor nearestPlace(float cx, float cy) {
        WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
        WaterMarkModule.Anchor best = null;
        float bestD = Float.MAX_VALUE;
        for (WaterMarkModule.Anchor a : WaterMarkModule.Anchor.values()) {
            float dy;
            float dx;
            float d;
            float[] r = wm.islandBoundsAt(a);
            if (r == null || !((d = (dx = r[0] + r[2] / 2.0f - cx) * dx + (dy = r[1] + r[3] / 2.0f - cy) * dy) < bestD)) continue;
            bestD = d;
            best = a;
        }
        return best;
    }

    private static float clamp(float v, float lo, float hi) {
        return hi < lo ? lo : Math.max(lo, Math.min(hi, v));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        Target edged;
        float gy;
        float gx;
        long now = ClientClock.nanos();
        float dt = this.lastNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastNanos) / 1.0E9f);
        this.lastNanos = now;
        this.readScreen();
        if (this.testMouse != null) {
            gx = this.testMouse[0];
            gy = this.testMouse[1];
        } else {
            gx = (float)Mouse.getX() / this.sf;
            gy = (float)(this.field_146297_k.field_71440_d - Mouse.getY() - 1) / this.sf;
        }
        if (this.resizing != null) {
            this.resizeTo(gx, gy);
        } else if (this.drag != null) {
            this.dragTo(gx, gy);
        }
        Target target = edged = this.resizing != null || this.drag != null ? null : this.edgeTarget(gx, gy);
        int n = this.resizing != null ? (this.resizeTop ? 1 : 0) | (this.resizeRight ? 2 : 0) : (this.hoverEdge = edged != null ? this.edgeAt(edged, gx, gy) : 0);
        this.hover = this.resizing != null ? this.resizing : (this.drag != null ? this.drag : (edged != null ? edged : this.targetAt(gx, gy)));
        this.appear = Easing.approach(this.appear, 1.0f, 7.0f, dt);
        Ui.ensureFonts();
        int accent = FuriahsVisuals.instance.getWaterMark().lookAccent(ColorSetting.clock()) | 0xFF000000;
        Theme.apply(FuriahsVisuals.instance.getTheme().get(), accent);
        float savedPx = Ui.px;
        float savedOffset = Ui.offsetY;
        float k = this.mp / this.sf;
        GlStateManager.func_179094_E();
        GlStateManager.func_179152_a((float)k, (float)k, (float)1.0f);
        GlStateManager.func_179140_f();
        GlStateManager.func_179097_i();
        GlStateManager.func_179118_c();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
        GlStateManager.func_179098_w();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        Ui.px = this.mp;
        Ui.offsetY = 0.0f;
        Ui.beginFrame();
        Ui.pushAlpha(Easing.outCubic(this.appear));
        try {
            this.draw(dt, accent, gx, gy);
        }
        finally {
            Ui.popAlpha();
            Ui.endFrame();
            Ui.px = savedPx;
            Ui.offsetY = savedOffset;
            GlStateManager.func_179121_F();
            GlStateManager.func_179141_d();
            GlStateManager.func_179126_j();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        }
    }

    private void draw(float dt, int accent, float gx, float gy) {
        float u = this.sf / this.mp;
        float vw = (float)this.field_146297_k.field_71443_c / this.mp;
        float vh = (float)this.field_146297_k.field_71440_d / this.mp;
        float line = 1.0f / this.mp;
        if (this.drag != null) {
            int faint = ColorUtil.withAlpha(0xFFFFFF, 0.12f);
            Ui.rect(this.sw / 2.0f * u - line / 2.0f, 0.0f, line, vh, faint);
            Ui.rect(0.0f, this.sh / 2.0f * u - line / 2.0f, vw, line, faint);
        }
        if (!Float.isNaN(this.guideX)) {
            Ui.rect(MoveHudScreen.clamp(this.guideX * u - line / 2.0f, 0.0f, vw - line), 0.0f, line, vh, accent | 0xFF000000);
        }
        if (!Float.isNaN(this.guideY)) {
            Ui.rect(0.0f, MoveHudScreen.clamp(this.guideY * u - line / 2.0f, 0.0f, vh - line), vw, line, accent | 0xFF000000);
        }
        if (this.drag != null && this.drag.island()) {
            WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
            for (WaterMarkModule.Anchor a : WaterMarkModule.Anchor.values()) {
                float[] r = wm.islandBoundsAt(a);
                if (r == null) continue;
                boolean near = a == this.nearest;
                float rr = r[3] * u / 2.0f;
                Ui.roundRect(r[0] * u, r[1] * u, r[2] * u, r[3] * u, rr, ColorUtil.withAlpha(accent, near ? 0.22f : 0.05f));
                Ui.outline(r[0] * u, r[1] * u, r[2] * u, r[3] * u, rr, line, near ? accent | 0xFF000000 : ColorUtil.withAlpha(0xFFFFFF, 0.35f));
            }
        }
        for (Target t : this.targets) {
            if (t == this.hover) continue;
            this.element(t, dt, accent, u);
        }
        if (this.hover != null) {
            this.element(this.hover, dt, accent, u);
        }
        this.panel(dt, accent, gx * u, gy * u, vw, vh);
    }

    private void element(Target t, float dt, int accent, float u) {
        boolean lit = t == this.hover;
        t.hoverT = Easing.approach(t.hoverT, lit ? 1.0f : 0.0f, 14.0f, dt);
        float[] b = t.live();
        if (b == null) {
            return;
        }
        if (t == this.drag && t.island()) {
            b = new float[]{this.ghostX, this.ghostY, this.ghostW, this.ghostH};
        }
        float pad = 2.0f;
        float x = b[0] * u - pad;
        float y = b[1] * u - pad;
        float w = b[2] * u + pad * 2.0f;
        float h = b[3] * u + pad * 2.0f;
        float r = t.island() ? h / 2.0f : 4.0f;
        float e = t.hoverT;
        Ui.roundRect(x, y, w, h, r, ColorUtil.withAlpha(accent, 0.07f + 0.11f * e));
        Ui.outline(x, y, w, h, r, 1.0f / this.mp, ColorUtil.lerp(ColorUtil.withAlpha(0xFFFFFF, 0.55f), accent | 0xFF000000, e));
        if (t.resizable() && e > 0.01f) {
            this.handles(x, y, w, h, accent, e, lit ? this.hoverEdge : 0);
        }
        String note = t.note();
        boolean sizing = t == this.resizing || lit && this.hoverEdge != 0;
        String text = t.name + (note != null ? " (" + note + ")" : "") + " \u00b7 " + (sizing && t.sizeNote() != null ? t.sizeNote() : Math.round(t.size().get() * 100.0) + "%") + (t.vertical() && lit ? " \u00b7 up and down" : "");
        float vw = (float)this.field_146297_k.field_71443_c / this.mp;
        float vh = (float)this.field_146297_k.field_71440_d / this.mp;
        float lw = Ui.width(text, 7.5f) + 12.0f;
        float lx = MoveHudScreen.clamp(x, 2.0f, vw - lw - 2.0f);
        float ly = y - 13.0f - 3.0f;
        if (ly < 2.0f && (ly = y + h + 3.0f) + 13.0f > vh - 2.0f) {
            ly = y + 3.0f;
        }
        int bg = ColorUtil.lerp(-804121056, ColorUtil.withAlpha(ColorUtil.lerp(-15591904, accent, 0.35f), 0.92f), e);
        Ui.roundRect(lx, ly, lw, 13.0f, 6.5f, bg);
        Ui.textMiddle(text, lx + 6.0f, ly + 6.5f, 7.5f, -1, false);
    }

    private void handles(float x, float y, float w, float h, int accent, float e, int edges) {
        float len = Math.min(18.0f, Math.min(w, h) * 0.4f);
        float th = 3.0f;
        float arm = Math.min(9.0f, Math.min(w, h) * 0.25f);
        int on = accent | 0xFF000000;
        int off = ColorUtil.withAlpha(0xFFFFFF, 0.85f);
        Ui.roundRect(x + w / 2.0f - len / 2.0f, y - th / 2.0f, len, th, th / 2.0f, ColorUtil.mulAlpha(edges == 1 ? on : off, e));
        Ui.roundRect(x + w - th / 2.0f, y + h / 2.0f - len / 2.0f, th, len, th / 2.0f, ColorUtil.mulAlpha(edges == 2 ? on : off, e));
        int c = ColorUtil.mulAlpha(edges == 3 ? on : off, e);
        Ui.roundRect(x + w - arm, y - th / 2.0f, arm + th / 2.0f, th, th / 2.0f, c);
        Ui.roundRect(x + w - th / 2.0f, y - th / 2.0f, th, arm + th / 2.0f, th / 2.0f, c);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void panel(float dt, int accent, float mx, float my, float vw, float vh) {
        ArrayList<String> off = new ArrayList<String>();
        for (Target t : this.targets) {
            String why = t.unavailable();
            if (why != null) {
                off.add(t.name + " (" + why + ")");
                continue;
            }
            if (t.bounds() != null) continue;
            off.add(t.name + " (not showing)");
        }
        String hint1 = "Drag to move \u00b7 Scroll to resize \u00b7 Right-click to reset";
        String hint2 = "Shift: move freely \u00b7 Drag the chat's top or right edge to size it";
        String offLine = off.isEmpty() ? null : "Not here: " + MoveHudScreen.join(off);
        float ph = 92.0f + (offLine != null ? 13.0f : 0.0f);
        float px0 = (vw - 300.0f) / 2.0f;
        float py0 = (vh - ph) / 2.0f;
        this.panelA = Easing.approach(this.panelA, this.drag != null ? 0.18f : 1.0f, 10.0f, dt);
        Ui.pushAlpha(this.panelA);
        try {
            boolean light = Theme.LIGHT;
            int fill = light ? -185075461 : -300673249;
            int text = light ? -15065820 : -854792;
            int dim = light ? -10854288 : -5656643;
            Ui.shadow(px0, py0 + 6.0f, 300.0f, ph, 12.0f, 22.0f, light ? 0x30000000 : 0x70000000);
            Ui.roundRect(px0, py0, 300.0f, ph, 12.0f, fill);
            Ui.outline(px0, py0, 300.0f, ph, 12.0f, 1.0f / this.mp, light ? 0x22000000 : 0x26FFFFFF);
            float cx = px0 + 150.0f;
            String title = "Move HUD";
            Ui.textMiddle(title, cx - Ui.widthBold(title, 11.0f) / 2.0f, py0 + 16.0f, 11.0f, text, true);
            Ui.textMiddle(hint1, cx - Ui.width(hint1, 7.6f) / 2.0f, py0 + 34.0f, 7.6f, dim, false);
            Ui.textMiddle(hint2, cx - Ui.width(hint2, 7.2f) / 2.0f, py0 + 46.0f, 7.2f, ColorUtil.withAlpha(dim, 0.8f), false);
            if (offLine != null) {
                String shown = Ui.ellipsize(offLine, 7.2f, 276.0f, false);
                Ui.textMiddle(shown, cx - Ui.width(shown, 7.2f) / 2.0f, py0 + 59.0f, 7.2f, ColorUtil.withAlpha(dim, 0.8f), false);
            }
            this.doneX = cx - 37.0f;
            this.doneY = py0 + ph - 20.0f - 12.0f;
            boolean over = this.panelA > 0.5f && mx >= this.doneX && mx <= this.doneX + 74.0f && my >= this.doneY && my <= this.doneY + 20.0f;
            this.doneHover = Easing.approach(this.doneHover, over ? 1.0f : 0.0f, 16.0f, dt);
            Ui.roundRect(this.doneX, this.doneY, 74.0f, 20.0f, 10.0f, ColorUtil.lerp(accent | 0xFF000000, Theme.hover(accent), this.doneHover));
            String done = "Done";
            Ui.textMiddle(done, cx - Ui.widthBold(done, 8.6f) / 2.0f, this.doneY + 10.0f, 8.6f, -1, true);
        }
        finally {
            Ui.popAlpha();
        }
    }

    private static String join(List<String> parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); ++i) {
            if (i > 0) {
                sb.append(" \u00b7 ");
            }
            sb.append(parts.get(i));
        }
        return sb.toString();
    }

    private Target target(String id) {
        for (Target t : this.targets) {
            if (!t.key.equals(id) && (!id.equals("island") || !t.island())) continue;
            return t;
        }
        throw new IllegalArgumentException("no Move HUD element " + id);
    }

    public String pressForTest(String id, float fx, float fy) {
        this.readScreen();
        Target t = this.target(id);
        float[] b = t.live();
        if (b == null) {
            return id + ": not shown (" + t.unavailable() + ")";
        }
        float gx = b[0] + b[2] * fx;
        float gy = b[1] + b[3] * fy;
        this.testMouse = new float[]{gx, gy};
        this.press(gx, gy);
        return id + ": pressed at " + MoveHudScreen.fmt(gx) + ", " + MoveHudScreen.fmt(gy) + (this.drag == t ? " (dragging)" : " (NOT dragging)");
    }

    public void moveToForTest(String xs, String ys, boolean free) {
        if (this.testMouse == null || this.drag == null) {
            return;
        }
        this.readScreen();
        float[] b = this.drag.bounds();
        if (b == null) {
            return;
        }
        float x = MoveHudScreen.place(xs, this.sw, b[2]);
        float y = MoveHudScreen.place(ys, this.sh, b[3]);
        this.testMouse[0] = x + this.grabX;
        this.testMouse[1] = y + this.grabY;
        this.testFree = free;
    }

    private static float place(String v, float screen, float size) {
        if (v.equals("c")) {
            return (screen - size) / 2.0f;
        }
        float f = Float.parseFloat(v);
        return f < 0.0f || v.startsWith("-") ? screen + f - size : f;
    }

    public void releaseForTest() {
        this.release();
        this.parkForTest();
        this.testFree = false;
    }

    public void parkForTest() {
        this.testMouse = new float[]{1.0f, 1.0f};
    }

    public String resizeForTest(String id, String edge, float dx, float dy) {
        this.readScreen();
        Target t = this.target(id);
        float[] b = t.live();
        if (b == null) {
            return id + ": not shown (" + t.unavailable() + ")";
        }
        float gx = edge.equals("top") ? b[0] + b[2] / 2.0f : b[0] + b[2];
        float gy = edge.equals("right") ? b[1] + b[3] / 2.0f : b[1];
        String before = MoveHudScreen.fmt(b[2]) + " x " + MoveHudScreen.fmt(b[3]) + " (" + t.sizeNote() + ")";
        this.testMouse = new float[]{gx, gy};
        this.press(gx, gy);
        if (this.resizing != t) {
            this.parkForTest();
            return id + ": its " + edge + " edge didn't take the press (FAIL)";
        }
        String grabbed = (this.resizeTop ? "top" : "") + (this.resizeTop && this.resizeRight ? "+" : "") + (this.resizeRight ? "right" : "");
        float w = this.resizeRight ? Math.max(8.0f, gx + dx - this.fixLeft) : b[2];
        float h = this.resizeTop ? Math.max(8.0f, this.fixBottom - (gy + dy)) : b[3];
        float[] a = t.resize(this.fixLeft, this.fixBottom, w, h, this.resizeRight, this.resizeTop);
        this.release();
        this.parkForTest();
        return id + " " + edge + " (grabbed " + grabbed + ") by " + MoveHudScreen.fmt(dx) + ", " + MoveHudScreen.fmt(dy) + ": " + before + " -> " + MoveHudScreen.fmt(a[2]) + " x " + MoveHudScreen.fmt(a[3]) + " (" + t.sizeNote() + "), bottom-left " + MoveHudScreen.fmt(b[0]) + ", " + MoveHudScreen.fmt(b[1] + b[3]) + " -> " + MoveHudScreen.fmt(a[0]) + ", " + MoveHudScreen.fmt(a[1] + a[3]);
    }

    public void scrollForTest(String id, int notches) {
        Target t = this.target(id);
        float[] b = t.live();
        if (b != null) {
            this.scroll(b[0] + b[2] / 2.0f, b[1] + b[3] / 2.0f, notches);
        }
    }

    public void resetForTest(String id) {
        this.target(id).reset();
    }

    public void doneForTest() {
        this.done();
    }

    public String stateForTest() {
        this.readScreen();
        StringBuilder sb = new StringBuilder("screen ").append(MoveHudScreen.fmt(this.sw)).append(" x ").append(MoveHudScreen.fmt(this.sh)).append(" (scale ").append((int)this.sf).append(")");
        for (Target t : this.targets) {
            sb.append("; ").append(t.name).append(": ");
            String why = t.unavailable();
            float[] b = t.bounds();
            if (why != null) {
                sb.append("not here (").append(why).append(")");
                continue;
            }
            if (b == null) {
                sb.append("not showing");
                continue;
            }
            sb.append(MoveHudScreen.fmt(b[0])).append(", ").append(MoveHudScreen.fmt(b[1])).append(" ").append(MoveHudScreen.fmt(b[2])).append(" x ").append(MoveHudScreen.fmt(b[3])).append(" at ").append(Math.round(t.size().get() * 100.0)).append("%");
        }
        sb.append("; island at ").append(FuriahsVisuals.instance.getWaterMark().islandAnchor());
        sb.append("; guides ").append(Float.isNaN(this.guideX) ? "-" : MoveHudScreen.fmt(this.guideX)).append(" / ").append(Float.isNaN(this.guideY) ? "-" : MoveHudScreen.fmt(this.guideY));
        return sb.toString();
    }

    private static String fmt(float v) {
        return String.format(Locale.ROOT, "%.1f", Float.valueOf(v));
    }

    private final class IslandTarget
    extends Target {
        private final WaterMarkModule wm;

        IslandTarget(WaterMarkModule wm) {
            super("WaterMark");
            this.wm = wm;
        }

        @Override
        Object element() {
            return this.wm;
        }

        @Override
        String unavailable() {
            return this.wm.isEnabled() ? null : "off";
        }

        @Override
        float[] bounds() {
            return this.wm.islandBounds();
        }

        @Override
        SliderSetting size() {
            return this.wm.islandScale();
        }

        @Override
        void move(float x, float y, float w, float h) {
        }

        @Override
        void reset() {
            this.wm.resetIslandPlace();
        }

        @Override
        boolean island() {
            return true;
        }
    }

    private final class BarsTarget
    extends Target {
        private final ItemHudElement e;
        private final Object handle;

        BarsTarget(ItemHudElement e) {
            super("Hearts & Hunger", "bars");
            this.handle = new Object();
            this.e = e;
        }

        @Override
        Object element() {
            return this.handle;
        }

        @Override
        String unavailable() {
            return this.e.on() ? this.e.barsMissing() : "off";
        }

        @Override
        float[] bounds() {
            return this.e.barsBoundsGui();
        }

        @Override
        SliderSetting size() {
            return this.e.barsScaleSetting();
        }

        @Override
        void move(float x, float y, float w, float h) {
            this.e.placeBarsGui(x, y, w, h, MoveHudScreen.this.sw, MoveHudScreen.this.sh);
        }

        @Override
        void reset() {
            this.e.resetBarsPlace();
        }

        @Override
        String note() {
            return this.e.barsOnHotbar() ? "on the hotbar" : null;
        }
    }

    private final class ItemHudTarget
    extends Target {
        private final ItemHudElement e;

        ItemHudTarget(ItemHudElement e) {
            super("Hotbar", "itemhud");
            this.e = e;
        }

        @Override
        Object element() {
            return this.e;
        }

        @Override
        String unavailable() {
            if (!this.e.on()) {
                return "off";
            }
            return MoveHudScreen.this.field_146297_k.field_71439_g != null && MoveHudScreen.this.field_146297_k.field_71439_g.func_175149_v() ? "vanilla while spectating" : null;
        }

        @Override
        float[] bounds() {
            return this.e.boundsGui();
        }

        @Override
        SliderSetting size() {
            return this.e.scaleSetting();
        }

        @Override
        void move(float x, float y, float w, float h) {
            this.e.placeGui(y, h, MoveHudScreen.this.sw, MoveHudScreen.this.sh);
        }

        @Override
        void reset() {
            this.e.resetPlace();
        }

        @Override
        boolean vertical() {
            return true;
        }
    }

    private final class ChatTarget
    extends Target {
        private final ChatElement e;

        ChatTarget(ChatElement e) {
            super("Chat");
            this.e = e;
        }

        @Override
        Object element() {
            return this.e;
        }

        @Override
        String unavailable() {
            if (!this.e.on()) {
                return "off";
            }
            if (!MoveHudScreen.this.ui.chatMovable()) {
                return LabyCompat.advancedChat() ? "LabyMod's Advanced Chat draws it" : "vanilla here";
            }
            if (MoveHudScreen.this.field_146297_k.field_71474_y.field_74343_n == EntityPlayer.EnumChatVisibility.HIDDEN) {
                return "hidden in Chat Settings";
            }
            return null;
        }

        @Override
        float[] bounds() {
            return this.e.boundsGui();
        }

        @Override
        SliderSetting size() {
            return this.e.scaleSetting();
        }

        @Override
        void move(float x, float y, float w, float h) {
            this.e.placeGui(x, y, w, h, MoveHudScreen.this.sw, MoveHudScreen.this.sh);
        }

        @Override
        void reset() {
            this.e.resetPlace();
        }

        @Override
        boolean resizable() {
            return true;
        }

        @Override
        float[] resize(float left, float bottom, float w, float h, boolean changeW, boolean changeH) {
            return this.e.resizeGui(left, bottom, w, h, changeW, changeH, MoveHudScreen.this.sw, MoveHudScreen.this.sh);
        }

        @Override
        String sizeNote() {
            return this.e.sizeLabel();
        }
    }

    private final class ScoreboardTarget
    extends Target {
        private final ScoreboardElement e;

        ScoreboardTarget(ScoreboardElement e) {
            super("Scoreboard");
            this.e = e;
        }

        @Override
        Object element() {
            return this.e;
        }

        @Override
        String unavailable() {
            if (!this.e.on()) {
                return "off";
            }
            if (ScoreboardElement.labyModDraws()) {
                return "LabyMod's Scoreboard widget draws it";
            }
            return this.e.notice() != null ? "vanilla here" : null;
        }

        @Override
        float[] bounds() {
            return this.e.boundsGui();
        }

        @Override
        SliderSetting size() {
            return this.e.scaleSetting();
        }

        @Override
        void move(float x, float y, float w, float h) {
            this.e.placeGui(x, y, w, h, MoveHudScreen.this.sw, MoveHudScreen.this.sh);
        }

        @Override
        void reset() {
            this.e.resetPlace();
        }

        @Override
        String note() {
            return this.e.showingSample() ? "sample" : null;
        }
    }

    private abstract class Target {
        final String name;
        final String key;
        float hoverT;

        Target(String name) {
            this(name, name.toLowerCase(Locale.ROOT).replace(" ", ""));
        }

        Target(String name, String key) {
            this.name = name;
            this.key = key;
        }

        abstract Object element();

        abstract String unavailable();

        abstract float[] bounds();

        abstract SliderSetting size();

        abstract void move(float var1, float var2, float var3, float var4);

        abstract void reset();

        boolean vertical() {
            return false;
        }

        boolean island() {
            return false;
        }

        String note() {
            return null;
        }

        boolean resizable() {
            return false;
        }

        float[] resize(float left, float bottom, float w, float h, boolean changeW, boolean changeH) {
            return this.bounds();
        }

        String sizeNote() {
            return null;
        }

        final float[] live() {
            return this.unavailable() == null ? this.bounds() : null;
        }
    }
}

