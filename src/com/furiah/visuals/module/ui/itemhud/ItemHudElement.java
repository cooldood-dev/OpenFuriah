/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.EnumChatFormatting
 *  net.minecraftforge.client.GuiIngameForge
 *  net.minecraftforge.client.event.RenderGameOverlayEvent
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$ElementType
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$Post
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.fml.common.eventhandler.Event
 */
package com.furiah.visuals.module.ui.itemhud;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.hud.CostMeter;
import com.furiah.visuals.hud.HudGl;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.hud.HudPosition;
import com.furiah.visuals.mixin.AccessorGuiIngame;
import com.furiah.visuals.module.MiniSection;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.module.ui.UiElement;
import com.furiah.visuals.module.ui.UiHooks;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.module.ui.itemhud.HudIcons;
import com.furiah.visuals.module.ui.itemhud.ItemHudPreviewWidget;
import com.furiah.visuals.module.ui.itemhud.ItemHudRenderer;
import com.furiah.visuals.module.ui.itemhud.ItemHudState;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardElement;
import com.furiah.visuals.module.watermark.Spring;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.WidgetSetting;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.Event;

public final class ItemHudElement
extends UiElement {
    ModeSetting<ScoreboardElement.Kind> kind;
    ModeSetting<ScoreboardElement.Kind> xp;
    SliderSetting opacity;
    ModeSetting<HudLook.Mode> look;
    SliderSetting radius;
    BooleanSetting border;
    ModeSetting<WaterMarkModule.GlassMode> glass;
    ModeSetting<HudLook.Glint> glint;
    BooleanSetting dividers;
    BooleanSetting selectionGlow;
    BooleanSetting counts;
    BooleanSetting durability;
    BooleanSetting hideHearts;
    BooleanSetting hideFood;
    BooleanSetting hideXp;
    BooleanSetting hideLevel;
    BooleanSetting hideArmor;
    BooleanSetting hideAir;
    ModeSetting<Layout> layout;
    ModeSetting<Icons> icons;
    ModeSetting<HeartShape> heartShape;
    ModeSetting<FoodShape> foodShape;
    ModeSetting<ArmorShape> armorShape;
    ModeSetting<IconColor> heartColor;
    ModeSetting<IconColor> foodColor;
    ModeSetting<IconColor> armorColor;
    ModeSetting<IconColor> airColor;
    ColorSetting heartSlot;
    ColorSetting foodSlot;
    ColorSetting armorSlot;
    ColorSetting airSlot;
    BooleanSetting shake;
    BooleanSetting damageTrail;
    BooleanSetting animate;
    BooleanSetting instant;
    BooleanSetting lift;
    BooleanSetting itemName;
    BooleanSetting iconGlow;
    SliderSetting scale;
    SliderSetting barsScale;
    HudPosition position;
    HudPosition barsPosition;
    private float k = 1.0f;
    private float raised;
    private boolean detached;
    private float kb = 1.0f;
    private float barsLeft;
    private float barsBottom;
    private float barsBaseV;
    private int barsBase;
    private int rowsTall;
    private final Spring barsTall = new Spring();
    final ItemHudRenderer renderer = new ItemHudRenderer();
    private final ItemHudRenderer.Style style = new ItemHudRenderer.Style();
    final ItemHudState state = new ItemHudState();
    final HudLook hudLook = new HudLook();
    private final CostMeter cost = new CostMeter();
    private long lastFrame;
    private long frameStart;
    private ScaledResolution frameRes;
    private float dt;
    private boolean ready;
    private long spent;
    private Boolean nameHookIn;
    ItemHudPreviewWidget lastPreview;

    public ItemHudElement(UiModule module, MiniSection section) {
        super(module, section);
    }

    @Override
    public void addSettings() {
        final ItemHudElement self = this;
        String top = this.section.getName();
        this.own(new Row("itemhud.preview", "Preview", "The hotbar and its bars as they look in game; the buttons try what happens to them.", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new ItemHudPreviewWidget(self);
            }
        }).keywords("hotbar", "health", "hearts", "hunger", "food", "xp", "level", "preview"), top);
        String st = "Style";
        this.kind = (ModeSetting)this.own(new ModeSetting<ScoreboardElement.Kind>("itemhud.style", "Style", "Vanilla's hotbar, or a themed panel (the island's look).", ScoreboardElement.Kind.class, ScoreboardElement.Kind.THEMED).keywords("hotbar", "themed"), st);
        final BooleanSupplier themed = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return ItemHudElement.this.kind.get() == ScoreboardElement.Kind.THEMED;
            }
        };
        this.opacity = (SliderSetting)this.own(new SliderSetting("itemhud.opacity", "Background Opacity", "How solid the panel is (100%: as the style has it).", 0.1, 1.0, 1.0, 0.05).visibleWhen(themed), st);
        this.look = (ModeSetting)this.own(new ModeSetting<HudLook.Mode>("itemhud.look", "Look", "The island's own look, or the hotbar's own corner radius, border and glass.", HudLook.Mode.class, HudLook.Mode.SAME).visibleWhen(themed), st);
        BooleanSupplier custom = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return themed.getAsBoolean() && ItemHudElement.this.look.get() == HudLook.Mode.CUSTOM;
            }
        };
        this.radius = (SliderSetting)this.own(new SliderSetting("itemhud.radius", "Corner Radius", "How round its corners are.", 0.0, 8.0, 4.0, 0.5).visibleWhen(custom), st);
        this.border = (BooleanSetting)this.own(new BooleanSetting("itemhud.border", "Border", "A thin outline.", true).visibleWhen(custom), st);
        this.glass = (ModeSetting)this.own(new ModeSetting<WaterMarkModule.GlassMode>("itemhud.glass", "Glass", "Frosted glass behind it (from the frame's one shared blur).", WaterMarkModule.GlassMode.class, WaterMarkModule.GlassMode.AUTO).visibleWhen(custom), st);
        this.glint = (ModeSetting)this.own(((ModeSetting)new ModeSetting<HudLook.Glint>("itemhud.glint", "Glint", "The island's glint, in sync with it.", HudLook.Glint.class, HudLook.Glint.SAME).visibleWhen(themed)).keywords("shine"), st);
        this.dividers = (BooleanSetting)this.own(new BooleanSetting("itemhud.dividers", "Slot Dividers", "Subtle lines between the slots.", true).visibleWhen(themed), st);
        this.selectionGlow = (BooleanSetting)this.own(new BooleanSetting("itemhud.selectionGlow", "Selection Glow", "A soft glow under the selected slot.", false).visibleWhen(themed), st);
        this.counts = (BooleanSetting)this.own(new BooleanSetting("itemhud.counts", "Counts in the Mod Font", "Stack counts in the mod's font.", true).keywords("stack", "count"), st);
        this.durability = (BooleanSetting)this.own(new BooleanSetting("itemhud.durability", "Rounded Durability Bars", "Rounded durability bars, smoothly from green to red.", true).keywords("durability", "damage"), st);
        String hide = "Hide";
        this.hideHearts = (BooleanSetting)this.own(new BooleanSetting("itemhud.hideHearts", "Hide Hearts", "No hearts (the rest moves down into their place).", false).keywords("health"), hide);
        this.hideFood = (BooleanSetting)this.own(new BooleanSetting("itemhud.hideHunger", "Hide Hunger", "No hunger.", false).keywords("food"), hide);
        this.hideXp = (BooleanSetting)this.own(new BooleanSetting("itemhud.hideXp", "Hide XP Bar", "No experience bar (the hearts drop into its place).", false).keywords("experience"), hide);
        this.hideLevel = (BooleanSetting)this.own(new BooleanSetting("itemhud.hideLevel", "Hide XP Level", "No level number.", false).keywords("experience"), hide);
        this.hideArmor = this.own(new BooleanSetting("itemhud.hideArmor", "Hide Armor", "No armor row.", false), hide);
        this.hideAir = (BooleanSetting)this.own(new BooleanSetting("itemhud.hideAir", "Hide Air Bubbles", "No air bubbles under water.", false).keywords("bubbles"), hide);
        this.layout = (ModeSetting)this.own(new ModeSetting<Layout>("itemhud.layout", "Layout", "Where the hearts sit.", Layout.class, Layout.VANILLA).keywords("centered hearts"), "Layout");
        this.scale = (SliderSetting)this.own(new SliderSetting("itemhud.scale", "Size", "How big the hotbar and its bars are (Move HUD's scroll wheel sets it too).", 0.5, 2.0, 1.0, 0.05).unit("\u00d7").keywords("scale", "size", "bigger", "smaller"), "Layout");
        this.barsScale = (SliderSetting)this.own(new SliderSetting("itemhud.barsScale", "Hearts & Hunger Size", "How big the hearts, hunger, armor and air are, compared with the hotbar (Move HUD's scroll wheel over them sets it too; drag them there to put them anywhere).", 0.5, 2.0, 1.0, 0.05).unit("\u00d7").keywords("hearts", "hunger", "health", "armor", "scale", "size", "move"), "Layout");
        this.position = this.own(new HudPosition("itemhud.position", "Item HUD Position"), "Layout");
        this.barsPosition = this.own(new HudPosition("itemhud.barsPosition", "Hearts & Hunger Position"), "Layout");
        String ic = "Icons";
        this.icons = (ModeSetting)this.own(new ModeSetting<Icons>("itemhud.icons", "Icon Style", "Hearts, hunger, armor and air.", Icons.class, Icons.THEMED).keywords("hearts", "bars", "icons"), ic);
        BooleanSupplier themedIcons = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return ItemHudElement.this.icons.get() == Icons.THEMED;
            }
        };
        this.heartShape = (ModeSetting)this.own(new ModeSetting<HeartShape>("itemhud.heartShape", "Heart Shape", "The shape of the hearts.", HeartShape.class, HeartShape.HEART).visibleWhen(themedIcons), ic);
        this.foodShape = (ModeSetting)this.own(new ModeSetting<FoodShape>("itemhud.foodShape", "Hunger Shape", "The shape of the hunger icons.", FoodShape.class, FoodShape.DRUMSTICK).visibleWhen(themedIcons), ic);
        this.armorShape = (ModeSetting)this.own(new ModeSetting<ArmorShape>("itemhud.armorShape", "Armor Shape", "The shape of the armor icons.", ArmorShape.class, ArmorShape.SHIELD).visibleWhen(themedIcons), ic);
        this.iconGlow = (BooleanSetting)this.own(((BooleanSetting)new BooleanSetting("itemhud.iconGlow", "Icon Glow", "A soft glow around the icons, in their own color.", true).visibleWhen(themedIcons)).keywords("neon", "glow"), ic);
        String co = "Icon Colors";
        BooleanSupplier notVanillaIcons = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return ItemHudElement.this.icons.get() != Icons.VANILLA;
            }
        };
        this.heartColor = this.own(ItemHudElement.colorChoice("itemhud.heartColor", "Hearts", "The hearts' color (poison, wither and absorption keep theirs).", notVanillaIcons), co);
        this.heartSlot = this.own(ItemHudElement.colorSlot("itemhud.heartSlot", "Hearts Color Slot", "Your own color for the hearts.", -50354, -34104, this.heartColor, notVanillaIcons), co);
        this.foodColor = this.own(ItemHudElement.colorChoice("itemhud.foodColor", "Hunger", "The hunger's color (the hunger effect keeps its green).", notVanillaIcons), co);
        this.foodSlot = this.own(ItemHudElement.colorSlot("itemhud.foodSlot", "Hunger Color Slot", "Your own color for the hunger.", -875952, -11654, this.foodColor, notVanillaIcons), co);
        this.armorColor = this.own(ItemHudElement.colorChoice("itemhud.armorColor", "Armor", "The armor's color.", notVanillaIcons), co);
        this.armorSlot = this.own(ItemHudElement.colorSlot("itemhud.armorSlot", "Armor Color Slot", "Your own color for the armor.", -2235414, -6310696, this.armorColor, notVanillaIcons), co);
        this.airColor = this.own(ItemHudElement.colorChoice("itemhud.airColor", "Air", "The air bubbles' color.", notVanillaIcons), co);
        this.airSlot = this.own(ItemHudElement.colorSlot("itemhud.airSlot", "Air Color Slot", "Your own color for the air bubbles.", -6301441, -9790209, this.airColor, notVanillaIcons), co);
        this.shake = this.own(new BooleanSetting("itemhud.shake", "Low-Health Shake", "At two hearts or less the hearts shake, like vanilla's.", true), ic);
        this.damageTrail = (BooleanSetting)this.own(new BooleanSetting("itemhud.damageTrail", "Damage Trail", "Health lost stays a moment as a light trail, then drains away.", true).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return ItemHudElement.this.icons.get() == Icons.BARS;
            }
        }), ic);
        this.xp = (ModeSetting)this.own(new ModeSetting<ScoreboardElement.Kind>("itemhud.xp", "XP Bar", "Vanilla's, or a slim rounded bar in the accent with the level in a small pill.", ScoreboardElement.Kind.class, ScoreboardElement.Kind.THEMED).keywords("experience", "level"), "XP Bar");
        String an = "Animations";
        this.animate = (BooleanSetting)this.own(new BooleanSetting("itemhud.animate", "Animations", "The selection gliding, pickups popping, hearts animating, rows moving into place.", true).keywords("animation"), an);
        this.instant = this.own(new BooleanSetting("itemhud.instant", "Instant Selection", "The highlight jumps to the selected slot instead of gliding.", false), an);
        this.lift = this.own(new BooleanSetting("itemhud.lift", "Selected Item Grows", "The selected item a little bigger, lifted a pixel.", true), an);
        this.itemName = (BooleanSetting)this.own(new BooleanSetting("itemhud.itemName", "Item Name Pill", "The held item's name in a themed pill when you switch items (fading on vanilla's timing).", true).keywords("tooltip", "item name"), an);
    }

    private static ModeSetting<IconColor> colorChoice(String id, String name, String description, BooleanSupplier visible) {
        return (ModeSetting)((ModeSetting)new ModeSetting<IconColor>(id, name, description, IconColor.class, IconColor.CLASSIC).visibleWhen(visible)).keywords("color", "colour");
    }

    private static ColorSetting colorSlot(String id, String name, String description, int a, int b, final ModeSetting<IconColor> choice, final BooleanSupplier visible) {
        return (ColorSetting)new ColorSetting(id, name, description, ColorSetting.Mode.STATIC, a, b, 1.0).skipSetAll().visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return visible.getAsBoolean() && choice.get() == IconColor.SLOT;
            }
        });
    }

    @Override
    public void applyTheme() {
        this.kind.set(ScoreboardElement.Kind.THEMED);
        this.icons.set(Icons.THEMED);
        this.xp.set(ScoreboardElement.Kind.THEMED);
    }

    ItemHudRenderer.Style style(HudLook l) {
        float glow;
        ItemHudRenderer.Style s = this.style;
        s.themed = this.kind.get() == ScoreboardElement.Kind.THEMED;
        s.dividers = this.dividers.get();
        s.selectionGlow = this.selectionGlow.get();
        s.modFontCounts = this.counts.get();
        s.roundedDurability = this.durability.get();
        s.hideHearts = this.hideHearts.get();
        s.hideFood = this.hideFood.get();
        s.hideXp = this.hideXp.get();
        s.hideLevel = this.hideLevel.get();
        s.hideArmor = this.hideArmor.get();
        s.hideAir = this.hideAir.get();
        s.centered = this.layout.get() == Layout.CENTERED;
        s.icons = this.icons.get().ordinal();
        s.heartShape = this.heartShape.get().icon;
        s.foodShape = this.foodShape.get().icon;
        s.armorShape = this.armorShape.get().icon;
        int accent = l.colors.accent | 0xFF000000;
        boolean glass = l.colors.glass;
        boolean light = l.colors.light;
        ItemHudElement.fillRow(s.heartRow, this.heartColor.get(), this.heartSlot, -50354, accent);
        ItemHudElement.fillRow(s.foodRow, this.foodColor.get(), this.foodSlot, -875952, accent);
        ItemHudElement.fillRow(s.armorRow, this.armorColor.get(), this.armorSlot, light ? -7363649 : -2235414, accent);
        ItemHudElement.fillRow(s.airRow, this.airColor.get(), this.airSlot, -6301441, accent);
        s.heartColor = s.heartRow[0];
        if (glass) {
            s.slot = ColorUtil.withAlpha(l.colors.glassTint, Math.max(0.34f, (float)(l.colors.glassTint >>> 24) / 255.0f * 0.9f));
            s.slotRim = ColorUtil.withAlpha(l.colors.glassRim, 0.6f);
            s.gloss = 0.6f;
            s.lighten = 0.3f;
            glow = 0.4f;
        } else {
            s.slot = ColorUtil.withAlpha(l.colors.bg, light ? 0.72f : 0.62f);
            s.slotRim = light ? 0x33000000 : ColorUtil.withAlpha(ColorUtil.lerp(l.colors.outline | 0xFF000000, -1, 0.5f), 0.22f);
            s.gloss = light ? 0.5f : 0.45f;
            s.lighten = light ? 0.25f : 0.28f;
            glow = light ? 0.22f : 0.42f;
        }
        s.glow = this.iconGlow.get() ? glow : 0.0f;
        s.glassEdge = glass;
        s.shake = this.shake.get();
        s.xpThemed = this.xp.get() == ScoreboardElement.Kind.THEMED;
        s.animate = this.animate.get();
        s.instant = this.instant.get();
        s.lift = this.lift.get();
        s.damageTrail = this.damageTrail.get();
        s.bgOpacity = this.opacity.getFloat();
        return s;
    }

    private static void fillRow(int[] row, IconColor choice, ColorSetting slot, int classic, int accent) {
        block4: for (int i = 0; i < row.length; ++i) {
            switch (choice) {
                case ACCENT: {
                    row[i] = accent;
                    continue block4;
                }
                case SLOT: {
                    row[i] = slot.getColor((float)i / (float)(row.length - 1)) | 0xFF000000;
                    continue block4;
                }
                default: {
                    row[i] = classic;
                }
            }
        }
    }

    HudLook updateLook(HudLook l, float px, float dt) {
        WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
        l.update(this.look.get(), true, wm.lookOpacity(), this.radius.getFloat(), this.border.get(), this.glass.get(), this.glint.get(), px, dt);
        l.background = true;
        return l;
    }

    float speed() {
        return this.animate.get() ? this.module.speed() : 0.0f;
    }

    @Override
    public boolean wantsGlass() {
        return this.kind.get() == ScoreboardElement.Kind.THEMED && this.hudLook.glass;
    }

    @Override
    public void onRenderOverlay(float partialTicks) {
        ScaledResolution res;
        Minecraft mc = Minecraft.func_71410_x();
        long t0 = System.nanoTime();
        long now = ClientClock.nanos();
        this.dt = this.lastFrame == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastFrame) / 1.0E9f);
        this.lastFrame = now;
        this.ready = false;
        if (mc.field_71439_g == null || mc.field_71441_e == null || mc.field_71442_b == null) {
            return;
        }
        this.frameStart = t0;
        this.spent = 0L;
        this.frameRes = res = new ScaledResolution(mc);
        this.state.read(mc, mc.field_71456_v.func_73834_c(), partialTicks);
        float w = res.func_78326_a();
        float h = res.func_78328_b();
        float sf = res.func_78325_e();
        this.k = Math.max(0.25f, Math.min(this.scale.getFloat(), (w - 8.0f) / 182.0f));
        float uw = w / this.k;
        HudLook l = this.updateLook(this.hudLook, sf * this.k, this.dt);
        ItemHudRenderer.Style st = this.style(l);
        this.renderer.rightEdge = (float)((int)uw / 2) + 91.0f;
        float speed = this.speed();
        this.renderer.layout(this.state, st, uw, this.dt, speed);
        boolean barsMoved = this.barsPosition.moved();
        this.kb = Math.max(0.25f, Math.min(this.k * this.barsScale.getFloat(), (w - 8.0f) / 182.0f));
        this.detached = barsMoved || this.kb != this.k;
        this.barsBase = this.renderer.leftAtHearts();
        this.barsBaseV = this.renderer.baseValue();
        this.rowsTall = Math.max(0, Math.round(this.renderer.topOfHud) - this.barsBase - 1);
        if (speed <= 0.0f || !this.barsTall.isStarted()) {
            this.barsTall.snap(this.rowsTall);
        } else {
            this.barsTall.update(this.rowsTall, 24.0f * Math.max(0.3f, speed), this.dt);
        }
        float tall = Math.max(0.0f, this.barsTall.value) * this.kb;
        this.raised = 0.0f;
        if (this.position.moved()) {
            float hotbar = 22.0f * this.k;
            this.raised = Math.max(0.0f, h - (this.position.y(h, hotbar) + hotbar));
            float above = barsMoved ? Math.max(22.0f, this.barsBaseV - 10.0f) * this.k : (this.barsBaseV - 9.0f) * this.k + tall;
            this.raised = Math.min(this.raised, Math.max(0.0f, h - above));
            this.raised = (float)Math.round(this.raised * sf) / sf;
        }
        if (barsMoved) {
            this.barsLeft = this.barsPosition.x(w, 182.0f * this.kb);
            this.barsBottom = this.barsPosition.y(h, tall) + tall;
        } else {
            this.barsLeft = (float)((int)uw / 2) * this.k - 91.0f * this.kb;
            this.barsBottom = h - this.raised - (this.barsBaseV - 9.0f) * this.k;
        }
        this.barsLeft = (float)Math.round(this.barsLeft * sf) / sf;
        this.barsBottom = (float)Math.round(this.barsBottom * sf) / sf;
        this.ready = true;
        this.spent += System.nanoTime() - t0;
    }

    private boolean placed() {
        return this.k != 1.0f || this.raised != 0.0f;
    }

    private int height(int units) {
        return this.placed() ? Math.round((float)units * this.k + this.raised) : units;
    }

    private int rowHeight(int units) {
        if (!this.detached) {
            return this.height(units);
        }
        if (this.barsPosition.moved()) {
            return this.height(this.barsBase);
        }
        return Math.round((float)this.frameRes.func_78328_b() - this.barsBottom + ((float)units - this.barsBaseV + 9.0f) * this.kb);
    }

    public float extraHeight() {
        if (!this.ready || !this.placed() && !this.detached) {
            return 0.0f;
        }
        float top = this.detached ? (float)this.rowHeight(Math.round(this.renderer.topOfHud)) : this.renderer.topOfHud * this.k + this.raised;
        return Math.max(0.0f, top - this.renderer.topOfHud);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     */
    @Override
    public boolean onOverlayElement(RenderGameOverlayEvent.ElementType type, float partialTicks) {
        if (!this.ready) {
            return false;
        }
        switch (8.$SwitchMap$net$minecraftforge$client$event$RenderGameOverlayEvent$ElementType[type.ordinal()]) {
            case 1: 
            case 2: 
            case 3: 
            case 4: 
            case 5: 
            case 6: 
            case 7: 
            case 8: {
                break;
            }
            default: {
                return false;
            }
        }
        if (type == RenderGameOverlayEvent.ElementType.HOTBAR && this.state.spectator) {
            return false;
        }
        t0 = System.nanoTime();
        res = this.frameRes;
        placed = this.placed();
        own = this.detached != false && (type == RenderGameOverlayEvent.ElementType.HEALTH || type == RenderGameOverlayEvent.ElementType.ARMOR || type == RenderGameOverlayEvent.ElementType.FOOD || type == RenderGameOverlayEvent.ElementType.HEALTHMOUNT || type == RenderGameOverlayEvent.ElementType.AIR);
        w = (float)res.func_78326_a() / this.k;
        h = ((float)res.func_78328_b() - this.raised) / this.k;
        savedPx = Ui.px;
        savedOffset = Ui.offsetY;
        v0 = pushed = own != false || placed != false;
        if (own) {
            GlStateManager.func_179094_E();
            GlStateManager.func_179109_b((float)(this.barsLeft - (this.renderer.rightEdge - 182.0f) * this.kb), (float)(this.barsBottom - (h - this.barsBaseV + 9.0f) * this.kb), (float)0.0f);
            GlStateManager.func_179152_a((float)this.kb, (float)this.kb, (float)1.0f);
        } else if (placed) {
            GlStateManager.func_179094_E();
            GlStateManager.func_179152_a((float)this.k, (float)this.k, (float)1.0f);
        }
        Ui.px = (float)res.func_78325_e() * (own != false ? this.kb : this.k);
        Ui.offsetY = 0.0f;
        Ui.beginFrameQuick(HudGl.program());
        drawn = true;
        try {
            st = this.style;
            accent = this.hudLook.colors.accent;
            speed = this.speed();
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
            GlStateManager.func_179118_c();
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            switch (8.$SwitchMap$net$minecraftforge$client$event$RenderGameOverlayEvent$ElementType[type.ordinal()]) {
                case 1: {
                    this.renderer.hotbar(this.state, st, this.hudLook, w, h, this.dt, speed, accent);
                    if (placed || this.detached) {
                        GuiIngameForge.left_height = GuiIngameForge.right_height = this.height(this.barsBase);
                        ** break;
                    }
lbl45:
                    // 3 sources

                    break;
                }
                case 2: {
                    this.renderer.hearts(this.state, st, accent, h, this.dt, speed);
                    drawn = st.hideHearts == false;
                    GuiIngameForge.left_height = this.rowHeight(this.renderer.leftAfterHearts);
                    if (st.centered) {
                        GuiIngameForge.right_height = this.rowHeight(this.renderer.leftAfterHearts);
                        ** break;
                    }
lbl53:
                    // 3 sources

                    break;
                }
                case 3: {
                    this.renderer.armor(this.state, st, h, 1.0f);
                    drawn = st.hideArmor == false;
                    GuiIngameForge.left_height = this.rowHeight(this.renderer.leftAfterArmor);
                    if (this.renderer.centeredArmor) {
                        GuiIngameForge.right_height = this.rowHeight(this.renderer.leftAfterArmor);
                        ** break;
                    }
lbl61:
                    // 3 sources

                    break;
                }
                case 4: {
                    this.renderer.food(this.state, st, h, 1.0f);
                    drawn = st.hideFood == false;
                    GuiIngameForge.right_height = this.rowHeight(this.renderer.rightAfterFood);
                    ** break;
lbl67:
                    // 1 sources

                    break;
                }
                case 5: {
                    this.renderer.mount(this.state, st, h, 1.0f);
                    GuiIngameForge.right_height = this.rowHeight(this.renderer.rightAfterFood);
                    ** break;
lbl72:
                    // 1 sources

                    break;
                }
                case 6: {
                    this.renderer.air(this.state, st, h, 1.0f);
                    drawn = st.hideAir == false;
                    GuiIngameForge.right_height = this.rowHeight(this.renderer.rightAfterAir);
                    ** break;
lbl78:
                    // 1 sources

                    break;
                }
                default: {
                    this.renderer.xp(this.state, st, this.hudLook, accent, w, h, this.dt, speed);
                    drawn = st.hideXp == false || st.hideLevel == false || this.state.horse != false;
                    break;
                }
            }
        }
        finally {
            Ui.endFrame();
            if (pushed) {
                GlStateManager.func_179121_F();
            }
            Ui.px = savedPx;
            Ui.offsetY = savedOffset;
            GlStateManager.func_179098_w();
            GlStateManager.func_179141_d();
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            if (type == RenderGameOverlayEvent.ElementType.EXPERIENCE || type == RenderGameOverlayEvent.ElementType.JUMPBAR) {
                GlStateManager.func_179147_l();
            } else {
                GlStateManager.func_179084_k();
            }
            this.spent += System.nanoTime() - t0;
        }
        if (drawn) {
            MinecraftForge.EVENT_BUS.post((Event)new RenderGameOverlayEvent.Post(new RenderGameOverlayEvent(partialTicks, res), type));
        }
        return true;
    }

    @Override
    public void onRenderHud(float partialTicks) {
        if (this.spent > 0L) {
            this.cost.add(this.spent);
            this.spent = 0L;
        }
    }

    private boolean nameHookIn() {
        if (this.nameHookIn == null) {
            this.nameHookIn = UiHooks.installed("itemName", GuiIngameForge.class);
        }
        return this.nameHookIn;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean itemName(ScaledResolution res) {
        Minecraft mc = Minecraft.func_71410_x();
        if (!this.nameHookIn() || mc.field_71442_b.func_78747_a() || !mc.field_71474_y.field_92117_D) {
            return false;
        }
        if (!this.itemName.get()) {
            return this.extraHeight() > 0.0f && this.vanillaName(mc, res);
        }
        AccessorGuiIngame acc = (AccessorGuiIngame)mc.field_71456_v;
        int ticks = acc.getFvRemainingHighlightTicks();
        ItemStack stack = acc.getFvHighlightingItemStack();
        if (ticks <= 0 || stack == null) {
            return true;
        }
        String name = stack.func_82833_r();
        if (stack.func_82837_s()) {
            name = EnumChatFormatting.ITALIC + name;
        }
        name = stack.func_77973_b().getHighlightTip(stack, name);
        float alpha = Math.min(1.0f, Math.max(0.0f, ((float)ticks - this.state.partial) * 256.0f / 10.0f / 255.0f));
        float savedPx = Ui.px;
        float savedOffset = Ui.offsetY;
        Ui.px = res.func_78325_e();
        Ui.offsetY = 0.0f;
        Ui.beginFrameQuick(HudGl.program());
        try {
            int top = Math.max(GuiIngameForge.left_height, GuiIngameForge.right_height);
            float floor = (mc.field_71442_b.func_78755_b() ? 39.0f : 25.0f) * this.k + this.raised;
            float bottom = (float)res.func_78328_b() - Math.max((float)top, floor) - 2.0f;
            ItemHudRenderer.itemName(name, this.hudLook, res.func_78326_a(), bottom, alpha);
        }
        finally {
            Ui.endFrame();
            Ui.px = savedPx;
            Ui.offsetY = savedOffset;
            GlStateManager.func_179098_w();
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        }
        return true;
    }

    private boolean vanillaName(Minecraft mc, ScaledResolution res) {
        AccessorGuiIngame acc = (AccessorGuiIngame)mc.field_71456_v;
        int ticks = acc.getFvRemainingHighlightTicks();
        ItemStack stack = acc.getFvHighlightingItemStack();
        if (ticks <= 0 || stack == null) {
            return true;
        }
        String name = stack.func_82833_r();
        if (stack.func_82837_s()) {
            name = EnumChatFormatting.ITALIC + name;
        }
        name = stack.func_77973_b().getHighlightTip(stack, name);
        int opacity = Math.min(255, (int)((float)ticks * 256.0f / 10.0f));
        if (opacity <= 0) {
            return true;
        }
        int y = res.func_78328_b() - 59 - Math.round(this.extraHeight());
        if (!mc.field_71442_b.func_78755_b()) {
            y += 14;
        }
        GlStateManager.func_179094_E();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
        FontRenderer font = stack.func_77973_b().getFontRenderer(stack);
        if (font == null) {
            font = mc.field_71466_p;
        }
        font.func_175063_a(name, (float)((res.func_78326_a() - font.func_78256_a(name)) / 2), (float)y, 0xFFFFFF | opacity << 24);
        GlStateManager.func_179084_k();
        GlStateManager.func_179121_F();
        return true;
    }

    public float[] boundsGui() {
        if (!this.ready || this.frameRes == null || this.state.spectator) {
            return null;
        }
        float w = this.frameRes.func_78326_a();
        float h = this.frameRes.func_78328_b();
        float x = ((float)((int)(w / this.k) / 2) - 91.0f) * this.k;
        float tall = Math.max(22.0f, this.barsBaseV - 10.0f) * this.k;
        return new float[]{x, h - this.raised - tall, 182.0f * this.k, tall};
    }

    public void placeGui(float top, float tall, float sw, float sh) {
        float hotbar = 22.0f * this.k;
        this.position.place((sw - 182.0f * this.k) / 2.0f, top + tall - hotbar, 182.0f * this.k, hotbar, sw, sh);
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

    public float[] barsBoundsGui() {
        if (!this.ready || this.frameRes == null || this.barsMissing() != null || this.barsTall.value < 1.0f) {
            return null;
        }
        float tall = this.barsTall.value * this.kb;
        return new float[]{this.barsLeft, this.barsBottom - tall, 182.0f * this.kb, tall};
    }

    public String barsMissing() {
        if (this.state.spectator) {
            return "vanilla while spectating";
        }
        if (!this.state.survival) {
            return "shown in Survival";
        }
        return this.rowsTall <= 0 ? "all hidden" : null;
    }

    public void placeBarsGui(float x, float y, float w, float h, float sw, float sh) {
        this.barsPosition.place(x, y, w, h, sw, sh);
    }

    public boolean barsOnHotbar() {
        return !this.barsPosition.moved();
    }

    public SliderSetting barsScaleSetting() {
        return this.barsScale;
    }

    public HudPosition barsPositionSetting() {
        return this.barsPosition;
    }

    public void resetBarsPlace() {
        this.barsPosition.reset();
        this.barsScale.reset();
    }

    @Override
    public void onWorldChange() {
        this.renderer.reset();
    }

    public void previewTestForTest(int button) {
        if (this.lastPreview != null) {
            this.lastPreview.test(button);
        }
    }

    public String stateForTest() {
        String s = "item name hook " + (this.nameHookIn() ? "in" : "MISSING") + ", left_height after hearts " + this.renderer.leftAfterHearts + ", after armor " + this.renderer.leftAfterArmor + ", right_height after food " + this.renderer.rightAfterFood + ", after air " + this.renderer.rightAfterAir + ", hearts & hunger " + (this.barsPosition.moved() ? "moved" : "on the hotbar") + (this.detached ? String.format(Locale.ROOT, " (own: x %.1f, bottom %.1f, size %.2f, Forge's row heights %d / %d)", Float.valueOf(this.barsLeft), Float.valueOf(this.barsBottom), Float.valueOf(this.kb), this.rowHeight(this.renderer.leftAfterHearts), this.rowHeight(this.renderer.rightAfterFood)) : "") + ", selection at " + String.format("%.2f", Float.valueOf(this.renderer.selectedAt)) + ", cost " + this.cost.describe();
        this.cost.reset();
        return s;
    }

    public static String forgeHeightsForTest() {
        return GuiIngameForge.left_height + " / " + GuiIngameForge.right_height;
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

    public static enum IconColor implements Displayable
    {
        CLASSIC("Classic", "The usual color: red hearts, golden hunger, silver armor, blue air"),
        ACCENT("Accent", "The theme's accent color (the island's)"),
        SLOT("Color Slot", "A color of your own; a gradient runs along the row");

        private final String displayName;
        private final String description;

        private IconColor(String displayName, String description) {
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

    public static enum ArmorShape implements Displayable
    {
        SHIELD("Shield", "A shield", HudIcons.Icon.ARMOR_SHIELD),
        CHESTPLATE("Chestplate", "A chestplate", HudIcons.Icon.ARMOR_CHEST);

        private final String displayName;
        private final String description;
        final HudIcons.Icon icon;

        private ArmorShape(String displayName, String description, HudIcons.Icon icon) {
            this.displayName = displayName;
            this.description = description;
            this.icon = icon;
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

    public static enum FoodShape implements Displayable
    {
        DRUMSTICK("Drumstick", "A drumstick", HudIcons.Icon.FOOD_DRUMSTICK),
        BOLT("Energy Bolt", "A lightning bolt", HudIcons.Icon.FOOD_BOLT),
        CIRCLE("Circle", "A circle", HudIcons.Icon.FOOD_CIRCLE);

        private final String displayName;
        private final String description;
        final HudIcons.Icon icon;

        private FoodShape(String displayName, String description, HudIcons.Icon icon) {
            this.displayName = displayName;
            this.description = description;
            this.icon = icon;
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

    public static enum HeartShape implements Displayable
    {
        HEART("Heart", "A heart", HudIcons.Icon.HEART),
        SQUARE("Rounded Square", "A rounded square", HudIcons.Icon.HEART_SQUARE),
        HEXAGON("Hexagon", "A hexagon", HudIcons.Icon.HEART_HEX),
        CIRCLE("Circle", "A circle", HudIcons.Icon.HEART_CIRCLE);

        private final String displayName;
        private final String description;
        final HudIcons.Icon icon;

        private HeartShape(String displayName, String description, HudIcons.Icon icon) {
            this.displayName = displayName;
            this.description = description;
            this.icon = icon;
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

    public static enum Icons implements Displayable
    {
        VANILLA("Vanilla", "Your resource pack's icons"),
        THEMED("Themed Icons", "Crisp vector icons, drawn at your screen's pixels"),
        BARS("Bars", "Health as a rounded bar with its number, hunger as a bar, armor and air as thin bars");

        private final String displayName;
        private final String description;

        private Icons(String displayName, String description) {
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

    public static enum Layout implements Displayable
    {
        VANILLA("Vanilla", "Hearts on the left, hunger on the right"),
        CENTERED("Centered Hearts", "The hearts in the middle; armor and hunger a row above, left and right");

        private final String displayName;
        private final String description;

        private Layout(String displayName, String description) {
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

