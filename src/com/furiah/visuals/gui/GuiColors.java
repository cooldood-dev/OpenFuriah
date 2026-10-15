/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL15
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.TabRow;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.popup.Popover;
import com.furiah.visuals.gui.popup.Popovers;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Segmented;
import com.furiah.visuals.gui.widget.SliderWidget;
import com.furiah.visuals.gui.widget.ToggleWidget;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;

public final class GuiColors
extends Popover {
    public static final int TOLERANCE = 2;
    private static final float W = 452.0f;
    private static final float PAD = 12.0f;
    private static final int COLS = 5;
    private static final float OFF = -10000.0f;
    private static final String[] NAMES = new String[]{"Switch", "ON pill", "Slider fill", "Selected chip", "Selected tab", "Heading dot", "FV", "Accent text", "Section tab", "Tab dot", "Island switch", "Weapon Style", "Style tag", "Compare line", "New pill", "Island FV"};
    private static final int ISLAND = 15;
    private static final int ISLAND_SWITCH = 10;
    private static final int STYLE_RING = 11;
    private static final int STYLE_TAG = 12;
    private static final int COMPARE = 13;
    private static final int NEW_PILL = 14;
    private static final int ROWS = 3;
    private static final String[] TABS = new String[]{"One", "Two"};
    private static boolean pending;
    public static String lastSummary;
    public static int lastOff;
    private final float[][] box = new float[NAMES.length][];
    private final int[] expected = new int[NAMES.length];
    private final int[] got = new int[NAMES.length];
    private final int[] diff = new int[NAMES.length];
    private final SliderWidget slider = new SliderWidget(new SliderSetting("colorcheck.slider", "", "", 0.0, 100.0, 60.0, 1.0));
    private final Segmented tabs = new Segmented();
    private final Pill again = new Pill();
    private boolean islandAccent;
    private int stable;
    private boolean measured;
    private float gap = 8.0f;
    private float head = 38.0f;
    private float tileH = 62.0f;
    private float islandH = 58.0f;
    private float foot = 32.0f;

    private GuiColors(float viewH) {
        Arrays.fill(this.diff, -1);
        if (this.preferredH() > viewH - 8.0f) {
            this.gap = 6.0f;
            this.head = 32.0f;
            this.tileH = 48.0f;
            this.islandH = 48.0f;
            this.foot = 28.0f;
        }
    }

    public static void request() {
        pending = true;
        lastOff = -1;
        lastSummary = null;
        FuriahsVisuals.instance.openMenuNextTick();
    }

    static void attach(float viewW, float viewH) {
        if (!pending) {
            return;
        }
        pending = false;
        GuiColors board = new GuiColors(viewH);
        Popovers.open(board, (viewW - 452.0f) / 2.0f, Math.max(0.0f, (viewH - board.preferredH()) / 2.0f - 4.0f), 0.0f, 0.0f);
    }

    @Override
    protected float preferredW() {
        return 452.0f;
    }

    @Override
    protected float preferredH() {
        return this.head + 3.0f * (this.tileH + this.gap) + this.islandH + this.foot;
    }

    @Override
    protected void renderContent(float mx, float my, float dt, int accent) {
        String summary;
        if (this.appear > 0.99f) {
            this.appear = 1.0f;
        }
        int a = accent | 0xFF000000;
        Ui.textMiddle("Accent colors", this.x + 12.0f, this.y + this.head * 0.34f, 10.0f, Theme.TEXT, true);
        String sub = "Accent " + GuiColors.hex(a) + (a == Theme.ACCENT ? "" : " (the token is " + GuiColors.hex(Theme.ACCENT) + ")") + "  \u00b7  each part within \u00b1" + 2 + " per channel, read where it is solid";
        Ui.textMiddle(Ui.ellipsize(sub, 7.6f, this.w - 24.0f, false), this.x + 12.0f, this.y + this.head * 0.71f, 7.6f, Theme.TEXT_DIM, false);
        float tw = (this.w - 24.0f - this.gap * 4.0f) / 5.0f;
        for (int i = 0; i < 15; ++i) {
            float tx = this.x + 12.0f + (float)(i % 5) * (tw + this.gap);
            float ty = this.y + this.head + (float)(i / 5) * (this.tileH + this.gap);
            this.tile(i, tx, ty, tw, a, dt);
        }
        this.islandTile(this.x + 12.0f, this.y + this.head + 3.0f * (this.tileH + this.gap), this.w - 24.0f);
        if (!this.measured) {
            int n = this.stable = this.appear >= 1.0f && Ui.alpha() >= 0.999f ? this.stable + 1 : 0;
            if (this.stable >= 3) {
                this.measure();
            }
        }
        float fy = this.y + this.h - this.foot + (this.foot - 20.0f) / 2.0f;
        String string = lastOff < 0 ? "Measuring\u2026" : (lastOff == 0 ? "All parts show the exact color." : (summary = lastOff + " part" + (lastOff == 1 ? " is" : "s are") + " off: see the red ones."));
        Ui.textMiddle(summary, this.x + 12.0f, fy + 10.0f, 8.4f, lastOff == 0 ? -12723068 : (lastOff > 0 ? Theme.OFF : Theme.TEXT_DIM), true);
        String label = "Again";
        this.again.layout(this.x + this.w - 12.0f - (Ui.width(label, 8.8f) + 20.0f), fy, label);
        this.again.draw(label, mx, my, dt, a, false, this.measured);
    }

    private void tile(int i, float tx, float ty, float tw, int a, float dt) {
        Ui.roundRect(tx, ty, tw, this.tileH, 7.0f, Theme.SURFACE);
        Ui.textMiddle(NAMES[i], tx + 7.0f, ty + 9.0f, 7.4f, Theme.TEXT_DIM, false);
        float cx = tx + tw / 2.0f;
        float cy = ty + this.tileH / 2.0f + 1.0f;
        this.expected[i] = a;
        switch (i) {
            case 0: {
                float sx = cx - 14.0f;
                float sy = cy - 7.5f;
                ToggleWidget.drawSwitch(sx, sy, 28.0f, 15.0f, 1.0f, a);
                this.box[i] = new float[]{sx + 3.0f, sy + 5.5f, 4.0f, 4.0f};
                break;
            }
            case 1: {
                float px = cx - 14.0f;
                ToggleWidget.drawPill(px, cy, 28.0f, 13.0f, 1.0f, a, 0.0f);
                this.box[i] = new float[]{px + 2.5f, cy - 1.5f, 3.0f, 3.0f};
                break;
            }
            case 2: {
                this.slider.x = tx + 7.0f;
                this.slider.y = ty + this.tileH / 2.0f - 21.0f;
                this.slider.w = tw - 14.0f;
                this.slider.render(-10000.0f, -10000.0f, dt, a);
                float[] m = this.slider.fillMiddleForCheck();
                this.box[i] = new float[]{m[0] - 2.0f, m[1] - 1.0f, 4.0f, 2.0f};
                break;
            }
            case 3: {
                String label = "Chip";
                float cw = Ui.widthBold(label, 8.6f) + 20.0f;
                float ch = 18.0f;
                float chx = cx - cw / 2.0f;
                float chy = cy - ch / 2.0f;
                Ui.roundRect(chx, chy, cw, ch, ch / 2.0f, Theme.ACCENT_SOFT);
                Ui.accentOutline(chx, chy, cw, ch, ch / 2.0f, 1.0f, a);
                Ui.textMiddle(label, chx + 10.0f, cy, 8.6f, Theme.TEXT, true);
                this.box[i] = new float[]{cx - 2.0f, chy - 1.5f, 4.0f, 4.0f};
                break;
            }
            case 4: {
                float sx = tx + 7.0f;
                float sw = tw - 14.0f;
                this.tabs.render(sx, cy - 9.0f, sw, 18.0f, TABS, 0, -10000.0f, -10000.0f, dt, a);
                this.box[i] = new float[]{sx + 0.5f, cy - 2.0f, 4.0f, 4.0f};
                break;
            }
            case 5: {
                Ui.glow(cx, cy, 14.0f, ColorUtil.withAlpha(a, 0.35f));
                Ui.circle(cx, cy, 2.2f, a);
                this.box[i] = new float[]{cx - 1.0f, cy - 1.0f, 2.0f, 2.0f};
                break;
            }
            case 6: {
                float fw = Ui.widthHeavy("FV", 9.6f);
                Ui.textMiddleHeavy("FV", cx - fw / 2.0f, cy, 9.6f, a);
                this.box[i] = new float[]{cx - fw / 2.0f, cy - 4.5f, fw, 9.0f};
                break;
            }
            case 7: {
                String s = "Saved";
                float sw = Ui.widthHeavy(s, 8.4f);
                Ui.textMiddleHeavy(s, cx - sw / 2.0f, cy, 8.4f, a);
                this.box[i] = new float[]{cx - sw / 2.0f, cy - 4.0f, sw, 8.0f};
                break;
            }
            case 8: {
                String label = "Chat";
                float th = 20.0f;
                float ic = th * 0.52f;
                float tw2 = 9.0f + ic + 5.0f + Ui.widthBold(label, 9.0f) + 9.0f;
                float tx2 = cx - tw2 / 2.0f;
                float ty2 = cy - th / 2.0f;
                Ui.roundRect(tx2, ty2, tw2, th, th / 2.0f, Theme.ACCENT_SOFT);
                Ui.accentOutline(tx2, ty2, tw2, th, th / 2.0f, 1.0f, a);
                IslandIcons.draw(IslandIcons.Icon.CHAT, tx2 + 9.0f, ty2 + (th - ic) / 2.0f, ic, a);
                Ui.textMiddle(label, tx2 + 9.0f + ic + 5.0f, cy, 9.0f, Theme.TEXT, true);
                this.box[i] = new float[]{tx2 + tw2 / 2.0f - 2.0f, ty2 - 1.5f, 4.0f, 4.0f};
                break;
            }
            case 9: {
                TabRow.dot(cx, cy, 2.7f, 1.0f, 0.0f, a, true);
                this.box[i] = new float[]{cx - 1.0f, cy - 1.0f, 2.0f, 2.0f};
                break;
            }
            case 10: {
                WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
                this.box[i] = wm.drawPanelSwitchForColorCheck(tx, ty + 12.0f, tw, this.tileH - 24.0f);
                this.expected[i] = wm.panelSwitchColorForCheck();
                break;
            }
            case 11: {
                WeaponsModule w = GuiColors.weapons();
                float rw = Math.min(tw - 14.0f, 64.0f);
                float rh = Math.min(22.0f, this.tileH - 30.0f);
                this.box[i] = w == null ? null : w.drawStyleRingForColorCheck(cx - rw / 2.0f, cy - rh / 2.0f, rw, rh, a);
                break;
            }
            case 12: {
                WeaponsModule w = GuiColors.weapons();
                this.box[i] = w == null ? null : w.drawStyleTagForColorCheck(cx - 8.0f, cy - 5.0f, a);
                break;
            }
            case 13: {
                WeaponsModule w = GuiColors.weapons();
                this.box[i] = w == null ? null : w.drawCompareHandleForColorCheck(cx, cy, Math.min(26.0f, this.tileH - 30.0f), a);
                break;
            }
            default: {
                WeaponsModule w = GuiColors.weapons();
                this.box[i] = w == null ? null : w.drawNewPillForColorCheck(cx - 10.0f, cy - 5.0f, a);
                break;
            }
        }
        this.result(i, tx, ty + this.tileH - 9.0f, tw);
    }

    private static WeaponsModule weapons() {
        Module m = FuriahsVisuals.instance.getModules().get("weapons");
        return m instanceof WeaponsModule ? (WeaponsModule)m : null;
    }

    private void islandTile(float tx, float ty, float tw) {
        Ui.roundRect(tx, ty, tw, this.islandH, 7.0f, Theme.SURFACE);
        WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
        this.box[15] = wm.drawIslandForColorCheck(tx + 7.0f, ty + 14.0f, tw - 14.0f, this.islandH - 27.0f);
        int[] c = wm.fvColorForCheck();
        this.expected[15] = c[0];
        this.islandAccent = c[1] == 1;
        Ui.textMiddle("Island FV  \u00b7  " + (this.islandAccent ? "the island's accent " : "set to another color ") + GuiColors.hex(c[0]), tx + 7.0f, ty + 9.0f, 7.4f, Theme.TEXT_DIM, false);
        this.result(15, tx, ty + this.islandH - 9.0f, tw);
    }

    private void result(int i, float tx, float ry, float tw) {
        if (this.diff[i] < 0) {
            Ui.textMiddle("\u2026", tx + 7.0f, ry, 7.2f, Theme.TEXT_MUTED, false);
            return;
        }
        boolean ok = this.diff[i] <= 2;
        String s = (ok ? "\u2713 " : "\u00d7 ") + GuiColors.hex(this.got[i]) + (this.diff[i] == 0 ? "" : "  " + this.diff[i] + " off");
        Ui.textMiddle(Ui.ellipsize(s, 7.2f, tw - 14.0f, true), tx + 7.0f, ry, 7.2f, ok ? -12723068 : Theme.OFF, true);
    }

    private void measure() {
        this.measured = true;
        int off = 0;
        StringBuilder bad = new StringBuilder();
        for (int i = 0; i < NAMES.length; ++i) {
            if (this.box[i] == null) {
                this.diff[i] = -1;
                continue;
            }
            this.read(i);
            if (this.diff[i] > 2) {
                ++off;
                bad.append(bad.length() == 0 ? "" : ", ").append(NAMES[i]).append(' ').append(GuiColors.hex(this.got[i])).append(" (").append(this.diff[i]).append(" off)");
            }
            FuriahsVisuals.LOG.info("GUI colors: {} expected {}, read {} ({} off)", new Object[]{NAMES[i], GuiColors.hex(this.expected[i]), GuiColors.hex(this.got[i]), this.diff[i]});
        }
        lastOff = off;
        String theme = FuriahsVisuals.instance.getTheme().get().displayName();
        lastSummary = String.format(Locale.ROOT, "%d of %d parts within \u00b1%d of %s (%s, GUI %.2f px/unit)%s", NAMES.length - off, NAMES.length, 2, GuiColors.hex(this.expected[0]), theme, Float.valueOf(Ui.px), off == 0 ? "" : ": off: " + bad);
        FuriahsVisuals.LOG.info("GUI colors: {}", new Object[]{lastSummary});
        FuriahsVisuals.chat("GUI colors: " + lastSummary);
    }

    private void read(int i) {
        Minecraft mc = Minecraft.func_71410_x();
        float[] b = this.box[i];
        int x0 = GuiColors.clamp((int)Math.floor(b[0] * Ui.px), 0, mc.field_71443_c - 1);
        int x1 = GuiColors.clamp((int)Math.ceil((b[0] + b[2]) * Ui.px), x0 + 1, mc.field_71443_c);
        int y0 = GuiColors.clamp((int)Math.floor((b[1] + Ui.offsetY) * Ui.px), 0, mc.field_71440_d - 1);
        int y1 = GuiColors.clamp((int)Math.ceil((b[1] + b[3] + Ui.offsetY) * Ui.px), y0 + 1, mc.field_71440_d);
        int pw = x1 - x0;
        int ph = y1 - y0;
        ByteBuffer pixels = BufferUtils.createByteBuffer((int)(pw * ph * 4));
        int packBuffer = GL11.glGetInteger((int)35053);
        if (packBuffer != 0) {
            GL15.glBindBuffer((int)35051, (int)0);
        }
        GL11.glReadPixels((int)x0, (int)(mc.field_71440_d - y1), (int)pw, (int)ph, (int)6408, (int)5121, (ByteBuffer)pixels);
        if (packBuffer != 0) {
            GL15.glBindBuffer((int)35051, (int)packBuffer);
        }
        int e = this.expected[i];
        int er = e >> 16 & 0xFF;
        int eg = e >> 8 & 0xFF;
        int eb = e & 0xFF;
        int best = Integer.MAX_VALUE;
        int bestColor = 0;
        for (int p = 0; p < pw * ph; ++p) {
            int r = pixels.get(p * 4) & 0xFF;
            int g = pixels.get(p * 4 + 1) & 0xFF;
            int bl = pixels.get(p * 4 + 2) & 0xFF;
            int d = Math.max(Math.abs(r - er), Math.max(Math.abs(g - eg), Math.abs(bl - eb)));
            if (d >= best) continue;
            best = d;
            bestColor = 0xFF000000 | r << 16 | g << 8 | bl;
        }
        this.got[i] = bestColor;
        this.diff[i] = best;
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    private static String hex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button == 0 && this.measured && this.again.contains(mx, my)) {
            this.measured = false;
            this.stable = 0;
            Arrays.fill(this.diff, -1);
            lastOff = -1;
            ModSounds.gui(Sfx.CLICK);
        }
        return this.contains(mx, my);
    }

    @Override
    public String tooltip(float mx, float my) {
        return this.again.contains(mx, my) ? "Reads every part again (after changing the theme or the accent)" : null;
    }

    public static void againForTest() {
        if (Popovers.current() instanceof GuiColors) {
            GuiColors g = (GuiColors)Popovers.current();
            g.measured = false;
            g.stable = 0;
            Arrays.fill(g.diff, -1);
            lastOff = -1;
        }
    }

    public static boolean isOpen() {
        return Popovers.current() instanceof GuiColors;
    }

    static {
        lastOff = -1;
    }
}

