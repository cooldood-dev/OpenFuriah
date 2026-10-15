/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.gui.GuiChat
 *  net.minecraft.client.gui.GuiNewChat
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.gui.GuiTextField
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.client.renderer.entity.Render
 *  net.minecraft.client.renderer.entity.RendererLivingEntity
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.scoreboard.ScoreObjective
 *  net.minecraft.util.IChatComponent
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$ElementType
 */
package com.furiah.visuals.module.ui;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuNav;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.hud.CostMeter;
import com.furiah.visuals.hud.HudGlint;
import com.furiah.visuals.module.MiniSection;
import com.furiah.visuals.module.MiniSections;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.ui.LookPreviewWidget;
import com.furiah.visuals.module.ui.MoveHudScreen;
import com.furiah.visuals.module.ui.QuickButtonsWidget;
import com.furiah.visuals.module.ui.UiElement;
import com.furiah.visuals.module.ui.UiRow;
import com.furiah.visuals.module.ui.chat.ChatElement;
import com.furiah.visuals.module.ui.crosshair.CrosshairElement;
import com.furiah.visuals.module.ui.itemhud.ItemHudElement;
import com.furiah.visuals.module.ui.nametag.NametagElement;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardElement;
import com.furiah.visuals.module.ui.tab.TabElement;
import com.furiah.visuals.module.watermark.IslandGlass;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

public final class UiModule
extends Module {
    private final MiniSections tabs = new MiniSections(this);
    private final List<MiniSection> sections = new ArrayList<MiniSection>();
    private final List<UiElement> elements = new ArrayList<UiElement>();
    private final CrosshairElement crosshairElement;
    private final ScoreboardElement scoreboardElement;
    private final TabElement tabElement;
    private final ChatElement chatElement;
    private final NametagElement nametagElement;
    private final ItemHudElement itemHudElement;
    private final MiniSection lookTab;
    private final List<Module.HeaderAction> headerActions = new ArrayList<Module.HeaderAction>();
    final BooleanSetting animations;
    final SliderSetting animationSpeed;
    final ModeSetting<GlintSync> glintSync;
    private long chatSpanStart;
    private final CostMeter chatSpan = new CostMeter();
    private long vanillaListStart;
    private final CostMeter vanillaList = new CostMeter();
    private boolean scoreboardFailed;
    private boolean chatFailed;
    private boolean nametagFailed;
    private boolean itemNameFailed;

    public UiModule() {
        super("ui", "UI", "Restyles Minecraft's own HUD: crosshair, scoreboard, tab list, chat, nametags and the hotbar.", true);
        MiniSection crosshair = this.section("crosshair", "Crosshair", IslandIcons.Icon.CROSSHAIR);
        MiniSection scoreboard = this.section("scoreboard", "Scoreboard", IslandIcons.Icon.SCOREBOARD);
        MiniSection tab = this.section("tab", "Tab", IslandIcons.Icon.TABLIST);
        MiniSection chat = this.section("chat", "Chat", IslandIcons.Icon.CHAT);
        MiniSection nametag = this.section("nametag", "Nametag", IslandIcons.Icon.NAMETAG);
        MiniSection itemHud = this.section("itemhud", "Item HUD", IslandIcons.Icon.HOTBAR);
        this.lookTab = this.tabs.add("look", "Shared look", IslandIcons.Icon.GEAR, true);
        final UiModule self = this;
        Supplier<Widget> quickButtons = new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new QuickButtonsWidget(self);
            }
        };
        this.add(((UiRow)new UiRow("tabs", "Mini Sections", "Crosshair \u00b7 Scoreboard \u00b7 Tab \u00b7 Chat \u00b7 Nametag \u00b7 Item HUD \u00b7 Shared look", quickButtons).keywords("tabs", "mini sections")).nested());
        this.add(((UiRow)new UiRow("quick", "Quick Buttons", "Apply mod theme to all \u00b7 Back to vanilla \u00b7 Move HUD", quickButtons).keywords("apply mod theme to all", "back to vanilla", "reset", "theme everything", "move hud", "hud editor", "layout", "position", "drag", "place")).nested());
        this.headerActions.add(new Module.HeaderAction("Apply mod theme to all", IslandIcons.Icon.STAR, "Turns every mini section on, in the mod's themed style (the island's look)", true, new Runnable(){

            @Override
            public void run() {
                self.applyThemeToAll();
            }
        }));
        this.headerActions.add(new Module.HeaderAction("Back to vanilla", IslandIcons.Icon.BACK, "Turns every mini section off: the game looks exactly as vanilla (your settings stay)", false, new Runnable(){

            @Override
            public void run() {
                self.backToVanilla();
            }
        }));
        this.crosshairElement = new CrosshairElement(this, crosshair);
        this.elements.add(this.crosshairElement);
        this.scoreboardElement = new ScoreboardElement(this, scoreboard);
        this.elements.add(this.scoreboardElement);
        this.tabElement = new TabElement(this, tab);
        this.elements.add(this.tabElement);
        this.chatElement = new ChatElement(this, chat);
        this.elements.add(this.chatElement);
        this.nametagElement = new NametagElement(this, nametag);
        this.elements.add(this.nametagElement);
        this.itemHudElement = new ItemHudElement(this, itemHud);
        this.elements.add(this.itemHudElement);
        for (UiElement e : this.elements) {
            MiniSection s = e.section;
            this.tabs.attachSwitch(s, (BooleanSetting)this.addOwned(s, new BooleanSetting(s.getId() + ".enabled", "Enabled", "Restyles " + s.getName() + ". Off: it looks and works exactly as vanilla.", false).group(s.getName())));
            e.addSettings();
        }
        this.animations = (BooleanSetting)this.addOwned(this.lookTab, ((BooleanSetting)new BooleanSetting("animations", "UI Animations", "Smooth springs for every element of the segment; off, changes show at once.", true).group("Whole Segment")).keywords("animation", "motion", "smooth"));
        this.animationSpeed = (SliderSetting)this.addOwned(this.lookTab, ((SliderSetting)new SliderSetting("animationSpeed", "Animation Speed", "How fast the segment's animations play.", 0.5, 2.0, 1.0, 0.05).unit("\u00d7").group("Whole Segment")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return UiModule.this.animations.get();
            }
        }));
        this.glintSync = (ModeSetting)this.addOwned(this.lookTab, ((ModeSetting)new ModeSetting<GlintSync>("glintSync", "Glint Sync", "How the themed elements' glint (the island's glint settings) lines up: all at once, or one wave across the screen.", GlintSync.class, GlintSync.TOGETHER).group("Whole Segment")).keywords("shine", "sweep", "wave", "together"));
        this.addOwned(this.lookTab, ((UiRow)new UiRow("lookPreview", "Look", "The shared themed look, Same as WaterMark: the island's panel, glass and glint, and the mod font.", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new LookPreviewWidget(self);
            }
        }).group("Whole Segment")).keywords("preview", "theme", "font", "same as watermark", "glass", "shared look"));
    }

    private MiniSection section(String id, String name, IslandIcons.Icon icon) {
        MiniSection s = this.tabs.add(id, name, icon);
        this.sections.add(s);
        return s;
    }

    public <S extends Setting> S addOwned(MiniSection s, S setting) {
        return this.add(setting.ownedBy(s));
    }

    @Override
    public MiniSections getTabs() {
        return this.tabs;
    }

    @Override
    public List<Module.HeaderAction> headerActions() {
        return this.headerActions;
    }

    List<MiniSection> sections() {
        return Collections.unmodifiableList(this.sections);
    }

    MiniSection current() {
        return this.tabs.current();
    }

    void applyThemeToAll() {
        for (UiElement e : this.elements) {
            e.applyTheme();
            e.section.getSwitch().set(true);
        }
        if (!this.isEnabled()) {
            this.setEnabled(true);
        }
        ModSounds.gui(Sfx.SUCCESS);
    }

    public void openMoveHud() {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71441_e == null) {
            return;
        }
        GuiScreen current = mc.field_71462_r;
        boolean fromMenu = current instanceof FuriahScreen;
        GuiScreen menuParent = fromMenu ? ((FuriahScreen)current).parentScreen() : null;
        mc.func_147108_a((GuiScreen)new MoveHudScreen(this, fromMenu, menuParent));
    }

    void backToVanilla() {
        for (UiElement e : this.elements) {
            e.section.getSwitch().set(false);
        }
        ModSounds.gui(Sfx.TOGGLE_OFF);
    }

    @Override
    public String summary() {
        return this.onCount() + " of " + this.sections.size() + " restyled";
    }

    @Override
    public boolean hasMoveHud() {
        return true;
    }

    int onCount() {
        return this.tabs.onCount()[0];
    }

    public float speed() {
        return this.animations.get() ? this.animationSpeed.getFloat() : 0.0f;
    }

    @Override
    public void onRenderOverlay(float partialTicks) {
        HudGlint.sync = this.glintSync.get() == GlintSync.WAVE ? HudGlint.Sync.WAVE : HudGlint.Sync.TOGETHER;
        boolean glass = false;
        for (UiElement e : this.elements) {
            if (!e.on() || !e.wantsGlass()) continue;
            glass = true;
            break;
        }
        if (glass) {
            IslandGlass.captureScreen();
        }
        for (UiElement e : this.elements) {
            if (!e.on()) continue;
            e.onRenderOverlay(partialTicks);
        }
    }

    @Override
    public boolean onOverlayElement(RenderGameOverlayEvent.ElementType type, float partialTicks) {
        for (UiElement e : this.elements) {
            if (!e.on() || !e.onOverlayElement(type, partialTicks)) continue;
            return true;
        }
        if (type == RenderGameOverlayEvent.ElementType.PLAYER_LIST) {
            this.vanillaListStart = System.nanoTime();
        } else if (type == RenderGameOverlayEvent.ElementType.CHAT) {
            this.chatSpanStart = System.nanoTime();
        }
        return false;
    }

    public String chatCostForTest() {
        String s = this.chatSpan.describe();
        this.chatSpan.reset();
        return s;
    }

    public String vanillaListCostForTest() {
        String s = this.vanillaList.describe();
        this.vanillaList.reset();
        return s;
    }

    @Override
    public void onOverlayElementPost(RenderGameOverlayEvent.ElementType type, float partialTicks) {
        if (type == RenderGameOverlayEvent.ElementType.PLAYER_LIST && this.vanillaListStart != 0L) {
            this.vanillaList.add(System.nanoTime() - this.vanillaListStart);
            this.vanillaListStart = 0L;
        } else if (type == RenderGameOverlayEvent.ElementType.CHAT && this.chatSpanStart != 0L) {
            this.chatSpan.add(System.nanoTime() - this.chatSpanStart);
            this.chatSpanStart = 0L;
        }
        for (UiElement e : this.elements) {
            if (!e.on()) continue;
            e.onOverlayElementPost(type, partialTicks);
        }
    }

    @Override
    public void onAttack(EntityPlayer attacker, Entity target) {
        for (UiElement e : this.elements) {
            if (!e.on()) continue;
            e.onAttack(attacker, target);
        }
    }

    @Override
    public void onRenderHud(float partialTicks) {
        for (UiElement e : this.elements) {
            if (!e.on()) continue;
            e.onRenderHud(partialTicks);
        }
    }

    @Override
    public void onTick() {
        for (UiElement e : this.elements) {
            if (!e.on()) continue;
            e.onTick();
        }
    }

    @Override
    public void onWorldChange() {
        for (UiElement e : this.elements) {
            e.onWorldChange();
        }
    }

    @Override
    public void onClientTick() {
        for (UiElement e : this.elements) {
            e.onClientTick();
        }
    }

    @Override
    public boolean afterLoad(JsonObject json) {
        boolean reshaped = false;
        for (UiElement e : this.elements) {
            e.afterLoad();
            reshaped |= e.reshapedOnLoad();
        }
        return reshaped;
    }

    @Override
    protected void onDisable() {
        HudGlint.sync = HudGlint.Sync.TOGETHER;
    }

    @Override
    public String getLoadWarning() {
        StringBuilder sb = null;
        for (UiElement e : this.elements) {
            String w = e.loadWarning();
            if (w == null) continue;
            sb = sb == null ? new StringBuilder(w) : sb.append(' ').append(w);
        }
        return sb == null ? null : sb.toString();
    }

    @Override
    public int getAccentColor(double time) {
        return FuriahsVisuals.instance.getWaterMark().lookAccent(time);
    }

    public void nextCrosshairProfile() {
        this.crosshairElement.nextProfile();
    }

    boolean scoreboardHook(ScoreObjective objective, ScaledResolution res) {
        if (!this.isEnabled() || !this.scoreboardElement.on() || this.scoreboardFailed) {
            return false;
        }
        try {
            return this.scoreboardElement.drawGame(objective, res);
        }
        catch (LinkageError | RuntimeException e) {
            FuriahsVisuals.LOG.error("UI: the scoreboard failed; it is vanilla until the game restarts", e);
            this.scoreboardFailed = true;
            return false;
        }
    }

    private boolean chatLive() {
        return this.isEnabled() && !this.chatFailed && this.chatElement.active();
    }

    private void chatFailed(String what, Throwable e) {
        FuriahsVisuals.LOG.error("UI: the chat failed ({}); it is vanilla until the game restarts", new Object[]{what, e});
        this.chatFailed = true;
        this.chatElement.fail();
    }

    boolean chatDrawHook(GuiNewChat chat, int updateCounter) {
        if (!this.chatLive()) {
            return false;
        }
        try {
            return this.chatElement.draw(chat, updateCounter);
        }
        catch (LinkageError | RuntimeException e) {
            this.chatFailed("drawing", e);
            return false;
        }
    }

    boolean chatAnswersHits() {
        return this.chatLive() && this.chatElement.answersHits();
    }

    IChatComponent chatHitHook(GuiNewChat chat, int mouseX, int mouseY) {
        try {
            return this.chatElement.hit(chat, mouseX, mouseY);
        }
        catch (LinkageError | RuntimeException e) {
            this.chatFailed("finding what is under the mouse", e);
            return null;
        }
    }

    void chatScrollHook(int amount, boolean reset) {
        if (!this.chatLive()) {
            return;
        }
        try {
            if (reset) {
                this.chatElement.resetScroll();
            } else {
                this.chatElement.scroll(amount);
            }
        }
        catch (LinkageError | RuntimeException e) {
            this.chatFailed("scrolling", e);
        }
    }

    GuiTextField chatInitHook(GuiChat screen, GuiTextField field, int width, int height) {
        if (!this.chatLive()) {
            return null;
        }
        try {
            return this.chatElement.initInput(screen, field, width, height);
        }
        catch (LinkageError | RuntimeException e) {
            this.chatFailed("putting the typing bar in the chat box", e);
            return null;
        }
    }

    GuiTextField chatInputHook(GuiChat screen, GuiTextField field, int width, int height, List<GuiButton> buttons) {
        if (!this.chatLive()) {
            return null;
        }
        try {
            return this.chatElement.inputStart(screen, field, width, height, buttons);
        }
        catch (LinkageError | RuntimeException e) {
            this.chatFailed("drawing the typing bar", e);
            return null;
        }
    }

    int chatInputBackgroundHook(GuiChat screen, GuiTextField field, int color) {
        if (!this.chatLive()) {
            return color;
        }
        try {
            return this.chatElement.inputBackground(screen, field, color);
        }
        catch (LinkageError | RuntimeException e) {
            this.chatFailed("drawing the input line", e);
            return color;
        }
    }

    void chatTextHook(GuiChat screen, GuiTextField field, boolean before) {
        if (!this.chatLive()) {
            if (!before) {
                this.chatElement.abortInput();
            }
            return;
        }
        try {
            this.chatElement.inputText(screen, field, before);
        }
        catch (LinkageError | RuntimeException e) {
            this.chatFailed("drawing the caret", e);
        }
    }

    @Override
    public boolean onScreenMouse(GuiScreen screen) {
        if (!this.chatLive()) {
            return false;
        }
        try {
            return this.chatElement.screenMouse(screen);
        }
        catch (LinkageError | RuntimeException e) {
            this.chatFailed("the scrollbar", e);
            return false;
        }
    }

    public ChatElement chat() {
        return this.chatElement;
    }

    private boolean nametagLive() {
        return this.isEnabled() && !this.nametagFailed && this.nametagElement.active();
    }

    private void nametagFailed(Throwable e) {
        FuriahsVisuals.LOG.error("UI: nametags failed; they are vanilla until the game restarts", e);
        this.nametagFailed = true;
        this.nametagElement.fail();
    }

    boolean nametagHook(Render<?> render, Entity entity, String str, double x, double y, double z, int maxDistance) {
        if (!this.nametagLive()) {
            return false;
        }
        try {
            return this.nametagElement.label(render, entity, str, x, y, z, maxDistance);
        }
        catch (LinkageError | RuntimeException e) {
            this.nametagFailed(e);
            return false;
        }
    }

    boolean nametagSneakingHook(RendererLivingEntity<?> render, EntityLivingBase entity, double x, double y, double z) {
        if (!this.nametagLive()) {
            return false;
        }
        try {
            return this.nametagElement.sneakingLabel(render, entity, x, y, z);
        }
        catch (LinkageError | RuntimeException e) {
            this.nametagFailed(e);
            return false;
        }
    }

    Boolean nametagOwnHook(EntityLivingBase entity) {
        if (!this.nametagLive()) {
            return null;
        }
        try {
            return this.nametagElement.canRenderName(entity);
        }
        catch (LinkageError | RuntimeException e) {
            this.nametagFailed(e);
            return null;
        }
    }

    public NametagElement nametag() {
        return this.nametagElement;
    }

    boolean itemNameHook(ScaledResolution res) {
        if (!this.isEnabled() || this.itemNameFailed || !this.itemHudElement.on()) {
            return false;
        }
        try {
            return this.itemHudElement.itemName(res);
        }
        catch (LinkageError | RuntimeException e) {
            FuriahsVisuals.LOG.error("UI: the item name failed; it is vanilla's until the game restarts", e);
            this.itemNameFailed = true;
            return false;
        }
    }

    float itemHudLift() {
        if (!this.isEnabled() || !this.itemHudElement.on()) {
            return 0.0f;
        }
        try {
            return this.itemHudElement.extraHeight();
        }
        catch (RuntimeException e) {
            return 0.0f;
        }
    }

    public boolean chatMovable() {
        return this.chatLive();
    }

    public ItemHudElement itemHud() {
        return this.itemHudElement;
    }

    public ScoreboardElement scoreboard() {
        return this.scoreboardElement;
    }

    public TabElement tab() {
        return this.tabElement;
    }

    @Override
    public Module.Notice getNotice() {
        for (UiElement e : this.elements) {
            String n;
            if (e.section() != this.tabs.current() || (n = e.notice()) == null) continue;
            return new Module.Notice(n, false);
        }
        return null;
    }

    public CrosshairElement crosshair() {
        return this.crosshairElement;
    }

    public String currentTabId() {
        return this.tabs.current() == null ? null : this.tabs.current().getId();
    }

    public void selectForTest(String id) {
        MiniSection s = this.tabs.byId(id);
        if (s == null) {
            throw new IllegalArgumentException("no mini section " + id);
        }
        this.tabs.select(s);
        MenuNav.openPage(this, id);
    }

    public void setForTest(String id, String value) {
        Object v = value.startsWith("{") ? new JsonParser().parse(value) : (value.equals("true") || value.equals("false") ? new JsonPrimitive(Boolean.valueOf(Boolean.parseBoolean(value))) : (value.matches("-?[0-9.]+") ? new JsonPrimitive((Number)Double.parseDouble(value)) : new JsonPrimitive(value)));
        for (Setting s : this.getSettings()) {
            if (!s.getId().equals(id)) continue;
            s.fromJson((JsonElement)v);
            return;
        }
        throw new IllegalArgumentException("no setting " + id);
    }

    public void quickForTest(boolean apply) {
        if (apply) {
            this.applyThemeToAll();
        } else {
            this.backToVanilla();
        }
    }

    public String stateForTest() {
        StringBuilder sb = new StringBuilder("tab ").append(this.currentTabId()).append(", on:");
        for (MiniSection s : this.sections) {
            if (!s.isActive()) continue;
            sb.append(' ').append(s.getId());
        }
        return sb.append(this.isEnabled() ? "" : " (segment off)").toString();
    }

    public static enum GlintSync implements Displayable
    {
        TOGETHER("Together", "Everything shines at the same moment, in time with the island"),
        WAVE("Wave", "One sweep crosses the whole screen, over the island and each element in turn");

        private final String displayName;
        private final String description;

        private GlintSync(String displayName, String description) {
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

