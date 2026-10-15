/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.entity.Render
 *  net.minecraft.client.renderer.entity.RenderManager
 *  net.minecraft.client.renderer.entity.RendererLivingEntity
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.scoreboard.ScorePlayerTeam
 *  net.minecraft.scoreboard.Team
 *  net.minecraftforge.client.event.RenderLivingEvent$Specials$Post
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.fml.common.eventhandler.Event
 */
package com.furiah.visuals.module.ui.nametag;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.hud.CostMeter;
import com.furiah.visuals.hud.HudFont;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.module.MiniSection;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.module.ui.UiElement;
import com.furiah.visuals.module.ui.UiHooks;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.module.ui.nametag.MyName;
import com.furiah.visuals.module.ui.nametag.NametagPreviewWidget;
import com.furiah.visuals.module.ui.nametag.NametagRenderer;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardElement;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.WidgetSetting;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Team;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.Event;

public final class NametagElement
extends UiElement {
    BooleanSetting myBackground;
    BooleanSetting othersBackground;
    BooleanSetting outline;
    BooleanSetting shadow;
    BooleanSetting shimmer;
    BooleanSetting alsoTabChat;
    BooleanSetting showOwn;
    BooleanSetting border;
    ModeSetting<Shape> shape;
    ModeSetting<HudLook.Mode> look;
    ModeSetting<HudLook.Glint> glint;
    SliderSetting opacity;
    SliderSetting radius;
    ModeSetting<ScoreboardElement.Font> font;
    SliderSetting size;
    SliderSetting colorCount;
    SliderSetting colorSpeed;
    SliderSetting glowStrength;
    ModeSetting<NameColor> nameColor;
    final ColorSetting[] colors = new ColorSetting[4];
    ModeSetting<Direction> direction;
    ModeSetting<Glow> glow;
    ModeSetting<ScoreboardElement.Kind> holograms;
    final NametagRenderer renderer = new NametagRenderer(this);
    final HudLook hudLook = new HudLook();
    final CostMeter cost = new CostMeter();
    private Boolean hookIn;
    private Boolean sneakHookIn;
    private Boolean ownHookIn;
    private boolean failed;
    private int drawnThisFrame;
    private long frameNanos;
    private static Boolean labyMod;
    private final Map<Entity, String> notNames = new WeakHashMap<Entity, String>();
    private int lastFrame = -1;
    private int frameNumber;
    private long frameSum;
    private final CostMeter frameCost = new CostMeter();
    private long lookNanos;
    static final float LABEL_H = 10.0f;
    NametagPreviewWidget lastPreview;

    public NametagElement(UiModule module, MiniSection section) {
        super(module, section);
    }

    @Override
    public void addSettings() {
        final NametagElement self = this;
        String top = this.section.getName();
        this.own(new Row("nametag.preview", "Preview", "Names as they look in game; the buttons try sneaking, a wall and distance.", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new NametagPreviewWidget(self);
            }
        }).keywords("nametag", "name tag", "preview"), top);
        String bg = "Background";
        this.myBackground = (BooleanSetting)this.own(new BooleanSetting("nametag.myBackground", "My Background", "The background behind your own name.", true).keywords("nametag", "name tag"), bg);
        this.othersBackground = (BooleanSetting)this.own(new BooleanSetting("nametag.othersBackground", "Others' Backgrounds", "The background behind other players' names (and holograms', when themed).", true).keywords("nametag", "name tag"), bg);
        this.shape = (ModeSetting)this.own(new ModeSetting<Shape>("nametag.shape", "Shape", "Vanilla's square or a rounded, themed one.", Shape.class, Shape.ROUNDED).keywords("rounded", "square"), bg);
        final BooleanSupplier roundedShape = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return NametagElement.this.shape.get() == Shape.ROUNDED;
            }
        };
        this.look = (ModeSetting)this.own(((ModeSetting)new ModeSetting<HudLook.Mode>("nametag.look", "Look", "The island's own look (its pill shape, opacity and outline, in the theme's colors), or the names' own opacity, corner radius and border.", HudLook.Mode.class, HudLook.Mode.SAME).visibleWhen(roundedShape)).keywords("sync", "gui", "theme", "watermark"), bg);
        BooleanSupplier customLook = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return roundedShape.getAsBoolean() && NametagElement.this.look.get() == HudLook.Mode.CUSTOM;
            }
        };
        this.opacity = (SliderSetting)this.own(new SliderSetting("nametag.opacity", "Background Opacity", "How solid the background is (through walls never more than vanilla's).", 0.1, 1.0, 0.8, 0.05).visibleWhen(customLook), bg);
        this.radius = (SliderSetting)this.own(new SliderSetting("nametag.radius", "Corner Radius", "How round its corners are (5: a pill).", 0.0, 5.0, 3.5, 0.5).visibleWhen(customLook), bg);
        this.border = (BooleanSetting)this.own(new BooleanSetting("nametag.border", "Border", "A thin outline in the theme's color.", false).visibleWhen(customLook), bg);
        this.glint = (ModeSetting)this.own(((ModeSetting)new ModeSetting<HudLook.Glint>("nametag.glint", "Glint", "The island's glint, in time with it (never through walls).", HudLook.Glint.class, HudLook.Glint.SAME).visibleWhen(roundedShape)).keywords("shine"), bg);
        this.outline = (BooleanSetting)this.own(new BooleanSetting("nametag.outline", "Accent Outline", "A thin outline in the accent color.", false).visibleWhen(roundedShape), bg);
        String tx = "Text";
        this.font = (ModeSetting)this.own(new ModeSetting<ScoreboardElement.Font>("nametag.font", "Font", "Minecraft's font or the mod's.", ScoreboardElement.Font.class, ScoreboardElement.Font.MOD).keywords("mod font"), tx);
        this.shadow = this.own(new BooleanSetting("nametag.shadow", "Drop Shadow", "A shadow under the letters (vanilla's names have none).", false), tx);
        this.size = this.own(new SliderSetting("nametag.size", "Size", "How big names are (from their bottom edge, so the score under a name stays clear).", 50.0, 200.0, 100.0, 5.0).unit("%"), tx);
        String mc = "My Name Color";
        this.nameColor = (ModeSetting)this.own(new ModeSetting<NameColor>("nametag.nameColor", "My Name Color", "Your own name's color, only on your screen.", NameColor.class, NameColor.VANILLA).keywords("gradient", "chroma", "rainbow", "color"), mc);
        final BooleanSupplier custom = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return NametagElement.this.nameColor.get() != NameColor.VANILLA && NametagElement.this.nameColor.get() != NameColor.CHROMA;
            }
        };
        final BooleanSupplier several = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return NametagElement.this.nameColor.get() == NameColor.GRADIENT || NametagElement.this.nameColor.get() == NameColor.ANIMATED;
            }
        };
        this.colorCount = (SliderSetting)this.own(new SliderSetting("nametag.colorCount", "Colors", "How many colors the gradient has.", 2.0, 4.0, 2.0, 1.0).visibleWhen(several), mc);
        int[] defaults = new int[]{-45096, -9806593, -11544321, -14257};
        for (int i = 0; i < 4; ++i) {
            final int index = i;
            this.colors[i] = (ColorSetting)this.own(new ColorSetting("nametag.color" + (i + 1), i == 0 ? "Color" : "Color " + (i + 1), "One of your name's colors.", ColorSetting.Mode.STATIC, defaults[i], defaults[(i + 1) % 4], 1.0).skipSetAll().visibleWhen(new BooleanSupplier(){

                @Override
                public boolean getAsBoolean() {
                    if (index == 0) {
                        return custom.getAsBoolean();
                    }
                    return several.getAsBoolean() && index < NametagElement.this.colorCount.getInt();
                }
            }), mc);
        }
        this.colorSpeed = (SliderSetting)this.own(new SliderSetting("nametag.colorSpeed", "Speed", "How fast the colors move.", 0.1, 3.0, 1.0, 0.05).unit("\u00d7").visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return NametagElement.this.nameColor.get() == NameColor.ANIMATED || NametagElement.this.nameColor.get() == NameColor.CHROMA;
            }
        }), mc);
        this.direction = (ModeSetting)this.own(new ModeSetting<Direction>("nametag.direction", "Direction", "Which way the colors flow.", Direction.class, Direction.RIGHT).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return NametagElement.this.nameColor.get() == NameColor.ANIMATED;
            }
        }), mc);
        this.shimmer = (BooleanSetting)this.own(new BooleanSetting("nametag.shimmer", "Shimmer", "Now and then, a soft shine runs across your name's letters.", false).keywords("shine", "sparkle"), mc);
        this.alsoTabChat = (BooleanSetting)this.own(new BooleanSetting("nametag.alsoTabChat", "Also in Tab and Chat", "Your name in the same colors in the tab list and the chat (while their mini sections are on).", false).keywords("tab", "chat"), mc);
        String gl = "Glow";
        this.glow = (ModeSetting)this.own(new ModeSetting<Glow>("nametag.glow", "Glow", "A soft glow behind the letters, in the name's colors (never through walls).", Glow.class, Glow.OFF).keywords("glow", "halo"), gl);
        this.glowStrength = (SliderSetting)this.own(new SliderSetting("nametag.glowStrength", "Glow Strength", "How strong the glow is.", 0.1, 1.0, 0.6, 0.05).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return NametagElement.this.glow.get() != Glow.OFF;
            }
        }), gl);
        String more = "More";
        this.showOwn = (BooleanSetting)this.own(new BooleanSetting("nametag.showOwn", "My Nametag in Third Person", "Your own name above your head in third person (vanilla never shows it).", false).keywords("own name", "f5", "third person"), more);
        this.holograms = (ModeSetting)this.own(new ModeSetting<ScoreboardElement.Kind>("nametag.holograms", "Holograms and Named Mobs", "Floating text (armor stands) and mobs with names: vanilla, or themed like players' names.", ScoreboardElement.Kind.class, ScoreboardElement.Kind.VANILLA).keywords("hologram", "armor stand", "mob", "npc"), more);
    }

    @Override
    public void applyTheme() {
        this.shape.set(Shape.ROUNDED);
        this.look.set(HudLook.Mode.SAME);
        this.font.set(ScoreboardElement.Font.MOD);
    }

    boolean hookIn() {
        if (this.hookIn == null) {
            this.hookIn = UiHooks.installed("nametag", Render.class);
            if (!this.hookIn.booleanValue()) {
                FuriahsVisuals.LOG.warn("UI: the nametag hook is missing (another mod changed Render.renderLivingLabel); nametags stay vanilla");
            }
        }
        return this.hookIn;
    }

    private boolean sneakHookIn() {
        if (this.sneakHookIn == null) {
            this.sneakHookIn = UiHooks.installed("nametagSneak", RendererLivingEntity.class);
        }
        return this.sneakHookIn;
    }

    private boolean ownHookIn() {
        if (this.ownHookIn == null) {
            this.ownHookIn = UiHooks.installed("nametagOwn", RendererLivingEntity.class);
        }
        return this.ownHookIn;
    }

    public void fail() {
        this.failed = true;
    }

    public boolean active() {
        return this.on() && !this.failed && this.hookIn();
    }

    @Override
    public String notice() {
        if (this.failed) {
            return "Nametags ran into a problem and are vanilla until the game restarts (the log says more).";
        }
        if (!this.hookIn()) {
            return "Nametags can't be restyled here: another mod changed how Minecraft draws them, so they stay vanilla.";
        }
        if (NametagElement.isLabyMod()) {
            return "With LabyMod, restyled names take the place of LabyMod's own nametags (its badges beside names then don't show).";
        }
        return null;
    }

    private static boolean isLabyMod() {
        if (labyMod == null) {
            try {
                Class.forName("net.labymod.api.Laby", false, NametagElement.class.getClassLoader());
                labyMod = true;
            }
            catch (Throwable e) {
                labyMod = false;
            }
        }
        return labyMod;
    }

    Who who(Entity entity, String str) {
        if (entity == null || str == null || !this.isName(entity, str)) {
            return null;
        }
        Minecraft mc = Minecraft.func_71410_x();
        if (entity == mc.field_71439_g || entity == mc.func_175598_ae().field_78734_h) {
            return Who.ME;
        }
        if (entity instanceof EntityPlayer) {
            return Who.OTHER;
        }
        return this.holograms.get() == ScoreboardElement.Kind.THEMED ? Who.THING : null;
    }

    private boolean isName(Entity entity, String str) {
        String quick;
        String string = quick = entity instanceof EntityPlayer ? ScorePlayerTeam.func_96667_a((Team)((EntityPlayer)entity).func_96124_cp(), (String)entity.func_70005_c_()) : entity.func_70005_c_();
        if (str.length() == quick.length() + 2 && str.startsWith(quick) && str.endsWith("\u00a7r")) {
            return true;
        }
        if (str.equals(this.notNames.get(entity))) {
            return false;
        }
        boolean name = str.equals(entity.func_145748_c_().func_150254_d());
        if (!name) {
            this.notNames.put(entity, str);
        }
        return name;
    }

    public boolean label(Render<?> render, Entity entity, String str, double x, double y, double z, int maxDistance) {
        RenderManager rm = render.func_177068_d();
        if (rm == null || rm.field_78734_h == null || entity.func_70068_e(rm.field_78734_h) > (double)(maxDistance * maxDistance)) {
            return false;
        }
        Who who = this.who(entity, str);
        if (who == null) {
            return false;
        }
        this.draw(entity, str, x, y, z, who, entity.func_70093_af(), rm);
        return true;
    }

    public boolean sneakingLabel(RendererLivingEntity<?> render, EntityLivingBase entity, double x, double y, double z) {
        if (!this.sneakHookIn()) {
            return false;
        }
        String str = entity.func_145748_c_().func_150254_d();
        Who who = this.who((Entity)entity, str);
        if (who == null) {
            return false;
        }
        double ly = y - (entity.func_70631_g_() ? (double)entity.field_70131_O / 2.0 : 0.0);
        this.draw((Entity)entity, str, x, ly, z, who, true, render.func_177068_d());
        MinecraftForge.EVENT_BUS.post((Event)new RenderLivingEvent.Specials.Post(entity, NametagElement.castRenderer(render), x, y, z));
        return true;
    }

    private static RendererLivingEntity<EntityLivingBase> castRenderer(RendererLivingEntity<?> render) {
        return render;
    }

    public Boolean canRenderName(EntityLivingBase entity) {
        if (!this.showOwn.get() || !this.ownHookIn()) {
            return null;
        }
        Minecraft mc = Minecraft.func_71410_x();
        if (entity != mc.field_71439_g || mc.field_71474_y.field_74320_O == 0) {
            return null;
        }
        return Minecraft.func_71382_s() && !entity.func_98034_c((EntityPlayer)mc.field_71439_g) && entity.field_70153_n == null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void draw(Entity entity, String str, double x, double y, double z, Who who, boolean sneaking, RenderManager rm) {
        long t0 = System.nanoTime();
        long now = ClientClock.nanos();
        int frame = this.frameNumber;
        if (frame != this.lastFrame || now - this.frameNanos > 50000000L) {
            if (this.frameSum > 0L) {
                this.frameCost.add(this.frameSum);
            }
            this.frameSum = 0L;
            this.lastFrame = frame;
            this.frameNanos = now;
            this.drawnThisFrame = 0;
            this.renderer.newFrame();
        }
        ++this.drawnThisFrame;
        try {
            this.renderer.drawWorld(entity, str, x, y, z, who, sneaking, rm);
        }
        finally {
            long spent = System.nanoTime() - t0;
            this.cost.add(spent);
            this.frameSum += spent;
        }
    }

    @Override
    public void onRenderOverlay(float partialTicks) {
        ++this.frameNumber;
    }

    HudLook look(float px) {
        long now = ClientClock.nanos();
        float dt = this.lookNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lookNanos) / 1.0E9f);
        this.lookNanos = now;
        HudLook.Mode mode = this.look.get();
        this.hudLook.update(mode, true, this.opacity.getFloat(), this.radius.getFloat(), this.border.get(), WaterMarkModule.GlassMode.OFF, this.glint.get(), px, dt);
        this.hudLook.glass = false;
        this.hudLook.shadow = false;
        this.hudLook.background = true;
        if (mode == HudLook.Mode.SAME) {
            this.hudLook.radius = 5.0f;
        }
        return this.hudLook;
    }

    int nameColorAt(float t, double time) {
        int c;
        switch (this.nameColor.get()) {
            case STATIC: {
                c = this.colors[0].getColor(0.0f, time);
                break;
            }
            case GRADIENT: {
                c = this.stops(t, time);
                break;
            }
            case ANIMATED: {
                float dir = this.direction.get() == Direction.RIGHT ? -1.0f : 1.0f;
                float s = (float)((double)t + (double)dir * time * (double)this.colorSpeed.getFloat() * 0.35);
                s -= (float)Math.floor(s);
                c = this.loop(s, time);
                break;
            }
            case CHROMA: {
                double hue = (double)t * 0.35 - time * (double)this.colorSpeed.getFloat() * 0.2;
                hue -= Math.floor(hue);
                c = ColorUtil.hsv((float)hue, 0.8f, 1.0f) | 0xFF000000;
                break;
            }
            default: {
                c = 0;
            }
        }
        return c;
    }

    float shimmerAt(float t, double time) {
        if (!this.shimmer.get()) {
            return 0.0f;
        }
        double phase = time % 4.0 / 0.9;
        if (phase > 1.0) {
            return 0.0f;
        }
        float center = (float)(phase * 1.5 - 0.25);
        float d = Math.abs(t - center);
        return d >= 0.2f ? 0.0f : 0.6f * (1.0f - d / 0.2f) * (1.0f - d / 0.2f);
    }

    boolean customName() {
        return this.nameColor.get() != NameColor.VANILLA || this.shimmer.get();
    }

    private int stops(float t, double time) {
        int n = Math.max(2, Math.min(4, this.colorCount.getInt()));
        float f = Math.max(0.0f, Math.min(1.0f, t)) * (float)(n - 1);
        int i = Math.min(n - 2, (int)f);
        return ColorUtil.lerpOklab(this.colors[i].getColor(0.0f, time), this.colors[i + 1].getColor(0.0f, time), f - (float)i);
    }

    private int loop(float s, double time) {
        int n = Math.max(2, Math.min(4, this.colorCount.getInt()));
        float f = s * (float)n;
        int i = Math.min(n - 1, (int)f);
        return ColorUtil.lerpOklab(this.colors[i].getColor(0.0f, time), this.colors[(i + 1) % n].getColor(0.0f, time), f - (float)i);
    }

    static String myName() {
        Minecraft mc = Minecraft.func_71410_x();
        return mc.field_71439_g != null ? mc.field_71439_g.func_70005_c_() : mc.func_110432_I().func_111285_a();
    }

    public int[] tintFor(String formatted, int base) {
        if (!this.active() || !this.customName()) {
            return null;
        }
        String name = NametagElement.myName();
        if (name == null || formatted.indexOf(name) < 0) {
            return null;
        }
        return MyName.tintFormatted(this, formatted, name, ColorSetting.clock(), base);
    }

    public static void drawLine(NametagElement names, boolean modFont, String formatted, float x, float y, int color, boolean shadow) {
        int[] tint;
        int[] nArray = tint = names == null ? null : names.tintFor(formatted, color);
        if (modFont) {
            HudFont.setTint(tint);
            HudFont.draw(formatted, x, y, color, shadow);
            HudFont.setTint(null);
        } else {
            MyName.drawVanilla(Minecraft.func_71410_x().field_71466_p, formatted, x, y, color, shadow, tint);
        }
    }

    public boolean colorsTabAndChat() {
        return this.active() && this.alsoTabChat.get() && this.customName();
    }

    @Override
    public void onWorldChange() {
        this.renderer.forget();
    }

    public void previewTestForTest(int button) {
        if (this.lastPreview != null) {
            this.lastPreview.test(button);
        }
    }

    public String stateForTest() {
        String s = "hook " + (this.hookIn() ? "in" : "MISSING") + ", sneaking hook " + (this.sneakHookIn() ? "in" : "MISSING") + ", own-name hook " + (this.ownHookIn() ? "in" : "MISSING") + ", " + this.drawnThisFrame + " names last frame, " + this.renderer.describeForTest() + ", cost per name " + this.cost.describe();
        this.cost.reset();
        return s;
    }

    public String frameCostForTest() {
        String s = this.frameCost.describe() + " a frame (" + this.drawnThisFrame + " names)";
        this.frameCost.reset();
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

    static enum Who {
        ME,
        OTHER,
        THING;

    }

    public static enum Glow implements Displayable
    {
        OFF("Off", "No glow"),
        MINE("Mine", "A soft glow behind your own name"),
        EVERYONE("Everyone", "A soft glow behind every player's name, in its colors");

        private final String displayName;
        private final String description;

        private Glow(String displayName, String description) {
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

    public static enum Direction implements Displayable
    {
        RIGHT("Left to Right", "The colors flow to the right"),
        LEFT("Right to Left", "The colors flow to the left");

        private final String displayName;
        private final String description;

        private Direction(String displayName, String description) {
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

    public static enum NameColor implements Displayable
    {
        VANILLA("Vanilla", "Your team's color, as the server sets it"),
        STATIC("Static", "One color"),
        GRADIENT("Gradient", "Two to four colors across your name"),
        ANIMATED("Animated Gradient", "Two to four colors flowing across your name"),
        CHROMA("Chroma", "The rainbow, moving across your name");

        private final String displayName;
        private final String description;

        private NameColor(String displayName, String description) {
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

    public static enum Shape implements Displayable
    {
        VANILLA("Vanilla", "Vanilla's square, dark background"),
        ROUNDED("Rounded", "Rounded, in the theme's background color and opacity");

        private final String displayName;
        private final String description;

        private Shape(String displayName, String description) {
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

