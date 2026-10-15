/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.ChatLine
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.gui.GuiChat
 *  net.minecraft.client.gui.GuiNewChat
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.gui.GuiTextField
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.settings.GameSettings
 *  net.minecraft.entity.player.EntityPlayer$EnumChatVisibility
 *  net.minecraft.util.IChatComponent
 *  org.lwjgl.input.Mouse
 */
package com.furiah.visuals.module.ui.chat;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.hud.CostMeter;
import com.furiah.visuals.hud.HudEditor;
import com.furiah.visuals.hud.HudGl;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.hud.HudPosition;
import com.furiah.visuals.mixin.AccessorGuiNewChat;
import com.furiah.visuals.mixin.AccessorGuiTextField;
import com.furiah.visuals.module.MiniSection;
import com.furiah.visuals.module.ui.LabyCompat;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.module.ui.UiElement;
import com.furiah.visuals.module.ui.UiHooks;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.module.ui.chat.ChatPreviewWidget;
import com.furiah.visuals.module.ui.chat.ChatRenderer;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardElement;
import com.furiah.visuals.module.watermark.Spring;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.WidgetSetting;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IChatComponent;
import org.lwjgl.input.Mouse;

public final class ChatElement
extends UiElement {
    ModeSetting<ScoreboardElement.Kind> kind;
    ModeSetting<Background> background;
    SliderSetting opacity;
    ModeSetting<HudLook.Mode> look;
    SliderSetting radius;
    BooleanSetting border;
    ModeSetting<WaterMarkModule.GlassMode> glass;
    ModeSetting<HudLook.Glint> glint;
    ModeSetting<ScoreboardElement.Font> font;
    BooleanSetting shadow;
    SliderSetting spacing;
    ModeSetting<TypingBar> typingBar;
    BooleanSetting scrollbar;
    BooleanSetting animate;
    BooleanSetting input;
    BooleanSetting timestamps;
    BooleanSetting stack;
    BooleanSetting mentions;
    BooleanSetting newPill;
    ModeSetting<Clock> clock;
    SliderSetting width;
    SliderSetting heightClosed;
    SliderSetting heightOpen;
    BooleanSetting sizeTaken;
    SliderSetting scale;
    HudPosition position;
    private final ChatRenderer renderer = new ChatRenderer();
    final HudLook hudLook = new HudLook();
    private final ChatRenderer.Style style = new ChatRenderer.Style();
    private final ChatRenderer.Frame frame = new ChatRenderer.Frame();
    private final CostMeter cost = new CostMeter();
    private long lastDraw;
    private float partialTicks;
    private float lastSf = 2.0f;
    private float lastScale = 1.0f;
    private float lastLeft = 2.0f;
    private float lastBottom;
    private Boolean hooksIn;
    private Boolean inputHooksIn;
    private boolean inSetChatLine;
    private float eventX;
    private float eventY;
    private boolean eventFresh;
    private boolean dragging;
    private float grab;
    static final float ROW_GUI = 13.0f;
    static final float TEXT_TOP = 3.0f;
    static final int TEXT_PAD = 4;
    private static final int COUNTER_W = 26;
    private static final int COUNTER_FROM = 20;
    private static final float EDGE_FADE = 8.0f;
    private GuiChat inputScreen;
    private float inputT;
    private long inputSince;
    private float rowT;
    private float rowX;
    private float rowY;
    private float rowW;
    private GuiTextField ourField;
    private GuiTextField fieldSeen;
    private GuiChat fieldScreen;
    private final float[][] screenButtons = new float[8][];
    private int screenButtonCount;
    private String ghostText = "";
    private int ghostX;
    private int ghostY;
    private int savedCounter;
    private int savedColor;
    private boolean textMoved;
    private boolean edgeFade;
    private String lastText = "";
    private int lastCursor = -1;
    private long caretMoved;
    private static final float SCREEN_ROOM = 34.0f;
    private boolean reshaped;
    private boolean failed;
    private GuiTextField movedField;
    private final Spring lift = new Spring();
    private final float[] lastBox = new float[4];
    ChatPreviewWidget lastPreview;

    public ChatElement(UiModule module, MiniSection section) {
        super(module, section);
    }

    @Override
    public void addSettings() {
        final ChatElement self = this;
        String top = this.section.getName();
        this.own(new Row("chat.preview", "Preview", "The chat as it looks in game; the buttons try its animations and extras.", new Supplier<Widget>(){

            @Override
            public Widget get() {
                return new ChatPreviewWidget(self);
            }
        }).keywords("chat", "preview", "messages"), top);
        String st = "Style";
        this.kind = (ModeSetting)this.own(new ModeSetting<ScoreboardElement.Kind>("chat.style", "Style", "Vanilla's dark strips, or the island's themed look.", ScoreboardElement.Kind.class, ScoreboardElement.Kind.THEMED).keywords("chat", "themed"), st);
        BooleanSupplier themed = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return ChatElement.this.kind.get() == ScoreboardElement.Kind.THEMED;
            }
        };
        this.background = (ModeSetting)this.own(new ModeSetting<Background>("chat.background", "Background", "What sits behind the messages.", Background.class, Background.PANEL).keywords("bubbles", "panel"), st);
        BooleanSupplier bgOn = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return ChatElement.this.background.get() != Background.NONE;
            }
        };
        this.opacity = (SliderSetting)this.own(new SliderSetting("chat.opacity", "Background Opacity", "How solid the background is (100%: as the style has it; Minecraft's own chat opacity applies too).", 0.1, 1.0, 1.0, 0.05).visibleWhen(bgOn), st);
        this.look = (ModeSetting)this.own(new ModeSetting<HudLook.Mode>("chat.look", "Look", "The island's own look, or the chat's own corner radius, border and glass.", HudLook.Mode.class, HudLook.Mode.SAME).visibleWhen(ChatElement.and(themed, bgOn)), st);
        BooleanSupplier custom = ChatElement.and(ChatElement.and(themed, bgOn), new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return ChatElement.this.look.get() == HudLook.Mode.CUSTOM;
            }
        });
        this.radius = (SliderSetting)this.own(new SliderSetting("chat.radius", "Corner Radius", "How round its corners are.", 0.0, 6.0, 4.0, 0.5).visibleWhen(custom), st);
        this.border = (BooleanSetting)this.own(new BooleanSetting("chat.border", "Border", "A thin outline.", true).visibleWhen(custom), st);
        this.glass = (ModeSetting)this.own(new ModeSetting<WaterMarkModule.GlassMode>("chat.glass", "Glass", "Frosted glass behind it (from the frame's one shared blur).", WaterMarkModule.GlassMode.class, WaterMarkModule.GlassMode.AUTO).visibleWhen(custom), st);
        this.glint = (ModeSetting)this.own(((ModeSetting)new ModeSetting<HudLook.Glint>("chat.glint", "Glint", "The island's glint, in sync with it (off by default: the chat is read a lot).", HudLook.Glint.class, HudLook.Glint.OFF).visibleWhen(ChatElement.and(themed, bgOn))).keywords("shine"), st);
        String tx = "Text";
        this.font = (ModeSetting)this.own(new ModeSetting<ScoreboardElement.Font>("chat.font", "Font", "Minecraft's font or the mod's (the input line keeps Minecraft's, so the cursor lands where you click).", ScoreboardElement.Font.class, ScoreboardElement.Font.MOD).keywords("mod font"), tx);
        this.shadow = this.own(new BooleanSetting("chat.shadow", "Text Shadow", "A drop shadow under the text (vanilla has one; always on without a background).", true), tx);
        this.spacing = this.own(new SliderSetting("chat.spacing", "Line Spacing", "Extra room between lines (the chat's height setting still decides how tall it is).", 0.0, 4.0, 1.0, 0.5).unit(" px"), tx);
        String io = "Input and Scrollbar";
        this.typingBar = (ModeSetting)this.own(((ModeSetting)new ModeSetting<TypingBar>("chat.typingBar", "Typing Bar", "Where the line you type in goes: the chat box's own bottom row (as wide as the chat, with an accent caret; no dark bar across the screen), or Minecraft's full-width bar.", TypingBar.class, TypingBar.IN_BOX).visibleWhen(themed)).keywords("input", "input box", "input line", "typing", "text box", "caret", "black bar"), io);
        this.input = (BooleanSetting)this.own(new BooleanSetting("chat.input", "Themed Input Line", "Replaced by Typing Bar.", true).nested(), io);
        this.scrollbar = (BooleanSetting)this.own(((BooleanSetting)new BooleanSetting("chat.scrollbar", "Themed Scrollbar", "A thin scrollbar you can drag (off: vanilla's).", true).visibleWhen(themed)).keywords("scroll"), io);
        String sz = "Size";
        this.width = (SliderSetting)this.own(new SliderSetting("chat.width", "Width", "How wide the chat box is, in GUI pixels: from 100 to the screen's width (Minecraft's own setting stops at 320). Messages wrap to it at once, old ones too.", 100.0, 4000.0, 320.0, 1.0).unit(" px").trackMax(new DoubleSupplier(){

            @Override
            public double getAsDouble() {
                return ChatElement.this.maxWidth();
            }
        }).keywords("chat width", "wide", "wider", "narrow"), sz);
        this.heightClosed = this.own(this.heightSetting("chat.heightClosed", "Height When Closed", "How tall the chat is while you aren't typing, in GUI pixels (Minecraft's own setting stops at 180).", 90.0), sz);
        this.heightOpen = this.own(this.heightSetting("chat.heightOpen", "Height When Open", "How tall the chat is while you type, in GUI pixels, up to the screen's height.", 180.0), sz);
        this.sizeTaken = (BooleanSetting)this.own(new BooleanSetting("chat.sizeTaken", "Size Taken Over", "Whether Width and the heights started from Minecraft's chat settings.", false).nested(), sz);
        this.animate = (BooleanSetting)this.own(new BooleanSetting("chat.animate", "Animations", "Opening and closing, new messages sliding in, fading, smooth scrolling and replaced messages crossfading.", true).keywords("animation", "open", "close", "slide"), "Animations");
        String ex = "Extras";
        this.timestamps = (BooleanSetting)this.own(new BooleanSetting("chat.timestamps", "Timestamps", "A dim time before each message.", false).keywords("time", "clock"), ex);
        this.clock = (ModeSetting)this.own(new ModeSetting<Clock>("chat.clock", "Clock", "How the time is written.", Clock.class, Clock.H24).visibleWhen(ChatElement.on(this.timestamps)), ex);
        this.stack = (BooleanSetting)this.own(new BooleanSetting("chat.stack", "Stack Repeats", "The same message several times in a row shows once, with \"\u00d73\".", false).keywords("spam", "repeat", "duplicate", "compact"), ex);
        this.mentions = (BooleanSetting)this.own(new BooleanSetting("chat.mentions", "Mention Highlight", "Messages with your name get an accent bar and a soft tint.", false).keywords("ping", "name", "highlight"), ex);
        this.newPill = (BooleanSetting)this.own(new BooleanSetting("chat.newPill", "New Messages Pill", "Scrolled up when new messages come: a pill says so; click it to jump down.", false).keywords("unread", "jump"), ex);
        String la = "Layout";
        this.scale = (SliderSetting)this.own(new SliderSetting("chat.scale", "Size", "How big the chat is, on top of Minecraft's own Chat Text Size and Width (Move HUD's scroll wheel sets it too).", 0.5, 2.0, 1.0, 0.05).unit("\u00d7").keywords("scale", "size", "bigger", "smaller"), la);
        this.position = this.own(new HudPosition("chat.position", "Chat Position"), la);
    }

    private SliderSetting heightSetting(String id, String name, String description, double def) {
        final SliderSetting s = new SliderSetting(id, name, description, 20.0, 4000.0, def, 1.0).unit(" px");
        s.info(new Supplier<String>(){

            @Override
            public String get() {
                return "\u2248 " + ChatElement.this.linesIn(s.getFloat()) + " lines";
            }
        }, null).trackMax(new DoubleSupplier(){

            @Override
            public double getAsDouble() {
                return ChatElement.this.maxHeight();
            }
        });
        return (SliderSetting)s.keywords("chat height", "tall", "taller", "lines");
    }

    int linesIn(float height) {
        return Math.max(1, (int)(height / (9.0f + this.spacing.getFloat())));
    }

    private double maxWidth() {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71443_c <= 0 || mc.field_71440_d <= 0) {
            return Double.NaN;
        }
        ScaledResolution res = new ScaledResolution(mc);
        return Math.max(100.0, Math.floor(((double)res.func_78326_a() - 4.0) / Math.max(0.05, this.scale.get())));
    }

    private double maxHeight() {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71443_c <= 0 || mc.field_71440_d <= 0) {
            return Double.NaN;
        }
        ScaledResolution res = new ScaledResolution(mc);
        double s = Math.max(0.05, (double)mc.field_71474_y.field_96691_E) * Math.max(0.05, this.scale.get());
        return Math.max(20.0, Math.floor((double)((float)res.func_78328_b() - 34.0f) / s));
    }

    @Override
    public void afterLoad() {
        this.reshaped = false;
        if (!this.input.get()) {
            this.typingBar.set(TypingBar.FULL_WIDTH);
            this.input.set(true);
            this.reshaped = true;
        }
        if (!this.sizeTaken.get()) {
            GameSettings gs = Minecraft.func_71410_x().field_71474_y;
            if (gs != null) {
                this.width.set(GuiNewChat.func_146233_a((float)gs.field_96692_F));
                this.heightClosed.set(GuiNewChat.func_146243_b((float)gs.field_96693_G));
                this.heightOpen.set(GuiNewChat.func_146243_b((float)gs.field_96694_H));
            }
            this.sizeTaken.set(true);
        }
    }

    @Override
    public boolean reshapedOnLoad() {
        return this.reshaped;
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

    boolean hooksIn() {
        if (this.hooksIn == null) {
            this.hooksIn = UiHooks.installed("chatDraw", GuiNewChat.class) && UiHooks.installed("chatHit", GuiNewChat.class) && UiHooks.installed("chatScroll", GuiNewChat.class);
            if (!this.hooksIn.booleanValue()) {
                FuriahsVisuals.LOG.warn("UI: the chat hooks are missing (another mod changed GuiNewChat); the chat stays vanilla");
            }
        }
        return this.hooksIn;
    }

    private boolean inputHooksIn() {
        if (this.inputHooksIn == null) {
            this.inputHooksIn = UiHooks.installed("chatInput", GuiChat.class) && UiHooks.installed("chatInputBg", GuiChat.class) && UiHooks.installed("chatTextBefore", GuiChat.class) && UiHooks.installed("chatTextAfter", GuiChat.class) && UiHooks.installed("chatInit", GuiChat.class);
        }
        return this.inputHooksIn;
    }

    public boolean active() {
        return this.on() && this.hooksIn() && !LabyCompat.advancedChat();
    }

    public void fail() {
        this.failed = true;
        this.abortInput();
    }

    public void abortInput() {
        if (this.edgeFade) {
            Ui.endFadeX();
            this.edgeFade = false;
        }
        if (this.movedField != null) {
            AccessorGuiTextField acc = (AccessorGuiTextField)this.movedField;
            acc.setFvCursorCounter(this.savedCounter);
            acc.setFvEnabledColor(this.savedColor);
            this.movedField = null;
        }
        if (this.textMoved) {
            GlStateManager.func_179121_F();
            this.textMoved = false;
        }
    }

    @Override
    public String notice() {
        if (this.failed) {
            return "The chat ran into a problem and is vanilla until the game restarts (the log says more).";
        }
        if (!this.hooksIn()) {
            return "The chat can't be restyled here: another mod changed how Minecraft draws it, so it stays vanilla.";
        }
        if (LabyCompat.advancedChat()) {
            return "LabyMod's Advanced Chat draws the chat here, so this stays off. To use it, turn Advanced Chat off in LabyMod's settings.";
        }
        if (LabyCompat.present()) {
            return "With LabyMod, the messages are restyled; where LabyMod shows its own chat screen, its typing bar stays LabyMod's.";
        }
        return null;
    }

    ChatRenderer.Style style() {
        ChatRenderer.Style s = this.style;
        s.themed = this.kind.get() == ScoreboardElement.Kind.THEMED;
        s.modFont = this.font.get() == ScoreboardElement.Font.MOD;
        s.shadow = this.shadow.get();
        s.background = this.background.get().ordinal();
        s.spacing = this.spacing.getFloat();
        s.bgOpacity = this.opacity.getFloat();
        s.themedScrollbar = this.scrollbar.get();
        s.timestamps = this.timestamps.get();
        s.twelveHour = this.clock.get() == Clock.H12;
        s.stack = this.stack.get();
        s.mentions = this.mentions.get();
        s.newPill = this.newPill.get();
        Minecraft mc = Minecraft.func_71410_x();
        s.myName = mc.field_71439_g != null ? mc.field_71439_g.func_70005_c_() : mc.func_110432_I().func_111285_a();
        s.names = this.module.nametag() != null && this.module.nametag().colorsTabAndChat() ? this.module.nametag() : null;
        return s;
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
        return this.kind.get() == ScoreboardElement.Kind.THEMED && this.background.get() != Background.NONE && this.hudLook.glass && this.renderer.visible() && this.active();
    }

    @Override
    public void applyTheme() {
        this.kind.set(ScoreboardElement.Kind.THEMED);
        this.font.set(ScoreboardElement.Font.MOD);
    }

    @Override
    public void onRenderOverlay(float partialTicks) {
        this.partialTicks = partialTicks;
    }

    public void eventPosition(int x, int y) {
        this.eventX = x;
        this.eventY = y;
        this.eventFresh = true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean draw(GuiNewChat chat, int updateCounter) {
        float dt;
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71474_y.field_74343_n == EntityPlayer.EnumChatVisibility.HIDDEN) {
            this.lastDraw = 0L;
            return false;
        }
        long t0 = System.nanoTime();
        long now = ClientClock.nanos();
        float f = dt = this.lastDraw == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastDraw) / 1.0E9f);
        if (this.lastDraw == 0L || now - this.lastDraw > 1000000000L) {
            this.renderer.clear();
            dt = 0.0f;
        }
        this.lastDraw = now;
        ScaledResolution res = new ScaledResolution(mc);
        float sf = res.func_78325_e();
        float ex = this.eventFresh ? this.eventX : 0.0f;
        float ey = this.eventFresh ? this.eventY : (float)res.func_78328_b() - 48.0f;
        this.eventFresh = false;
        ChatRenderer.Frame f2 = this.frame;
        this.measure(f2, res);
        f2.open = chat.func_146241_e() || HudEditor.isOpen();
        f2.ticks = (float)updateCounter + this.partialTicks;
        f2.opacity = mc.field_71474_y.field_74357_r * 0.9f + 0.1f;
        f2.colors = mc.field_71474_y.field_74344_o;
        boolean rowWanted = f2.rowFull > 0.0f && (this.typingHere(mc) || HudEditor.isOpen());
        float speed = this.speed();
        f2.rowIn = this.rowT = speed <= 0.0f ? (rowWanted ? 1.0f : 0.0f) : Easing.clamp01(this.rowT + (rowWanted ? dt * speed / 0.18f : -dt * speed / 0.15f));
        f2.row = f2.rowFull * Easing.outCubic(this.rowT);
        ChatRenderer.Style st = this.style();
        this.place(f2, st, ex, ey, res, chat.func_146241_e(), dt, false);
        this.rowX = f2.left;
        this.rowY = f2.bottom + ChatRenderer.rowTop() * f2.scale;
        this.rowW = ChatRenderer.openBox(st, f2)[0] * f2.scale;
        this.lastSf = sf;
        this.lastScale = f2.scale;
        this.lastLeft = f2.left;
        this.lastBottom = f2.bottom;
        List<ChatLine> lines = ((AccessorGuiNewChat)chat).getFvChatLines();
        this.renderer.sync(lines, st, updateCounter, System.currentTimeMillis(), ClientClock.millis());
        float savedPx = Ui.px;
        float savedOffset = Ui.offsetY;
        boolean overItems = this.position.moved();
        if (overItems) {
            GlStateManager.func_179097_i();
        }
        GlStateManager.func_179094_E();
        try {
            GlStateManager.func_179109_b((float)(-ex), (float)(-ey + f2.bottom), (float)0.0f);
            GlStateManager.func_179152_a((float)f2.scale, (float)f2.scale, (float)1.0f);
            Ui.px = sf * f2.scale;
            Ui.offsetY = f2.bottom / f2.scale;
            boolean clip = this.renderer.wantsClip();
            if (clip) {
                Ui.beginFrame();
            } else {
                Ui.beginFrameQuick(HudGl.program());
            }
            GlStateManager.func_179118_c();
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
            GlStateManager.func_179098_w();
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            try {
                if (chat.func_146241_e()) {
                    this.hover(mc);
                }
                HudLook l = this.updateLook(this.hudLook, Ui.px, dt);
                this.renderer.draw(st, f2, l, dt, this.speed(), l.colors.accent, clip);
                this.drawGhost(mc);
            }
            finally {
                Ui.endFrame();
            }
        }
        finally {
            Ui.px = savedPx;
            Ui.offsetY = savedOffset;
            GlStateManager.func_179121_F();
            GlStateManager.func_179098_w();
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
            GlStateManager.func_179118_c();
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            if (overItems) {
                GlStateManager.func_179126_j();
            }
            this.cost.add(System.nanoTime() - t0);
        }
        return true;
    }

    private void measure(ChatRenderer.Frame f, ScaledResolution res) {
        Minecraft mc = Minecraft.func_71410_x();
        float size = this.scale.getFloat();
        f.scale = Math.max(0.05f, mc.field_71474_y.field_96691_E) * size;
        f.chatWidth = Math.max(20.0f, Math.min(this.width.getFloat() * size, (float)res.func_78326_a() - 4.0f));
        float maxH = Math.max(20.0f, ((float)res.func_78328_b() - 34.0f) / f.scale);
        f.heightOpen = Math.min(this.heightOpen.getFloat(), maxH);
        f.heightClosed = Math.min(this.heightClosed.getFloat(), maxH);
        f.rowFull = this.rowInBox() ? 13.0f / f.scale : 0.0f;
    }

    private void place(ChatRenderer.Frame f, ChatRenderer.Style st, float ex, float ey, ScaledResolution res, boolean typing, float dt, boolean dry) {
        float speed;
        float target;
        float sw = res.func_78326_a();
        float sh = res.func_78328_b();
        float[] box = ChatRenderer.openBox(st, f);
        float bw = box[0] * f.scale;
        float above = box[1] * f.scale;
        float bh = (box[1] + box[2]) * f.scale;
        boolean moved = this.position.moved();
        if (moved) {
            f.left = this.position.x(sw, bw);
            f.bottom = this.position.y(sh, bh) + above;
        } else {
            f.left = ex + 2.0f;
            f.bottom = ey + 20.0f;
        }
        if (dry) {
            return;
        }
        if (f.rowFull > 0.0f) {
            target = 0.0f;
            if (typing) {
                float rowTop = f.bottom + ChatRenderer.rowTop() * f.scale;
                float rowBottom = rowTop + f.rowFull * f.scale;
                float[] hb = this.hotbarRect(sw, sh);
                boolean buttons = this.typingHere(Minecraft.func_71410_x());
                for (int pass = 0; pass < 4; ++pass) {
                    boolean more = false;
                    for (int i = -1; i < (buttons ? this.screenButtonCount : 0); ++i) {
                        float[] o = i < 0 ? hb : this.screenButtons[i];
                        float t = rowTop - target;
                        float b = rowBottom - target;
                        if (!(f.left < o[0] + o[2]) || !(f.left + bw > o[0]) || !(b > o[1] - 2.0f) || !(t < o[1] + o[3])) continue;
                        target += b - (o[1] - 2.0f);
                        more = true;
                    }
                    if (more) {
                        continue;
                    }
                    break;
                }
            }
        } else {
            float f2 = target = typing && moved ? Math.max(0.0f, f.bottom - (sh - 28.0f)) : 0.0f;
        }
        if ((speed = this.speed()) <= 0.0f || !this.lift.isStarted()) {
            this.lift.snap(target);
        } else {
            this.lift.update(target, 26.0f * speed, dt);
        }
        f.bottom -= this.lift.value;
        this.lastBox[0] = f.left;
        this.lastBox[1] = f.bottom - above;
        this.lastBox[2] = bw;
        this.lastBox[3] = bh;
    }

    private float[] hotbarRect(float sw, float sh) {
        float[] b;
        float[] fArray = b = this.module.itemHud() != null && this.module.itemHud().on() ? this.module.itemHud().boundsGui() : null;
        if (b != null) {
            return b;
        }
        Minecraft mc = Minecraft.func_71410_x();
        float tall = mc.field_71442_b != null && mc.field_71442_b.func_78755_b() ? 29.0f : 22.0f;
        return new float[]{(float)((int)sw / 2) - 91.0f, sh - tall, 182.0f, tall};
    }

    boolean rowInBox() {
        return this.typingBar.get() == TypingBar.IN_BOX && this.kind.get() == ScoreboardElement.Kind.THEMED && this.inputHooksIn();
    }

    private boolean typingHere(Minecraft mc) {
        return this.ourField != null && this.fieldScreen != null && mc.field_71462_r == this.fieldScreen && this.fieldSeen == this.ourField;
    }

    public float[] typingRow() {
        boolean open;
        Minecraft mc = Minecraft.func_71410_x();
        boolean bl = open = this.rowInBox() && this.typingHere(mc);
        if (!open && this.rowT <= 0.01f || this.lastDraw == 0L || ClientClock.nanos() - this.lastDraw > 250000000L) {
            return null;
        }
        return new float[]{this.rowX, this.rowY, this.rowX + this.rowW, this.rowY + 13.0f};
    }

    public float[] boundsGui() {
        if (this.lastDraw == 0L || ClientClock.nanos() - this.lastDraw > 250000000L) {
            return null;
        }
        return (float[])this.lastBox.clone();
    }

    public void placeGui(float left, float top, float w, float h, float sw, float sh) {
        this.position.place(left, top, w, h, sw, sh);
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
        this.width.reset();
        this.heightOpen.reset();
    }

    public float[] resizeGui(float left, float bottom, float w, float h, boolean changeW, boolean changeH, float sw, float sh) {
        Minecraft mc = Minecraft.func_71410_x();
        ScaledResolution res = new ScaledResolution(mc);
        ChatRenderer.Frame f = new ChatRenderer.Frame();
        this.measure(f, res);
        float size = Math.max(0.05f, this.scale.getFloat());
        if (changeW) {
            this.width.set(Math.round(Math.min(w, sw - left - 1.0f) / size - 4.0f * f.scale / size));
        }
        if (changeH) {
            this.height(f, Math.min(h, bottom - 1.0f));
        }
        this.measure(f, res);
        ChatRenderer.Style st = this.style();
        float[] box = ChatRenderer.openBox(st, f);
        float bw = box[0] * f.scale;
        float bh = (box[1] + box[2]) * f.scale;
        this.position.place(left, bottom - bh, bw, bh, sw, sh);
        return new float[]{left, bottom - bh, bw, bh};
    }

    private void height(ChatRenderer.Frame f, float h) {
        this.heightOpen.set(Math.round(h / f.scale - ChatRenderer.boxExtra(f)));
    }

    public String sizeLabel() {
        return this.width.getInt() + " \u00d7 " + this.heightOpen.getInt() + " px";
    }

    public boolean answersHits() {
        return this.active() && this.lastDraw != 0L && ClientClock.nanos() - this.lastDraw < 250000000L;
    }

    public IChatComponent hit(GuiNewChat chat, int mouseX, int mouseY) {
        Minecraft mc = Minecraft.func_71410_x();
        if (!chat.func_146241_e() || mc.field_71474_y.field_74343_n == EntityPlayer.EnumChatVisibility.HIDDEN) {
            return null;
        }
        float gx = (float)mouseX / this.lastSf;
        float gy = (float)(mc.field_71440_d - mouseY - 1) / this.lastSf;
        return this.renderer.partAt(gx / this.lastScale, (gy - this.lastBottom) / this.lastScale);
    }

    public void scroll(int amount) {
        if (!this.inSetChatLine) {
            this.renderer.scrollBy(amount);
        }
    }

    public void resetScroll() {
        this.renderer.scrollToBottom();
    }

    public void settingChatLine(boolean inside) {
        this.inSetChatLine = inside;
    }

    private float chatX(float windowX) {
        return windowX / this.lastSf / this.lastScale;
    }

    private float chatY(float windowYFromTop) {
        return (windowYFromTop / this.lastSf - this.lastBottom) / this.lastScale;
    }

    private void hover(Minecraft mc) {
        float x = this.chatX(Mouse.getX());
        float y = this.chatY(mc.field_71440_d - Mouse.getY() - 1);
        boolean themedBar = this.kind.get() == ScoreboardElement.Kind.THEMED && this.scrollbar.get();
        this.renderer.barState(themedBar && this.renderer.overBar(x, y) != 0, this.dragging);
        if (this.dragging && !Mouse.isButtonDown((int)0)) {
            this.dragging = false;
        }
        if (this.dragging) {
            this.renderer.scrollToFraction(this.renderer.fractionForThumbTop(y - this.grab));
        }
    }

    public boolean screenMouse(GuiScreen screen) {
        int bar;
        if (!this.answersHits()) {
            return false;
        }
        Minecraft mc = Minecraft.func_71410_x();
        GuiNewChat chat = mc.field_71456_v.func_146158_b();
        if (!chat.func_146241_e()) {
            this.dragging = false;
            return false;
        }
        int button = Mouse.getEventButton();
        boolean down = Mouse.getEventButtonState();
        float x = this.chatX(Mouse.getEventX());
        float y = this.chatY(mc.field_71440_d - Mouse.getEventY() - 1);
        if (this.dragging && button == 0 && !down) {
            this.dragging = false;
            return true;
        }
        if (button != 0 || !down) {
            return false;
        }
        if (this.renderer.overPill(x, y)) {
            this.renderer.scrollToBottom();
            chat.func_146240_d();
            return true;
        }
        boolean themedBar = this.kind.get() == ScoreboardElement.Kind.THEMED && this.scrollbar.get();
        int n = bar = themedBar ? this.renderer.overBar(x, y) : 0;
        if (bar == 1) {
            this.dragging = true;
            this.grab = y - this.renderer.barY;
            return true;
        }
        if (bar == 2) {
            this.grab = this.renderer.barH / 2.0f;
            this.renderer.scrollToFraction(this.renderer.fractionForThumbTop(y - this.grab));
            this.dragging = true;
            return true;
        }
        return false;
    }

    public GuiTextField initInput(GuiChat screen, GuiTextField old, int width, int height) {
        this.ourField = null;
        this.fieldScreen = null;
        if (old == null || !this.active() || !this.rowInBox() || old.func_146181_i() || Minecraft.func_71410_x().field_71462_r != screen) {
            return null;
        }
        float[] r = this.rowNow();
        Minecraft mc = Minecraft.func_71410_x();
        int fw = Math.max(24, Math.round(r[2]) - 8 - 26);
        GuiTextField f = new GuiTextField(0, mc.field_71466_p, Math.round(r[0]) + 4, Math.round(r[1] + 3.0f), fw, 12);
        f.func_146203_f(old.func_146208_g());
        f.func_146185_a(false);
        f.func_146205_d(false);
        f.func_146195_b(old.func_146206_l());
        f.func_146180_a(old.func_146179_b());
        this.ourField = f;
        this.fieldSeen = f;
        this.fieldScreen = screen;
        return f;
    }

    private float[] rowNow() {
        if (this.lastDraw != 0L && ClientClock.nanos() - this.lastDraw < 1000000000L && this.rowW > 0.0f) {
            return new float[]{this.rowX, this.rowY, this.rowW};
        }
        Minecraft mc = Minecraft.func_71410_x();
        ScaledResolution res = new ScaledResolution(mc);
        ChatRenderer.Frame f = new ChatRenderer.Frame();
        this.measure(f, res);
        ChatRenderer.Style st = this.style();
        this.place(f, st, 0.0f, (float)res.func_78328_b() - 48.0f, res, true, 0.0f, true);
        return new float[]{f.left, f.bottom + ChatRenderer.rowTop() * f.scale, ChatRenderer.openBox(st, f)[0] * f.scale};
    }

    private boolean inBox(GuiChat screen, GuiTextField field) {
        return field != null && field == this.ourField && screen == this.fieldScreen && this.active() && this.rowInBox() && Minecraft.func_71410_x().field_71462_r == screen && field.func_146176_q();
    }

    public int inputBackground(GuiChat screen, GuiTextField field, int color) {
        return this.inBox(screen, field) ? color & 0xFFFFFF : color;
    }

    public GuiTextField inputStart(GuiChat screen, GuiTextField field, int width, int height, List<GuiButton> buttons) {
        float speed;
        this.fieldSeen = field;
        if (!this.inBox(screen, field)) {
            this.inputScreen = null;
            return null;
        }
        int n = 0;
        if (buttons != null) {
            for (GuiButton b : buttons) {
                if (b == null || !b.field_146125_m || n >= this.screenButtons.length) continue;
                this.screenButtons[n++] = new float[]{b.field_146128_h, b.field_146129_i, b.func_146117_b(), 20.0f};
            }
        }
        this.screenButtonCount = n;
        GuiTextField swapped = null;
        int fw = Math.max(24, Math.round(this.rowW) - 8 - 26);
        if (fw != field.func_146200_o()) {
            GuiTextField f = new GuiTextField(0, Minecraft.func_71410_x().field_71466_p, field.field_146209_f, field.field_146210_g, fw, 12);
            f.func_146203_f(field.func_146208_g());
            f.func_146185_a(false);
            f.func_146205_d(false);
            f.func_146195_b(field.func_146206_l());
            f.func_146180_a(field.func_146179_b());
            f.func_146190_e(field.func_146198_h());
            f.func_146199_i(field.func_146186_n());
            this.ourField = f;
            this.fieldSeen = f;
            field = f;
            swapped = f;
        }
        long now = ClientClock.nanos();
        if (screen != this.inputScreen) {
            this.inputScreen = screen;
            this.inputSince = now;
        }
        this.inputT = (speed = this.speed()) <= 0.0f ? 1.0f : Easing.clamp01((float)(now - this.inputSince) / 1.0E9f * speed / 0.18f);
        field.field_146209_f = Math.round(this.rowX) + 4;
        field.field_146210_g = Math.round(this.rowY + 3.0f);
        AccessorGuiTextField acc = (AccessorGuiTextField)field;
        String text = field.func_146179_b();
        int from = Math.max(0, Math.min(text.length(), acc.getFvLineScrollOffset()));
        this.ghostText = Minecraft.func_71410_x().field_71466_p.func_78269_a(text.substring(from), field.func_146200_o());
        this.ghostX = field.field_146209_f;
        this.ghostY = field.field_146210_g;
        return swapped;
    }

    private static void restoreScreenState() {
        GlStateManager.func_179098_w();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    public void inputText(GuiChat screen, GuiTextField field, boolean before) {
        if (before) {
            this.abortInput();
            if (!this.inBox(screen, field)) {
                return;
            }
            AccessorGuiTextField acc = (AccessorGuiTextField)field;
            this.savedCounter = acc.getFvCursorCounter();
            this.savedColor = acc.getFvEnabledColor();
            this.movedField = field;
            acc.setFvCursorCounter(6);
            float e = Easing.outCubic(this.inputT);
            if (e < 1.0f) {
                int alpha = Math.max(4, Math.round((float)(this.savedColor >>> 24 == 0 ? 255 : this.savedColor >>> 24) * e));
                acc.setFvEnabledColor(alpha << 24 | this.savedColor & 0xFFFFFF);
                GlStateManager.func_179094_E();
                GlStateManager.func_179109_b((float)0.0f, (float)((1.0f - e) * 5.0f), (float)0.0f);
                this.textMoved = true;
            }
            if (field.func_146207_c().isEmpty()) {
                String text = field.func_146179_b();
                int from = acc.getFvLineScrollOffset();
                if (from >= 0 && from <= text.length()) {
                    boolean cutRight;
                    String shown = Minecraft.func_71410_x().field_71466_p.func_78269_a(text.substring(from), field.func_146200_o());
                    boolean cutLeft = from > 0;
                    boolean bl = cutRight = from + shown.length() < text.length();
                    if (cutLeft || cutRight) {
                        float sf = new ScaledResolution(Minecraft.func_71410_x()).func_78325_e();
                        float l = (float)field.field_146209_f * sf;
                        float r = (float)(field.field_146209_f + field.func_146200_o()) * sf;
                        this.edgeFade = Ui.beginFadeX(l, cutLeft ? 8.0f * sf : 0.0f, r, cutRight ? 8.0f * sf : 0.0f);
                    }
                }
            }
            return;
        }
        boolean themed = this.movedField == field && this.inBox(screen, field);
        float slide = this.textMoved ? (1.0f - Easing.outCubic(this.inputT)) * 5.0f : 0.0f;
        this.abortInput();
        if (themed) {
            this.drawCaret(field, (AccessorGuiTextField)field, slide);
            this.drawCounter(field);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawCounter(GuiTextField field) {
        int max;
        int n = field.func_146179_b().length();
        if (n < (max = field.func_146208_g()) - 20) {
            return;
        }
        Minecraft mc = Minecraft.func_71410_x();
        float sf = new ScaledResolution(mc).func_78325_e();
        float savedPx = Ui.px;
        float savedOffset = Ui.offsetY;
        Ui.px = sf;
        Ui.offsetY = 0.0f;
        Ui.beginFrameQuick(HudGl.program());
        try {
            HudLook l = this.updateLook(this.hudLook, sf, 0.0f);
            String s = n + "/" + max;
            float size = 6.6f;
            float x = this.rowX + this.rowW - 4.0f - Ui.width(s, size);
            int color = n >= max ? l.colors.accent | 0xFF000000 : ColorUtil.withAlpha(l.colors.text, 0.55f);
            Ui.textMiddle(s, x, this.rowY + 6.5f, size, ColorUtil.mulAlpha(color, Easing.outCubic(this.inputT)), false);
        }
        finally {
            Ui.endFrame();
            Ui.px = savedPx;
            Ui.offsetY = savedOffset;
            ChatElement.restoreScreenState();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawCaret(GuiTextField field, AccessorGuiTextField acc, float slide) {
        float t;
        if (!field.func_146206_l()) {
            return;
        }
        Minecraft mc = Minecraft.func_71410_x();
        FontRenderer fr = mc.field_71466_p;
        String text = field.func_146179_b();
        int from = acc.getFvLineScrollOffset();
        int cursor = field.func_146198_h();
        if (from < 0 || from > text.length()) {
            return;
        }
        String shown = fr.func_78269_a(text.substring(from), field.func_146200_o());
        int j = cursor - from;
        if (j < 0 || j > shown.length()) {
            return;
        }
        long now = ClientClock.nanos();
        if (!text.equals(this.lastText) || cursor != this.lastCursor) {
            this.lastText = text;
            this.lastCursor = cursor;
            this.caretMoved = now;
        }
        float blink = (t = (float)(now - this.caretMoved) / 1.0E9f) < 0.5f ? 1.0f : Easing.smoothstep(0.2f, 0.8f, 0.5f + 0.5f * (float)Math.cos((double)(t - 0.5f) * Math.PI * 2.0 / (double)1.06f));
        float sf = new ScaledResolution(mc).func_78325_e();
        float savedPx = Ui.px;
        float savedOffset = Ui.offsetY;
        Ui.px = sf;
        Ui.offsetY = 0.0f;
        Ui.beginFrameQuick(HudGl.program());
        try {
            HudLook l = this.updateLook(this.hudLook, sf, 0.0f);
            float w = Math.max(1.0f, (float)Math.round(sf * 0.5f)) / sf;
            float x = (float)(field.field_146209_f + fr.func_78256_a(shown.substring(0, j))) - (j > 0 ? 0.25f : 0.0f);
            float y = (float)field.field_146210_g - 1.0f + slide;
            int color = ColorUtil.mulAlpha(l.colors.accent | 0xFF000000, blink * Easing.outCubic(this.inputT));
            Ui.roundRect(x, y, w, 10.0f, w / 2.0f, color);
        }
        finally {
            Ui.endFrame();
            Ui.px = savedPx;
            Ui.offsetY = savedOffset;
            ChatElement.restoreScreenState();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawGhost(Minecraft mc) {
        boolean screenUp;
        boolean bl = screenUp = this.inputScreen != null && mc.field_71462_r == this.inputScreen;
        if (screenUp) {
            return;
        }
        this.inputScreen = null;
        if (this.rowT <= 0.01f || this.ghostText.isEmpty() || this.typingHere(mc)) {
            return;
        }
        GlStateManager.func_179094_E();
        GlStateManager.func_179152_a((float)(1.0f / this.frame.scale), (float)(1.0f / this.frame.scale), (float)1.0f);
        GlStateManager.func_179109_b((float)0.0f, (float)(-this.frame.bottom), (float)0.0f);
        try {
            int alpha = Math.round(255.0f * this.rowT * this.rowT * this.rowT);
            if (alpha >= 4) {
                mc.field_71466_p.func_175063_a(this.ghostText, (float)this.ghostX, (float)this.ghostY, alpha << 24 | 0xE0E0E0);
                GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
                GlStateManager.func_179147_l();
                GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
            }
        }
        finally {
            GlStateManager.func_179121_F();
        }
    }

    public float inputClearance() {
        return 17.0f;
    }

    @Override
    public void onWorldChange() {
        this.dragging = false;
    }

    public void previewTestForTest(int button) {
        if (this.lastPreview != null) {
            this.lastPreview.test(button);
        }
    }

    public String typingForTest() {
        float[] r;
        Minecraft mc = Minecraft.func_71410_x();
        StringBuilder sb = new StringBuilder("typing bar ").append(this.typingBar.get().name());
        ScaledResolution res = new ScaledResolution(mc);
        sb.append(", screen ").append(res.func_78326_a()).append(" x ").append(res.func_78328_b());
        sb.append(String.format(Locale.ROOT, ", chat %.0f wide, view %.0f open / %.0f closed (chat units, scale %.2f)", Float.valueOf(this.frame.chatWidth), Float.valueOf(this.frame.heightOpen), Float.valueOf(this.frame.heightClosed), Float.valueOf(this.frame.scale)));
        if (!(mc.field_71462_r instanceof GuiChat)) {
            return sb.append(", chat closed, row in ").append(String.format(Locale.ROOT, "%.2f", Float.valueOf(this.rowT))).toString();
        }
        GuiChat screen = (GuiChat)mc.field_71462_r;
        GuiTextField f = this.fieldSeen;
        boolean ours = f != null && f == this.ourField;
        sb.append(ours ? ", the field is in the row" : ", vanilla's field");
        if (f != null) {
            sb.append(" at ").append(f.field_146209_f).append(", ").append(f.field_146210_g).append(", ").append(f.func_146200_o()).append(" wide");
            sb.append(", dark bar ").append(this.inputBackground(screen, f, Integer.MIN_VALUE) >>> 24 == 0 ? "never drawn" : "drawn");
        }
        if ((r = this.typingRow()) != null) {
            sb.append(String.format(Locale.ROOT, ", row %.1f, %.1f to %.1f, %.1f (in %.2f)", Float.valueOf(r[0]), Float.valueOf(r[1]), Float.valueOf(r[2]), Float.valueOf(r[3]), Float.valueOf(this.rowT)));
            if (f != null) {
                boolean inside = (float)f.field_146209_f >= r[0] && (float)(f.field_146209_f + f.func_146200_o()) <= r[2] && (float)f.field_146210_g >= r[1] && (float)(f.field_146210_g + 8) <= r[3];
                sb.append(inside ? ", field inside the row (OK)" : ", field outside the row (FAIL)");
            }
        }
        if (f != null) {
            int n = f.func_146179_b().length();
            sb.append(", ").append(n).append(" characters, scrolled by ").append(((AccessorGuiTextField)f).getFvLineScrollOffset());
            sb.append(ours && n >= f.func_146208_g() - 20 ? ", counter shown" : ", no counter");
        }
        return sb.toString();
    }

    public String stateForTest() {
        String s = "hooks " + (this.hooksIn() ? "in" : "MISSING") + ", input hooks " + (this.inputHooksIn() ? "in" : "MISSING") + ", " + this.renderer.describeForTest() + ", cost " + this.cost.describe();
        this.cost.reset();
        return s;
    }

    public int[] windowPointForTest(String clickValue) {
        float[] p = this.renderer.findForTest(clickValue);
        if (p == null) {
            return null;
        }
        Minecraft mc = Minecraft.func_71410_x();
        float gx = p[0] * this.lastScale;
        float gy = p[1] * this.lastScale + this.lastBottom;
        int wx = Math.round(gx * this.lastSf);
        int wy = mc.field_71440_d - 1 - Math.round(gy * this.lastSf);
        return new int[]{wx, wy};
    }

    public int[] pillPointForTest() {
        if (this.renderer.pillW <= 0.0f) {
            return null;
        }
        Minecraft mc = Minecraft.func_71410_x();
        float gx = (this.renderer.pillX + this.renderer.pillW / 2.0f) * this.lastScale;
        float gy = (this.renderer.pillY + this.renderer.pillH / 2.0f) * this.lastScale + this.lastBottom;
        return new int[]{Math.round(gx * this.lastSf), mc.field_71440_d - 1 - Math.round(gy * this.lastSf)};
    }

    public void clickPillForTest() {
        this.renderer.scrollToBottom();
        Minecraft.func_71410_x().field_71456_v.func_146158_b().func_146240_d();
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

    public static enum Clock implements Displayable
    {
        H24("24-hour", "13:04"),
        H12("12-hour", "1:04");

        private final String displayName;
        private final String description;

        private Clock(String displayName, String description) {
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

    public static enum TypingBar implements Displayable
    {
        IN_BOX("Part of the chat box", "The chat box's bottom row: as wide as the chat, wherever it is"),
        FULL_WIDTH("Full width (vanilla)", "Minecraft's own dark bar across the bottom of the screen");

        private final String displayName;
        private final String description;

        private TypingBar(String displayName, String description) {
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

    public static enum Background implements Displayable
    {
        PANEL("Panel", "One rounded panel behind the lines"),
        BUBBLES("Bubbles", "Each message in its own rounded bubble"),
        NONE("None", "Text only, with a shadow");

        private final String displayName;
        private final String description;

        private Background(String displayName, String description) {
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

