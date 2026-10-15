/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiChat
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.GuiCheck;
import com.furiah.visuals.gui.UiProbe;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;

public final class IslandCheck {
    private static final String[] KINDS = new String[]{"quick settings", "quick settings (narrow)", "panel, 1 column", "panel, 2 columns", "panel, 3 columns", "panel, 1 column, big island", "panel, 1 column, big island, scrolled"};
    private static final int SETTLE = 24;
    private static final int SCROLL = 12;
    private static IslandCheck running;
    public static String lastSummary;
    public static int lastCount;
    private final WaterMarkModule wm;
    private final String menuSummary;
    private final int menuCount;
    private int anchor;
    private int kind = -1;
    private int wait;
    private boolean measureNext;
    private boolean scrolled;
    private int states;
    private final Map<String, String[]> found = new LinkedHashMap<String, String[]>();
    private final long started = System.currentTimeMillis();
    private WaterMarkModule.Anchor anchorBefore;
    private WaterMarkModule.PanelColumns columnsBefore;
    private double scaleBefore;

    private IslandCheck(WaterMarkModule wm, String menuSummary, int menuCount) {
        this.wm = wm;
        this.menuSummary = menuSummary;
        this.menuCount = menuCount;
    }

    public static boolean isRunning() {
        return running != null;
    }

    public static boolean start(String menuSummary, int menuCount) {
        Minecraft mc = Minecraft.func_71410_x();
        WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
        if (mc.field_71441_e == null || wm == null || !wm.isEnabled()) {
            return false;
        }
        IslandCheck c = new IslandCheck(wm, menuSummary, menuCount);
        c.anchorBefore = wm.anchor.get();
        c.columnsBefore = wm.panelColumns.get();
        c.scaleBefore = wm.scale.get();
        running = c;
        FuriahsVisuals.LOG.info("GUI check: the island, {} states", new Object[]{WaterMarkModule.Anchor.values().length * KINDS.length});
        return true;
    }

    static void tick() {
        IslandCheck c = running;
        if (c == null) {
            return;
        }
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71441_e == null) {
            c.finish(false);
            return;
        }
        if (!(mc.field_71462_r instanceof GuiChat)) {
            mc.func_147108_a((GuiScreen)new GuiChat());
            c.wait = 6;
            return;
        }
        if (c.wait > 0) {
            --c.wait;
            return;
        }
        if (c.measureNext) {
            return;
        }
        c.next();
    }

    private void next() {
        boolean panel;
        WaterMarkModule.Anchor[] anchors = WaterMarkModule.Anchor.values();
        ++this.kind;
        if (this.kind >= KINDS.length) {
            this.kind = 0;
            ++this.anchor;
        }
        if (this.anchor >= anchors.length) {
            this.finish(true);
            return;
        }
        this.wm.anchor.set(anchors[this.anchor]);
        this.wm.island.roomForTest = this.kind == 1 ? 260.0f : Float.NaN;
        this.wm.scale.set(this.kind >= 5 ? 2.0 : this.scaleBefore);
        this.wm.panelColumns.set(this.kind == 3 ? WaterMarkModule.PanelColumns.TWO : (this.kind == 4 ? WaterMarkModule.PanelColumns.THREE : WaterMarkModule.PanelColumns.ONE));
        if (!this.wm.isSettingsViewOpen()) {
            this.wm.settingsViewForTest(true);
        }
        boolean bl = panel = this.kind >= 2;
        if (panel != this.wm.isModulesRowOpen()) {
            this.wm.openModulesRow(panel);
        }
        this.scrolled = false;
        this.wait = 24;
        this.measureNext = true;
        if (this.kind == 6) {
            for (int i = 0; i < 40; ++i) {
                this.wm.island.modulesPanel().wheel(-120);
            }
            this.wait = 36;
        }
    }

    static boolean measuring() {
        IslandCheck c = running;
        return c != null && c.measureNext && c.wait <= 0;
    }

    static void measured(List<UiProbe.Item> items) {
        IslandCheck c = running;
        if (c == null) {
            return;
        }
        c.measureNext = false;
        ++c.states;
        String state = WaterMarkModule.Anchor.values()[c.anchor].displayName() + ", " + KINDS[c.kind];
        for (UiProbe.Overlap o : UiProbe.overlaps(new ArrayList<UiProbe.Item>(items))) {
            String key = c.kind + "|" + o.a.label + "|" + o.b.label;
            if (c.found.containsKey(key)) continue;
            c.found.put(key, new String[]{state, o.toString()});
        }
        if (items.isEmpty()) {
            c.found.put(c.kind + "|empty|" + c.anchor, new String[]{state, "nothing recorded (the island was not drawn)"});
        }
    }

    private void finish(boolean done) {
        running = null;
        this.wm.anchor.set(this.anchorBefore);
        this.wm.panelColumns.set(this.columnsBefore);
        this.wm.scale.set(this.scaleBefore);
        this.wm.island.roomForTest = Float.NaN;
        this.wm.openModulesRow(false);
        this.wm.settingsViewForTest(false);
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71462_r instanceof GuiChat) {
            mc.func_147108_a(null);
        }
        String island = String.format(Locale.ROOT, "the island %s: %d overlap%s in %d states (%.0f s)", done ? "done" : "stopped", this.found.size(), this.found.size() == 1 ? "" : "s", this.states, (double)(System.currentTimeMillis() - this.started) / 1000.0);
        StringBuilder sb = new StringBuilder("\n").append(island).append('\n');
        for (String[] f : this.found.values()) {
            sb.append('\n').append("Island (").append(f[0]).append(")\n  ").append(f[1]).append('\n');
            FuriahsVisuals.LOG.info("GUI check: island ({}): {}", new Object[]{f[0], f[1]});
        }
        File out = new File(mc.field_71412_D, "logs/furiahsvisuals-gui-check.txt");
        try {
            out.getParentFile().mkdirs();
            Files.write(out.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        }
        catch (IOException e) {
            FuriahsVisuals.LOG.warn("GUI check: could not write {}", new Object[]{out, e});
        }
        lastSummary = island;
        lastCount = this.found.size();
        FuriahsVisuals.LOG.info("GUI check: {}", new Object[]{island});
        FuriahsVisuals.chat("GUI check: " + island + (this.found.isEmpty() ? "." : ": see logs/furiahsvisuals-gui-check.txt"));
        GuiCheck.islandDone(this.menuSummary + "; " + island, this.menuCount + this.found.size());
    }

    static {
        lastCount = -1;
    }
}

