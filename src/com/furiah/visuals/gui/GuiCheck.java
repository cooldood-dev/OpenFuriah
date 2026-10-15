/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.gui.SectionCategories;
import com.furiah.visuals.gui.UiProbe;
import com.furiah.visuals.gui.layout.LayoutPage;
import com.furiah.visuals.gui.layout.SectionLayout;
import com.furiah.visuals.gui.layout.SectionLayouts;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.watermark.IslandCheck;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.render.Easing;
import com.google.gson.JsonElement;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;

public final class GuiCheck {
    private static final Density.Mode[] DENSITIES = new Density.Mode[]{Density.Mode.COMFORTABLE, Density.Mode.COMPACT, Density.Mode.DENSE};
    private static final int[] SCALES = new int[]{75, 100, 125, 150, 200};
    private static final int CONFIG_FRAMES = 14;
    private static final int PAGE_FRAMES = 5;
    private static final int SCROLL_FRAMES = 2;
    static final String COMPARE = "+compare";
    private static GuiCheck pending;
    static GuiCheck running;
    private final List<String[]> configs = new ArrayList<String[]>();
    private final List<Page> pages = new ArrayList<Page>();
    private int config = -1;
    private int pageIndex;
    private int wait;
    private float scroll;
    private boolean measureNext;
    private int states;
    private int frames;
    private final Map<String, Found> found = new LinkedHashMap<String, Found>();
    private long started;
    private Density.Mode savedDensity;
    private int savedScale;
    private int savedPanelW;
    private int savedPanelH;
    private boolean savedAuto;
    private boolean savedFull;
    private MenuPrefs.SidebarStyle savedSidebar;
    private JsonElement savedMemory;
    private String savedUiTab;
    public static String lastSummary;
    public static int lastCount;

    private GuiCheck() {
        for (Density.Mode d : DENSITIES) {
            for (int s : SCALES) {
                this.configs.add(new String[]{d.name(), String.valueOf(s), "large", "FULL"});
                this.configs.add(new String[]{d.name(), String.valueOf(s), "small", "FULL"});
            }
        }
        this.configs.add(new String[]{"COMPACT", "100", "large", "HIDDEN"});
        this.configs.add(new String[]{"COMFORTABLE", "125", "small", "HIDDEN"});
    }

    public static void request() {
        pending = new GuiCheck();
        FuriahsVisuals.instance.openMenuNextTick();
    }

    static void attach(FuriahScreen screen) {
        if (pending != null) {
            running = pending;
            pending = null;
            running.start(screen);
        }
    }

    private void start(FuriahScreen screen) {
        this.started = System.currentTimeMillis();
        this.savedDensity = MenuPrefs.VIEW_THEME.get();
        this.savedScale = MenuPrefs.GUI_SCALE.getInt();
        this.savedAuto = MenuPrefs.GUI_SCALE_AUTO.get();
        this.savedPanelW = MenuPrefs.PANEL_W.getInt();
        this.savedPanelH = MenuPrefs.PANEL_H.getInt();
        this.savedFull = MenuPrefs.FULL_SCREEN.get();
        this.savedSidebar = MenuPrefs.SIDEBAR.get();
        this.savedMemory = MenuMemory.snapshot();
        this.savedUiTab = FuriahsVisuals.instance.getUi().currentTabId();
        this.buildPages();
        Easing.instant = true;
        FuriahsVisuals.LOG.info("GUI check: {} configurations x {} pages", new Object[]{this.configs.size(), this.pages.size()});
        FuriahsVisuals.chat("GUI check: going through " + this.configs.size() + " configurations of " + this.pages.size() + " pages (Esc stops it)\u2026");
    }

    private void buildPages() {
        for (Module m : SectionCategories.ordered(FuriahsVisuals.instance.getModules().getModules())) {
            boolean weapons = "weapons".equals(m.getId());
            SectionLayout l = SectionLayouts.of(m);
            for (LayoutPage p : l.pages) {
                String sub;
                if (l.tabbed() && p.isSection()) continue;
                String string = sub = p.isSection() ? null : p.key;
                if (weapons && p.isSection()) {
                    for (String tab : new String[]{"FIRST_PERSON", "THIRD_PERSON", "MODEL"}) {
                        this.pages.add(new Page(m, null, tab + COMPARE, false, null));
                    }
                    for (String tab : new String[]{"FIRST_PERSON", "THIRD_PERSON", "MODEL"}) {
                        this.pages.add(new Page(m, null, tab, false, null));
                    }
                    this.pages.add(new Page(m, null, null, true, null));
                    continue;
                }
                this.pages.add(new Page(m, sub, null, false, null));
                if ((!p.isSection() || !"watermark".equals(m.getId())) && (!p.isTab() || !"ui".equals(m.getId()))) continue;
                this.pages.add(new Page(m, sub, null, true, null));
            }
            if (!l.tabbed()) continue;
            for (Object mode : (Object)new int[]{1, 2, 3}) {
                this.pages.add(new Page(m, l.firstPage().key, null, false, null, (int)mode));
            }
        }
        this.pages.add(new Page(null, null, null, false, "#settings"));
        this.pages.add(new Page(null, null, null, false, "#presets"));
        this.pages.add(new Page(null, null, null, false, "#search"));
    }

    private String state() {
        String[] c = this.configs.get(Math.max(0, this.config));
        return c[0] + " " + c[1] + "% " + c[2] + " panel, " + c[3] + " sidebar";
    }

    boolean beforeFrame(FuriahScreen s) {
        ++this.frames;
        if (this.wait > 0) {
            --this.wait;
            return this.wait == 0 && this.measureNext;
        }
        if (this.config < 0) {
            this.nextConfig(s);
            return false;
        }
        float[] e = s.checkScroll();
        float max = e[0];
        float view = e[1];
        if (this.scroll < max - 0.5f) {
            this.scroll = Math.min(max, this.scroll + Math.max(40.0f, view * 0.8f));
            s.checkScrollTo(this.scroll);
            this.wait = 2;
            this.measureNext = true;
            return false;
        }
        ++this.pageIndex;
        if (this.pageIndex >= this.pages.size()) {
            this.pageIndex = 0;
            if (this.config + 1 >= this.configs.size()) {
                this.finish(s, true);
                return false;
            }
            this.nextConfig(s);
            return false;
        }
        this.showPage(s);
        return false;
    }

    private void nextConfig(FuriahScreen s) {
        ++this.config;
        String[] c = this.configs.get(this.config);
        MenuPrefs.VIEW_THEME.set(Density.Mode.valueOf(c[0]));
        MenuPrefs.GUI_SCALE.set(Integer.parseInt(c[1]));
        MenuPrefs.GUI_SCALE_AUTO.set(false);
        MenuPrefs.SIDEBAR.set(MenuPrefs.SidebarStyle.valueOf(c[3]));
        if (c[2].equals("small")) {
            MenuPrefs.FULL_SCREEN.set(false);
            MenuPrefs.PANEL_W.set(1.0);
            MenuPrefs.PANEL_H.set(1.0);
        } else {
            MenuPrefs.FULL_SCREEN.set(true);
        }
        this.pageIndex = 0;
        this.showPage(s);
        this.wait = 14;
    }

    private void showPage(FuriahScreen s) {
        Page p = this.pages.get(this.pageIndex);
        s.checkShow(p);
        this.scroll = 0.0f;
        s.checkScrollTo(0.0f);
        this.wait = Math.max(this.wait, 5);
        this.measureNext = true;
    }

    void measured(FuriahScreen s, List<UiProbe.Item> items) {
        this.measureNext = false;
        ++this.states;
        Page p = this.pages.get(this.pageIndex);
        for (UiProbe.Overlap o : UiProbe.overlaps(new ArrayList<UiProbe.Item>(items))) {
            String key = p.name() + "|" + o.a.label + "|" + o.b.label;
            Found f = this.found.get(key);
            if (f != null) {
                ++f.times;
                continue;
            }
            this.found.put(key, new Found(p.name(), this.state() + ", scrolled " + Math.round(this.scroll), o.toString()));
        }
    }

    void abort(FuriahScreen s) {
        this.finish(s, false);
    }

    private void finish(FuriahScreen s, boolean done) {
        Module weapons;
        running = null;
        Easing.instant = false;
        MenuPrefs.VIEW_THEME.set(this.savedDensity);
        MenuPrefs.GUI_SCALE.set(this.savedScale);
        MenuPrefs.GUI_SCALE_AUTO.set(this.savedAuto);
        MenuPrefs.PANEL_W.set(this.savedPanelW);
        MenuPrefs.PANEL_H.set(this.savedPanelH);
        MenuPrefs.FULL_SCREEN.set(this.savedFull);
        MenuPrefs.SIDEBAR.set(this.savedSidebar);
        MenuMemory.restore(this.savedMemory);
        if (this.savedUiTab != null) {
            FuriahsVisuals.instance.getUi().selectForTest(this.savedUiTab);
        }
        if ((weapons = FuriahsVisuals.instance.getModules().get("weapons")) instanceof WeaponsModule) {
            ((WeaponsModule)weapons).compareForTest(false, -1.0f);
        }
        s.checkDone();
        String summary = String.format(Locale.ROOT, "GUI check %s: %d overlap%s in %d states (%d configurations, %d pages, %d frames, %.0f s)", done ? "done" : "stopped", this.found.size(), this.found.size() == 1 ? "" : "s", this.states, Math.min(this.configs.size(), this.config + 1), this.pages.size(), this.frames, (double)(System.currentTimeMillis() - this.started) / 1000.0);
        File out = new File(Minecraft.func_71410_x().field_71412_D, "logs/furiahsvisuals-gui-check.txt");
        StringBuilder sb = new StringBuilder(summary).append('\n');
        for (Found f : this.found.values()) {
            sb.append('\n').append(f.page).append("  (").append(f.state).append(f.times > 1 ? ", " + f.times + " times" : "").append(")\n  ").append(f.what).append('\n');
        }
        try {
            out.getParentFile().mkdirs();
            Files.write(out.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
        }
        catch (IOException e) {
            FuriahsVisuals.LOG.warn("GUI check: could not write {}", new Object[]{out, e});
        }
        FuriahsVisuals.LOG.info(summary);
        for (Found f : this.found.values()) {
            FuriahsVisuals.LOG.info("GUI check: {} ({}): {}", new Object[]{f.page, f.state, f.what});
        }
        FuriahsVisuals.chat(summary + (this.found.isEmpty() ? "." : ": see logs/furiahsvisuals-gui-check.txt"));
        lastSummary = summary;
        lastCount = this.found.size();
        if (done && IslandCheck.start(summary, this.found.size())) {
            s.closeForCheck();
        } else if (done) {
            FuriahsVisuals.LOG.info("GUI check: the island's part skipped (it needs a world and the WaterMark on)");
        }
    }

    public static void islandDone(String summary, int count) {
        lastSummary = summary;
        lastCount = count;
    }

    public static boolean isRunning() {
        return running != null || IslandCheck.isRunning();
    }

    static {
        lastCount = -1;
    }

    private static final class Found {
        final String page;
        final String state;
        final String what;
        int times = 1;

        Found(String page, String state, String what) {
            this.page = page;
            this.state = state;
            this.what = what;
        }
    }

    static final class Page {
        final Module module;
        final String sub;
        final String weaponTab;
        final boolean previewsFolded;
        final String special;
        final int tabMode;

        Page(Module module, String sub, String weaponTab, boolean previewsFolded, String special) {
            this(module, sub, weaponTab, previewsFolded, special, -1);
        }

        Page(Module module, String sub, String weaponTab, boolean previewsFolded, String special, int tabMode) {
            this.module = module;
            this.sub = sub;
            this.weaponTab = weaponTab;
            this.previewsFolded = previewsFolded;
            this.special = special;
            this.tabMode = tabMode;
        }

        String name() {
            if (this.special != null) {
                return this.special;
            }
            StringBuilder sb = new StringBuilder(this.module.getName());
            if (this.sub != null && !this.sub.isEmpty()) {
                sb.append(" \u203a ").append(this.sub);
            }
            if (this.weaponTab != null) {
                sb.append(" [preview ").append(this.weaponTab).append(']');
            }
            if (this.previewsFolded) {
                sb.append(" [previews folded]");
            }
            if (this.tabMode >= 0) {
                sb.append(this.tabMode == 1 ? " [tabs: short names]" : (this.tabMode == 2 ? " [tabs: icons]" : " [tabs: \u22ef]"));
            }
            return sb.toString();
        }
    }
}

