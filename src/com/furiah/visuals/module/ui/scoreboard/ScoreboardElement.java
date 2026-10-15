/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiIngame
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.scoreboard.Score
 *  net.minecraft.scoreboard.ScoreObjective
 *  net.minecraft.scoreboard.ScorePlayerTeam
 *  net.minecraft.scoreboard.Scoreboard
 *  net.minecraft.scoreboard.Team
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$ElementType
 */
package com.furiah.visuals.module.ui.scoreboard;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.hud.HudEditor;
import com.furiah.visuals.hud.HudGl;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.hud.HudPosition;
import com.furiah.visuals.module.MiniSection;
import com.furiah.visuals.module.ui.LabyCompat;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.module.ui.UiElement;
import com.furiah.visuals.module.ui.UiHooks;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardLinesWidget;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardPreviewWidget;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardRenderer;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardRules;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.TextSetting;
import com.furiah.visuals.setting.WidgetSetting;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

public final class ScoreboardElement
extends UiElement {
    static final String SAMPLE_TITLE = "\u00a7e\u00a7lFURIAH GAMES";
    static final String[][] SAMPLE = new String[][]{{"\u00a7701/10/26 \u00a78m12A", "9"}, {" ", "8"}, {"Kills: \u00a7a12", "7"}, {"Deaths: \u00a7c3", "6"}, {"  ", "5"}, {"Coins: \u00a76340", "4"}, {"Map: \u00a7bGlacier", "3"}, {"   ", "2"}, {"\u00a7ewww.server.net", "1"}};
    ModeSetting<Kind> kind;
    BooleanSetting background;
    SliderSetting opacity;
    ModeSetting<HudLook.Mode> look;
    SliderSetting radius;
    BooleanSetting border;
    ModeSetting<WaterMarkModule.GlassMode> glass;
    ModeSetting<HudLook.Glint> glint;
    BooleanSetting showTitle;
    BooleanSetting titleStrip;
    BooleanSetting titleUnderline;
    ModeSetting<TitleAlign> titleAlign;
    ModeSetting<Font> font;
    BooleanSetting shadow;
    BooleanSetting numbers;
    ModeSetting<NumberColor> numberColor;
    ColorSetting customNumberColor;
    BooleanSetting allServers;
    BooleanSetting hideBlank;
    BooleanSetting hideAddress;
    TextSetting hideContaining;
    BooleanSetting animate;
    SliderSetting scale;
    SliderSetting padding;
    SliderSetting spacing;
    ModeSetting<Align> align;
    HudPosition position;
    ScoreboardRules rules;
    private final ScoreboardRenderer renderer = new ScoreboardRenderer();
    final HudLook hudLook = new HudLook();
    private final ScoreboardRenderer.Style style = new ScoreboardRenderer.Style();
    private long lastFrame;
    private boolean drewThisFrame;
    private Boolean hookIn;
    private boolean showingSample;
    private List<ScoreboardRenderer.Entry> sample;
    private float costMs = -1.0f;
    private float lastK = 1.0f;
    ScoreboardPreviewWidget lastPreview;

    public ScoreboardElement(UiModule module, MiniSection section) {
        super(module, section);
    }

    @Override
    public void addSettings() {
        final ScoreboardElement self = this;
        String top = this.section.getName();
        this.own(new Row("scoreboard.preview", "Preview", "The scoreboard as it looks in game; the buttons try its animations.", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new ScoreboardPreviewWidget(self);
            }
        }).keywords("scoreboard", "sidebar", "preview"), top);
        String st = "Style";
        this.kind = (ModeSetting)this.own(new ModeSetting<Kind>("scoreboard.style", "Style", "Vanilla's boxes, or the island's themed look.", Kind.class, Kind.THEMED).keywords("scoreboard", "sidebar", "themed"), st);
        BooleanSupplier themed = ScoreboardElement.is(this.kind, Kind.THEMED);
        this.background = (BooleanSetting)this.own(new BooleanSetting("scoreboard.background", "Background", "The panel behind the lines (off: text only).", true).keywords("scoreboard", "panel"), st);
        BooleanSupplier bgOn = ScoreboardElement.on(this.background);
        this.opacity = (SliderSetting)this.own(((SliderSetting)new SliderSetting("scoreboard.opacity", "Background Opacity", "How solid the background is (100%: as the style has it).", 0.1, 1.0, 1.0, 0.05).visibleWhen(bgOn)).keywords("scoreboard", "transparency"), st);
        this.look = (ModeSetting)this.own(new ModeSetting<HudLook.Mode>("scoreboard.look", "Look", "The island's own look, or the scoreboard's own corner radius, border and glass.", HudLook.Mode.class, HudLook.Mode.SAME).visibleWhen(ScoreboardElement.and(themed, bgOn)), st);
        BooleanSupplier custom = ScoreboardElement.and(ScoreboardElement.and(themed, bgOn), ScoreboardElement.is(this.look, HudLook.Mode.CUSTOM));
        this.radius = (SliderSetting)this.own(new SliderSetting("scoreboard.radius", "Corner Radius", "How round its corners are.", 0.0, 10.0, 4.0, 0.5).visibleWhen(custom), st);
        this.border = (BooleanSetting)this.own(new BooleanSetting("scoreboard.border", "Border", "A thin outline.", true).visibleWhen(custom), st);
        this.glass = (ModeSetting)this.own(new ModeSetting<WaterMarkModule.GlassMode>("scoreboard.glass", "Glass", "Frosted glass behind it (from the frame's one shared blur).", WaterMarkModule.GlassMode.class, WaterMarkModule.GlassMode.AUTO).visibleWhen(custom), st);
        this.glint = (ModeSetting)this.own(((ModeSetting)new ModeSetting<HudLook.Glint>("scoreboard.glint", "Glint", "The island's glint, in sync with it (Whole Segment: Together or Wave).", HudLook.Glint.class, HudLook.Glint.SAME).visibleWhen(ScoreboardElement.and(themed, bgOn))).keywords("shine", "sweep"), st);
        String ti = "Title";
        this.showTitle = this.own(new BooleanSetting("scoreboard.title", "Show Title", "The scoreboard's title above its lines.", true), ti);
        BooleanSupplier titleOn = ScoreboardElement.on(this.showTitle);
        this.titleStrip = (BooleanSetting)this.own(new BooleanSetting("scoreboard.titleStrip", "Header Strip", "The title on a strip of its own.", true).visibleWhen(ScoreboardElement.and(themed, titleOn)), ti);
        this.titleUnderline = (BooleanSetting)this.own(new BooleanSetting("scoreboard.titleUnderline", "Accent Underline", "A thin accent line under the title.", true).visibleWhen(ScoreboardElement.and(themed, titleOn)), ti);
        this.titleAlign = (ModeSetting)this.own(new ModeSetting<TitleAlign>("scoreboard.titleAlign", "Title Alignment", "Where the title sits.", TitleAlign.class, TitleAlign.CENTER).visibleWhen(ScoreboardElement.and(themed, titleOn)), ti);
        String tx = "Text";
        this.font = (ModeSetting)this.own(new ModeSetting<Font>("scoreboard.font", "Font", "Minecraft's font or the mod's.", Font.class, Font.MOD).keywords("mod font", "font"), tx);
        this.shadow = this.own(new BooleanSetting("scoreboard.shadow", "Text Shadow", "A drop shadow under the text.", false), tx);
        this.numbers = (BooleanSetting)this.own(new BooleanSetting("scoreboard.numbers", "Red Numbers", "The scores at the right.", true).keywords("scores", "numbers", "red numbers"), tx);
        BooleanSupplier numbersOn = ScoreboardElement.on(this.numbers);
        this.numberColor = (ModeSetting)this.own(new ModeSetting<NumberColor>("scoreboard.numberColor", "Number Color", "The numbers' color.", NumberColor.class, NumberColor.RED).visibleWhen(numbersOn), tx);
        this.customNumberColor = (ColorSetting)this.own(new ColorSetting("scoreboard.customNumberColor", "Custom Number Color", "The numbers' own color.", ColorSetting.Mode.STATIC, -43691, -43691, 1.0).skipSetAll().visibleWhen(ScoreboardElement.and(numbersOn, ScoreboardElement.is(this.numberColor, NumberColor.CUSTOM))), tx);
        String hl = "Hide Lines";
        this.own(new Row("scoreboard.lines", "Lines", "The scoreboard now: click a line's eye to hide it (or show it again).", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new ScoreboardLinesWidget(self);
            }
        }).keywords("hide lines", "hide", "lines", "eye", "rules"), hl);
        this.allServers = (BooleanSetting)this.own(new BooleanSetting("scoreboard.allServers", "Hide on All Servers", "Lines you hide from now on are hidden on every server (off: only on this server, for this scoreboard's title).", false).keywords("per server", "global"), hl);
        this.hideBlank = (BooleanSetting)this.own(new BooleanSetting("scoreboard.hideBlank", "Hide Blank Lines", "The empty spacer lines between groups.", false).keywords("spacer", "empty"), hl);
        this.hideAddress = (BooleanSetting)this.own(new BooleanSetting("scoreboard.hideAddress", "Hide Server Address", "The line that is only the server's address (www.server.net).", false).keywords("ip", "website", "domain"), hl);
        this.hideContaining = (TextSetting)this.own(new TextSetting("scoreboard.hideContaining", "Hide Lines Containing", "Any of these words or bits of text, separated by commas (case doesn't matter).", "", 120).keywords("filter", "contains"), hl);
        this.animate = (BooleanSetting)this.own(new BooleanSetting("scoreboard.animate", "Animations", "Numbers roll, changed text crossfades, lines slide in and out, the panel resizes smoothly.", true).keywords("animation", "roll"), "Animations");
        String la = "Layout";
        this.scale = (SliderSetting)this.own(new SliderSetting("scoreboard.scale", "Scale", "How big it is.", 0.5, 2.0, 1.0, 0.05).unit("\u00d7").keywords("size"), la);
        this.padding = (SliderSetting)this.own(new SliderSetting("scoreboard.padding", "Padding", "Room around the lines.", 0.0, 8.0, 3.0, 0.5).visibleWhen(themed), la);
        this.spacing = this.own(new SliderSetting("scoreboard.spacing", "Line Spacing", "Extra room between lines.", 0.0, 6.0, 0.0, 0.5), la);
        this.align = this.own(new ModeSetting<Align>("scoreboard.align", "Text Alignment", "Where the lines' text sits.", Align.class, Align.LEFT), la);
        this.position = this.own(new HudPosition("scoreboard.position", "Scoreboard Position"), la);
        this.rules = this.own(new ScoreboardRules("scoreboard.rules"), hl);
    }

    private static BooleanSupplier on(final BooleanSetting b) {
        return new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return b.get();
            }
        };
    }

    private static <E extends Enum<E>> BooleanSupplier is(final ModeSetting<E> m, final E value) {
        return new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return m.get() == value;
            }
        };
    }

    private static BooleanSupplier and(final BooleanSupplier a, final BooleanSupplier b) {
        return new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return a.getAsBoolean() && b.getAsBoolean();
            }
        };
    }

    boolean hookIn() {
        if (this.hookIn == null) {
            this.hookIn = UiHooks.installed("scoreboard", GuiIngame.class);
            if (!this.hookIn.booleanValue()) {
                FuriahsVisuals.LOG.warn("UI: the scoreboard hook is missing (another mod changed GuiIngame.renderScoreboard); the scoreboard stays vanilla");
            }
        }
        return this.hookIn;
    }

    @Override
    public String notice() {
        if (!this.hookIn()) {
            return "The scoreboard can't be restyled here: another mod changed how Minecraft draws it, so it stays vanilla.";
        }
        if (ScoreboardElement.labyModDraws()) {
            return "LabyMod's Scoreboard widget is on, so LabyMod draws the scoreboard and this one stays out of the way (two at once would overlap). To use this one, turn off the Scoreboard widget in LabyMod's widget editor.";
        }
        return null;
    }

    public static boolean labyModDraws() {
        return LabyCompat.scoreboardWidget();
    }

    boolean hidden(String scope, String text) {
        String n = ScoreboardRules.normalize(text);
        if (this.hideBlank.get() && n.isEmpty()) {
            return true;
        }
        if (this.hideAddress.get() && ScoreboardRules.isAddress(n)) {
            return true;
        }
        String words = this.hideContaining.get().trim();
        if (!words.isEmpty()) {
            String lower = n.toLowerCase(Locale.ROOT);
            for (String w : words.split(",")) {
                String t = w.trim().toLowerCase(Locale.ROOT);
                if (t.isEmpty() || !lower.contains(t)) continue;
                return true;
            }
        }
        return this.rules.hidden(scope, n);
    }

    boolean hiddenByQuickRule(String text) {
        String n = ScoreboardRules.normalize(text);
        if (this.hideBlank.get() && n.isEmpty()) {
            return true;
        }
        if (this.hideAddress.get() && ScoreboardRules.isAddress(n)) {
            return true;
        }
        String words = this.hideContaining.get().trim();
        if (!words.isEmpty()) {
            String lower = n.toLowerCase(Locale.ROOT);
            for (String w : words.split(",")) {
                String t = w.trim().toLowerCase(Locale.ROOT);
                if (t.isEmpty() || !lower.contains(t)) continue;
                return true;
            }
        }
        return false;
    }

    String scopeFor(String title) {
        return this.allServers.get() ? "*" : ScoreboardRules.scope(title);
    }

    static ScoreObjective currentObjective() {
        int slot;
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71441_e == null || mc.field_71439_g == null) {
            return null;
        }
        Scoreboard sb = mc.field_71441_e.func_96441_U();
        ScoreObjective objective = null;
        ScorePlayerTeam team = sb.func_96509_i(mc.field_71439_g.func_70005_c_());
        if (team != null && (slot = team.func_178775_l().func_175746_b()) >= 0) {
            objective = sb.func_96539_a(3 + slot);
        }
        return objective != null ? objective : sb.func_96539_a(1);
    }

    static List<String[]> linesOf(ScoreObjective objective) {
        Scoreboard scoreboard = objective.func_96682_a();
        Collection collection = scoreboard.func_96534_i(objective);
        ArrayList<Score> list = new ArrayList<Score>();
        for (Score s : collection) {
            if (s.func_96653_e() == null || s.func_96653_e().startsWith("#")) continue;
            list.add(s);
        }
        ArrayList<Score> shown = list;
        if (list.size() > 15) {
            int skip = Math.max(0, collection.size() - 15);
            shown = new ArrayList(list.subList(Math.min(skip, list.size()), list.size()));
        }
        ArrayList<String[]> out = new ArrayList<String[]>();
        for (int i = shown.size() - 1; i >= 0; --i) {
            Score s = (Score)shown.get(i);
            ScorePlayerTeam team = scoreboard.func_96509_i(s.func_96653_e());
            out.add(new String[]{ScorePlayerTeam.func_96667_a((Team)team, (String)s.func_96653_e()), Integer.toString(s.func_96652_c()), s.func_96653_e()});
        }
        return out;
    }

    ScoreboardRenderer.Style style(HudLook l) {
        ScoreboardRenderer.Style s = this.style;
        s.themed = this.kind.get() == Kind.THEMED;
        s.modFont = this.font.get() == Font.MOD;
        s.shadow = this.shadow.get();
        s.showTitle = this.showTitle.get();
        s.strip = this.titleStrip.get();
        s.underline = this.titleUnderline.get();
        s.titleCentered = this.titleAlign.get() == TitleAlign.CENTER;
        s.showScores = this.numbers.get();
        s.scoreColor = this.numberColor.get() == NumberColor.ACCENT ? l.colors.accent | 0xFF000000 : (this.numberColor.get() == NumberColor.CUSTOM ? this.customNumberColor.getColor(0.5f) | 0xFF000000 : -43691);
        s.pad = this.padding.getFloat();
        s.spacing = this.spacing.getFloat();
        s.scale = this.scale.getFloat();
        s.align = this.align.get().ordinal();
        s.animate = this.animate.get();
        s.bgOpacity = this.opacity.getFloat();
        return s;
    }

    HudLook updateLook(float px, float dt) {
        return this.updateLook(this.hudLook, px, dt);
    }

    HudLook updateLook(HudLook l, float px, float dt) {
        WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
        l.update(this.look.get(), true, wm.lookOpacity(), this.radius.getFloat(), this.border.get(), this.glass.get(), this.glint.get(), px, dt);
        l.background = this.background.get();
        if (!l.background) {
            l.glass = false;
            l.shadow = false;
        }
        return l;
    }

    float speed() {
        return this.animate.get() ? this.module.speed() : 0.0f;
    }

    @Override
    public boolean wantsGlass() {
        return this.kind.get() == Kind.THEMED && this.background.get() && this.hudLook.glass && this.renderer.visible();
    }

    @Override
    public void onRenderOverlay(float partialTicks) {
        this.drewThisFrame = false;
    }

    public boolean drawGame(ScoreObjective objective, ScaledResolution res) {
        if (!this.hookIn() || ScoreboardElement.labyModDraws()) {
            return false;
        }
        String title = objective.func_96678_d();
        String scope = ScoreboardRules.scope(title);
        ArrayList<ScoreboardRenderer.Entry> entries = new ArrayList<ScoreboardRenderer.Entry>();
        for (String[] line : ScoreboardElement.linesOf(objective)) {
            if (this.hidden(scope, line[0])) continue;
            entries.add(new ScoreboardRenderer.Entry(line[2], line[0], Integer.parseInt(line[1])));
        }
        this.draw(title, entries, res);
        this.drewThisFrame = true;
        return true;
    }

    @Override
    public boolean onOverlayElement(RenderGameOverlayEvent.ElementType type, float partialTicks) {
        if (type == RenderGameOverlayEvent.ElementType.CHAT && !this.drewThisFrame && this.hookIn() && !ScoreboardElement.labyModDraws()) {
            this.showingSample = HudEditor.isOpen();
            if (this.showingSample) {
                this.draw(SAMPLE_TITLE, this.sampleEntries(), new ScaledResolution(Minecraft.func_71410_x()));
            } else if (this.renderer.visible()) {
                this.draw(null, null, new ScaledResolution(Minecraft.func_71410_x()));
            }
        } else if (type == RenderGameOverlayEvent.ElementType.CHAT) {
            this.showingSample = false;
        }
        return false;
    }

    private List<ScoreboardRenderer.Entry> sampleEntries() {
        if (this.sample == null) {
            this.sample = new ArrayList<ScoreboardRenderer.Entry>();
            for (int i = 0; i < SAMPLE.length; ++i) {
                this.sample.add(new ScoreboardRenderer.Entry("\u0000sample" + i, SAMPLE[i][0], Integer.parseInt(SAMPLE[i][1])));
            }
        }
        return this.sample;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void draw(String title, List<ScoreboardRenderer.Entry> entries, ScaledResolution res) {
        long t0 = System.nanoTime();
        try {
            this.drawTimed(title, entries, res, ClientClock.nanos());
        }
        catch (Throwable throwable) {
            float ms = (float)(System.nanoTime() - t0) / 1000000.0f;
            this.costMs = this.costMs < 0.0f ? ms : this.costMs + (ms - this.costMs) * 0.05f;
            throw throwable;
        }
        float ms = (float)(System.nanoTime() - t0) / 1000000.0f;
        this.costMs = this.costMs < 0.0f ? ms : this.costMs + (ms - this.costMs) * 0.05f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawTimed(String title, List<ScoreboardRenderer.Entry> entries, ScaledResolution res, long now) {
        float dt = this.lastFrame == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastFrame) / 1.0E9f);
        this.lastFrame = now;
        float k = this.scale.getFloat();
        float sf = res.func_78325_e();
        float savedPx = Ui.px;
        float savedOffset = Ui.offsetY;
        boolean overItems = this.position.moved();
        if (overItems) {
            GlStateManager.func_179097_i();
        }
        GlStateManager.func_179094_E();
        GlStateManager.func_179152_a((float)k, (float)k, (float)1.0f);
        Ui.px = sf * k;
        Ui.offsetY = 0.0f;
        Ui.beginFrameQuick(HudGl.program());
        GlStateManager.func_179118_c();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
        GlStateManager.func_179098_w();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        try {
            HudLook l = this.updateLook(Ui.px, dt);
            ScoreboardRenderer.Style s = this.style(l);
            this.renderer.update(title == null ? "" : title, entries, dt, this.speed());
            this.renderer.avoid(HudEditor.dragging(this) ? null : FuriahsVisuals.instance.getWaterMark().islandBounds(), k);
            this.renderer.draw(s, l, (float)res.func_78326_a() / k, (float)res.func_78328_b() / k, this.position, k, this.opacityFor(s), dt, this.speed());
            this.lastK = k;
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.error("UI: the scoreboard failed to draw", (Throwable)e);
        }
        finally {
            Ui.endFrame();
            Ui.px = savedPx;
            Ui.offsetY = savedOffset;
            GlStateManager.func_179121_F();
            GlStateManager.func_179141_d();
            GlStateManager.func_179084_k();
            GlStateManager.func_179098_w();
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            if (overItems) {
                GlStateManager.func_179126_j();
            }
        }
    }

    float opacityFor(ScoreboardRenderer.Style s) {
        return 1.0f;
    }

    public float[] boundsGui() {
        if (!this.renderer.visible() || this.renderer.lastW <= 0.0f) {
            return null;
        }
        float k = this.lastK;
        return new float[]{this.renderer.lastX * k, this.renderer.lastY * k, this.renderer.lastW * k, this.renderer.lastH * k};
    }

    public void placeGui(float left, float top, float w, float h, float sw, float sh) {
        this.position.place(left, top, w, h, sw, sh);
    }

    public boolean showingSample() {
        return this.showingSample;
    }

    public SliderSetting scaleSetting() {
        return this.scale;
    }

    public HudPosition positionSetting() {
        return this.position;
    }

    public void resetPlace() {
        this.position.reset();
        this.scale.reset();
    }

    @Override
    public void onWorldChange() {
        this.renderer.clear();
    }

    @Override
    public void applyTheme() {
        this.kind.set(Kind.THEMED);
        this.font.set(Font.MOD);
    }

    public String stateForTest() {
        return "hook " + (this.hookIn() ? "in" : "MISSING") + ", drawn " + String.format("%.1f \u00d7 %.1f at %.1f, %.1f", Float.valueOf(this.renderer.lastW), Float.valueOf(this.renderer.lastH), Float.valueOf(this.renderer.lastX), Float.valueOf(this.renderer.lastY)) + ", cost " + (this.costMs < 0.0f ? "-" : String.format("%.3f ms", Float.valueOf(this.costMs))) + ", rules " + this.rules.toJson();
    }

    public void hideForTest(String title, String text, boolean hide) {
        this.rules.set(this.scopeFor(title), ScoreboardRules.normalize(text), hide);
    }

    public void previewTestForTest(int button) {
        if (this.lastPreview != null) {
            this.lastPreview.test(button);
        }
    }

    static final class Row
    extends WidgetSetting {
        private final Supplier<Widget> widget;

        Row(String id, String name, String description, Supplier<Widget> widget) {
            super(id, name, description);
            this.widget = widget;
        }

        @Override
        public Widget createWidget() {
            Widget w = this.widget.get();
            if (w instanceof RowWidget) {
                ((RowWidget)w).row = this;
            }
            return w;
        }
    }

    public static enum NumberColor implements Displayable
    {
        RED("Vanilla Red", "Red, like vanilla"),
        ACCENT("Accent", "The island's accent color"),
        CUSTOM("Custom", "A color of your own");

        private final String displayName;
        private final String description;

        private NumberColor(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    public static enum TitleAlign implements Displayable
    {
        CENTER("Centered", "The title in the middle, like vanilla"),
        LEFT("Left", "The title at the left edge");

        private final String displayName;
        private final String description;

        private TitleAlign(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    public static enum Align implements Displayable
    {
        LEFT("Left", "Lines start at the left edge"),
        CENTER("Center", "Lines centered"),
        RIGHT("Right", "Lines end before the numbers");

        private final String displayName;
        private final String description;

        private Align(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    public static enum Font implements Displayable
    {
        VANILLA("Vanilla", "Minecraft's font (your resource pack's)"),
        MOD("Mod Font", "The mod's font, crisp at every GUI scale");

        private final String displayName;
        private final String description;

        private Font(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    public static enum Kind implements Displayable
    {
        VANILLA("Vanilla", "Vanilla's dark boxes (with this tab's options)"),
        THEMED("Themed", "The island's look: background, border, corner radius, shadow, glass and glint");

        private final String displayName;
        private final String description;

        private Kind(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }
}

