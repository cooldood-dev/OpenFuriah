/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiPlayerTabOverlay
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.client.network.NetworkPlayerInfo
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EnumPlayerModelParts
 *  net.minecraft.scoreboard.IScoreObjectiveCriteria$EnumRenderType
 *  net.minecraft.scoreboard.ScoreObjective
 *  net.minecraft.scoreboard.ScorePlayerTeam
 *  net.minecraft.scoreboard.Scoreboard
 *  net.minecraft.util.IChatComponent
 *  net.minecraft.world.WorldSettings$GameType
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$ElementType
 *  net.minecraftforge.fml.relauncher.ReflectionHelper
 */
package com.furiah.visuals.module.ui.tab;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.hud.CostMeter;
import com.furiah.visuals.hud.HudGl;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.module.MiniSection;
import com.furiah.visuals.module.ui.LabyCompat;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.module.ui.UiElement;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardElement;
import com.furiah.visuals.module.ui.tab.TabPreviewWidget;
import com.furiah.visuals.module.ui.tab.TabRenderer;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.WidgetSetting;
import com.mojang.authlib.GameProfile;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.WorldSettings;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

public final class TabElement
extends UiElement {
    static final Comparator<NetworkPlayerInfo> ORDER = new Comparator<NetworkPlayerInfo>(){

        @Override
        public int compare(NetworkPlayerInfo a, NetworkPlayerInfo b) {
            boolean sb;
            boolean sa = a.func_178848_b() == WorldSettings.GameType.SPECTATOR;
            boolean bl = sb = b.func_178848_b() == WorldSettings.GameType.SPECTATOR;
            if (sa != sb) {
                return sa ? 1 : -1;
            }
            ScorePlayerTeam ta = a.func_178850_i();
            ScorePlayerTeam tb = b.func_178850_i();
            int c = (ta != null ? ta.func_96661_b() : "").compareTo(tb != null ? tb.func_96661_b() : "");
            return c != 0 ? c : a.func_178845_a().getName().compareTo(b.func_178845_a().getName());
        }
    };
    ModeSetting<ScoreboardElement.Kind> kind;
    BooleanSetting background;
    SliderSetting opacity;
    ModeSetting<HudLook.Mode> look;
    SliderSetting radius;
    BooleanSetting border;
    ModeSetting<WaterMarkModule.GlassMode> glass;
    ModeSetting<HudLook.Glint> glint;
    ModeSetting<ScoreboardElement.Font> font;
    BooleanSetting shadow;
    BooleanSetting scores;
    BooleanSetting headerFooter;
    ModeSetting<Heads> heads;
    ModeSetting<HeadShape> headShape;
    BooleanSetting hat;
    ModeSetting<Ping> ping;
    BooleanSetting alternate;
    BooleanSetting highlightMe;
    BooleanSetting animate;
    private final TabRenderer renderer = new TabRenderer();
    final HudLook hudLook = new HudLook();
    private final TabRenderer.Style style = new TabRenderer.Style();
    private long lastFrame;
    private boolean drewThisFrame;
    private static Field headerField;
    private static Field footerField;
    private static boolean lookedUp;
    private TabRenderer.Frame current;
    private long readAt;
    private int readPlayers;
    private int readWidth;
    private final CostMeter gatherCost = new CostMeter();
    private final CostMeter cost = new CostMeter();
    TabPreviewWidget lastPreview;

    public TabElement(UiModule module, MiniSection section) {
        super(module, section);
    }

    @Override
    public void addSettings() {
        final TabElement self = this;
        String top = this.section.getName();
        this.own(new Row("tab.preview", "Preview", "The player list as it looks in game; the buttons try its animations.", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new TabPreviewWidget(self);
            }
        }).keywords("tab", "player list", "tablist", "preview"), top);
        String st = "Style";
        this.kind = (ModeSetting)this.own(new ModeSetting<ScoreboardElement.Kind>("tab.style", "Style", "Vanilla's boxes, or the island's themed look.", ScoreboardElement.Kind.class, ScoreboardElement.Kind.THEMED).keywords("tab", "player list", "themed"), st);
        BooleanSupplier themed = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return TabElement.this.kind.get() == ScoreboardElement.Kind.THEMED;
            }
        };
        this.background = this.own(new BooleanSetting("tab.background", "Background", "The panels behind the list (off: text only).", true), st);
        BooleanSupplier bgOn = TabElement.on(this.background);
        this.opacity = (SliderSetting)this.own(new SliderSetting("tab.opacity", "Background Opacity", "How solid the background is (100%: as the style has it).", 0.1, 1.0, 1.0, 0.05).visibleWhen(bgOn), st);
        this.look = (ModeSetting)this.own(new ModeSetting<HudLook.Mode>("tab.look", "Look", "The island's own look, or the list's own corner radius, border and glass.", HudLook.Mode.class, HudLook.Mode.SAME).visibleWhen(TabElement.and(themed, bgOn)), st);
        BooleanSupplier custom = TabElement.and(TabElement.and(themed, bgOn), new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return TabElement.this.look.get() == HudLook.Mode.CUSTOM;
            }
        });
        this.radius = (SliderSetting)this.own(new SliderSetting("tab.radius", "Corner Radius", "How round its corners are.", 0.0, 10.0, 4.0, 0.5).visibleWhen(custom), st);
        this.border = (BooleanSetting)this.own(new BooleanSetting("tab.border", "Border", "A thin outline.", true).visibleWhen(custom), st);
        this.glass = (ModeSetting)this.own(new ModeSetting<WaterMarkModule.GlassMode>("tab.glass", "Glass", "Frosted glass behind it (from the frame's one shared blur).", WaterMarkModule.GlassMode.class, WaterMarkModule.GlassMode.AUTO).visibleWhen(custom), st);
        this.glint = (ModeSetting)this.own(((ModeSetting)new ModeSetting<HudLook.Glint>("tab.glint", "Glint", "The island's glint, in sync with it.", HudLook.Glint.class, HudLook.Glint.SAME).visibleWhen(TabElement.and(themed, bgOn))).keywords("shine"), st);
        String tx = "Text";
        this.font = (ModeSetting)this.own(new ModeSetting<ScoreboardElement.Font>("tab.font", "Font", "Minecraft's font or the mod's.", ScoreboardElement.Font.class, ScoreboardElement.Font.MOD).keywords("mod font"), tx);
        this.shadow = this.own(new BooleanSetting("tab.shadow", "Text Shadow", "A drop shadow under the names (vanilla has one).", true), tx);
        this.scores = (BooleanSetting)this.own(new BooleanSetting("tab.scores", "Scores", "The list's numbers or hearts (a server's tab-list objective).", true).keywords("hearts", "health", "numbers"), tx);
        this.headerFooter = (BooleanSetting)this.own(new BooleanSetting("tab.headerFooter", "Header and Footer", "The server's text above and below the list (Themed: strips of their own).", true).keywords("header", "footer"), tx);
        String he = "Player Heads";
        this.heads = (ModeSetting)this.own(new ModeSetting<Heads>("tab.heads", "Player Heads", "Faces before the names.", Heads.class, Heads.AUTO).keywords("faces", "skins", "player heads"), he);
        BooleanSupplier headsOn = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return TabElement.this.heads.get() != Heads.OFF;
            }
        };
        this.headShape = (ModeSetting)this.own(new ModeSetting<HeadShape>("tab.headShape", "Head Corners", "Square or rounded.", HeadShape.class, HeadShape.ROUNDED).visibleWhen(headsOn), he);
        this.hat = (BooleanSetting)this.own(new BooleanSetting("tab.hat", "Hat Layer", "The skin's hat layer over the face.", true).visibleWhen(headsOn), he);
        this.ping = (ModeSetting)this.own(new ModeSetting<Ping>("tab.ping", "Ping", "How each player's ping shows.", Ping.class, Ping.BARS).keywords("latency", "ms", "connection"), "Ping");
        String ro = "Rows";
        this.alternate = (BooleanSetting)this.own(new BooleanSetting("tab.alternate", "Alternating Shading", "Every other row a little lighter.", true).visibleWhen(themed), ro);
        this.highlightMe = (BooleanSetting)this.own(((BooleanSetting)new BooleanSetting("tab.highlightMe", "Highlight Me", "Your own row with an accent bar.", true).visibleWhen(themed)).keywords("my row", "own row"), ro);
        this.animate = (BooleanSetting)this.own(new BooleanSetting("tab.animate", "Animations", "Opening and closing, joins and leaves, ping and score changes.", true).keywords("animation", "open", "close"), "Animations");
    }

    private static BooleanSupplier on(final BooleanSetting b) {
        return new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return b.get();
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

    TabRenderer.Frame gather(Minecraft mc, float screenW) {
        TabRenderer.Frame f = new TabRenderer.Frame();
        ArrayList infos = new ArrayList(mc.field_71439_g.field_71174_a.func_175106_d());
        Collections.sort(infos, ORDER);
        Scoreboard sb = mc.field_71441_e.func_96441_U();
        ScoreObjective obj = sb.func_96539_a(0);
        f.scores = obj == null ? 0 : (obj.func_178766_e() == IScoreObjectiveCriteria.EnumRenderType.HEARTS ? 2 : 1);
        boolean online = mc.func_71387_A() || mc.func_147114_u().func_147298_b().func_179292_f();
        f.heads = this.heads.get() == Heads.ALWAYS || this.heads.get() == Heads.AUTO && online;
        GuiPlayerTabOverlay tab = mc.field_71456_v.func_175181_h();
        HashMap<UUID, EntityPlayer> loaded = new HashMap<UUID, EntityPlayer>();
        for (EntityPlayer p : mc.field_71441_e.field_73010_i) {
            loaded.put(p.func_110124_au(), p);
        }
        for (NetworkPlayerInfo info : infos) {
            GameProfile gp = info.func_178845_a();
            TabRenderer.Entry e = new TabRenderer.Entry(gp.getId() == null ? gp.getName() : gp.getId().toString());
            e.name = tab.func_175243_a(info);
            e.skin = info.func_178837_g();
            e.ping = info.func_178853_c();
            e.spectator = info.func_178848_b() == WorldSettings.GameType.SPECTATOR;
            e.score = obj != null ? sb.func_96529_a(gp.getName(), obj).func_96652_c() : 0;
            EntityPlayer p = gp.getId() == null ? null : (EntityPlayer)loaded.get(gp.getId());
            e.hat = p == null || p.func_175148_a(EnumPlayerModelParts.HAT);
            e.upsideDown = p != null && p.func_175148_a(EnumPlayerModelParts.CAPE) && ("Dinnerbone".equals(gp.getName()) || "Grumm".equals(gp.getName()));
            e.me = gp.getId() != null && gp.getId().equals(mc.field_71439_g.func_110124_au());
            f.entries.add(e);
        }
        f.header = TabElement.lines(mc, TabElement.field(tab, true), screenW);
        f.footer = TabElement.lines(mc, TabElement.field(tab, false), screenW);
        return f;
    }

    private static IChatComponent field(GuiPlayerTabOverlay tab, boolean header) {
        Field f;
        if (!lookedUp) {
            lookedUp = true;
            try {
                headerField = ReflectionHelper.findField(GuiPlayerTabOverlay.class, (String[])new String[]{"header", "field_175256_i"});
                footerField = ReflectionHelper.findField(GuiPlayerTabOverlay.class, (String[])new String[]{"footer", "field_175255_h"});
            }
            catch (RuntimeException e) {
                FuriahsVisuals.LOG.warn("UI: the tab list's header and footer can't be read here", (Throwable)e);
            }
        }
        Field field = f = header ? headerField : footerField;
        if (f == null) {
            return null;
        }
        try {
            return (IChatComponent)f.get(tab);
        }
        catch (IllegalAccessException | RuntimeException e) {
            return null;
        }
    }

    private static List<String> lines(Minecraft mc, IChatComponent c, float screenW) {
        if (c == null) {
            return null;
        }
        return mc.field_71466_p.func_78271_c(c.func_150254_d(), Math.max(50, (int)screenW - 50));
    }

    TabRenderer.Style style(HudLook l) {
        TabRenderer.Style s = this.style;
        s.themed = this.kind.get() == ScoreboardElement.Kind.THEMED;
        s.modFont = this.font.get() == ScoreboardElement.Font.MOD;
        s.shadow = this.shadow.get();
        s.roundedHeads = this.headShape.get() == HeadShape.ROUNDED;
        s.hat = this.hat.get();
        s.alternate = this.alternate.get();
        s.highlightMe = this.highlightMe.get();
        s.headerFooter = this.headerFooter.get();
        s.showScores = this.scores.get();
        s.ping = this.ping.get().ordinal();
        s.bgOpacity = this.opacity.getFloat();
        s.names = this.module.nametag() != null && this.module.nametag().colorsTabAndChat() ? this.module.nametag() : null;
        return s;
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
        return this.kind.get() == ScoreboardElement.Kind.THEMED && this.background.get() && this.hudLook.glass && this.renderer.visible();
    }

    @Override
    public void onRenderOverlay(float partialTicks) {
        this.drewThisFrame = false;
    }

    private static boolean labyModDraws() {
        return LabyCompat.customTabList();
    }

    @Override
    public String notice() {
        if (TabElement.labyModDraws()) {
            return "LabyMod's own tab list is on, so LabyMod draws the player list and this one stays out of the way (two at once would overlap). To use this one, turn off Tab List in LabyMod's settings (Multiplayer).";
        }
        return null;
    }

    @Override
    public boolean onOverlayElement(RenderGameOverlayEvent.ElementType type, float partialTicks) {
        if (type != RenderGameOverlayEvent.ElementType.PLAYER_LIST) {
            return false;
        }
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71439_g == null || mc.field_71441_e == null || TabElement.labyModDraws()) {
            return false;
        }
        ScaledResolution res = new ScaledResolution(mc);
        long t0 = System.nanoTime();
        long now = ClientClock.nanos();
        int players = mc.field_71439_g.field_71174_a.func_175106_d().size();
        if (this.current == null || now - this.readAt > 100000000L || players != this.readPlayers || res.func_78326_a() != this.readWidth) {
            this.current = this.gather(mc, res.func_78326_a());
            this.readAt = now;
            this.readPlayers = players;
            this.readWidth = res.func_78326_a();
        }
        this.gatherCost.add(System.nanoTime() - t0);
        this.draw(this.current, res);
        this.drewThisFrame = true;
        return true;
    }

    @Override
    public void onRenderHud(float partialTicks) {
        if (!this.drewThisFrame && this.renderer.visible() && !TabElement.labyModDraws()) {
            this.draw(null, new ScaledResolution(Minecraft.func_71410_x()));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void draw(TabRenderer.Frame frame, ScaledResolution res) {
        long t0 = System.nanoTime();
        long now = ClientClock.nanos();
        float dt = this.lastFrame == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastFrame) / 1.0E9f);
        this.lastFrame = now;
        float savedPx = Ui.px;
        float savedOffset = Ui.offsetY;
        Ui.px = res.func_78325_e();
        Ui.offsetY = 0.0f;
        Ui.beginFrameQuick(HudGl.program());
        GlStateManager.func_179118_c();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
        GlStateManager.func_179098_w();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        try {
            HudLook l = this.updateLook(this.hudLook, Ui.px, dt);
            float speed = this.speed();
            this.renderer.update(frame, dt, speed);
            this.renderer.draw(this.style(l), l, res.func_78326_a(), 1.0f, dt, speed);
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.error("UI: the player list failed to draw", (Throwable)e);
        }
        finally {
            Ui.endFrame();
            Ui.px = savedPx;
            Ui.offsetY = savedOffset;
            GlStateManager.func_179141_d();
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
            GlStateManager.func_179098_w();
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            this.cost.add(System.nanoTime() - t0);
        }
    }

    @Override
    public void onWorldChange() {
        this.renderer.clear();
        this.current = null;
    }

    @Override
    public void applyTheme() {
        this.kind.set(ScoreboardElement.Kind.THEMED);
        this.font.set(ScoreboardElement.Font.MOD);
    }

    public void previewTestForTest(int button) {
        if (this.lastPreview != null) {
            this.lastPreview.test(button);
        }
    }

    public String stateForTest() {
        String s = String.format("open %.2f, drawn %.1f \u00d7 %.1f at %.1f, %.1f, cost %s (reading the list: %s)", Float.valueOf(this.renderer.openAmount()), Float.valueOf(this.renderer.lastW), Float.valueOf(this.renderer.lastH), Float.valueOf(this.renderer.lastX), Float.valueOf(this.renderer.lastY), this.cost.describe(), this.gatherCost.describe());
        this.cost.reset();
        this.gatherCost.reset();
        return s;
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

    public static enum Ping implements Displayable
    {
        BARS("Vanilla Bars", "Signal bars (the resource pack's with the Vanilla style)"),
        NUMBER("Number", "The ping in ms: green below 80, yellow below 150, orange below 250, red above"),
        BOTH("Bars + Number", "Both"),
        HIDDEN("Hidden", "No ping");

        private final String displayName;
        private final String description;

        private Ping(String displayName, String description) {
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

    public static enum HeadShape implements Displayable
    {
        SQUARE("Square", "Square, like vanilla"),
        ROUNDED("Rounded", "Softly rounded corners");

        private final String displayName;
        private final String description;

        private HeadShape(String displayName, String description) {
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

    public static enum Heads implements Displayable
    {
        AUTO("Auto", "As vanilla: heads only on online-mode servers"),
        ALWAYS("Always", "Heads everywhere (players without a skin get Steve's or Alex's)"),
        OFF("Off", "No heads");

        private final String displayName;
        private final String description;

        private Heads(String displayName, String description) {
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

