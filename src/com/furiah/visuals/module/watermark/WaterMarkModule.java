/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  org.lwjgl.input.Keyboard
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.Combat;
import com.furiah.visuals.core.ConfigManager;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.PresetManager;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.search.TextEdit;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.watermark.AppListSetting;
import com.furiah.visuals.module.watermark.AudioItem;
import com.furiah.visuals.module.watermark.AudioStatusWidget;
import com.furiah.visuals.module.watermark.BpsItem;
import com.furiah.visuals.module.watermark.ChatDetect;
import com.furiah.visuals.module.watermark.CitySetting;
import com.furiah.visuals.module.watermark.DiscordAvatars;
import com.furiah.visuals.module.watermark.DiscordConnectionWidget;
import com.furiah.visuals.module.watermark.DiscordItem;
import com.furiah.visuals.module.watermark.FpsItem;
import com.furiah.visuals.module.watermark.FvItem;
import com.furiah.visuals.module.watermark.IslandCheck;
import com.furiah.visuals.module.watermark.IslandDraw;
import com.furiah.visuals.module.watermark.IslandGlass;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.IslandItem;
import com.furiah.visuals.module.watermark.IslandPreviewWidget;
import com.furiah.visuals.module.watermark.IslandRenderer;
import com.furiah.visuals.module.watermark.IslandStyle;
import com.furiah.visuals.module.watermark.ModuleListWidget;
import com.furiah.visuals.module.watermark.PingItem;
import com.furiah.visuals.module.watermark.PositionPickerWidget;
import com.furiah.visuals.module.watermark.ServerItem;
import com.furiah.visuals.module.watermark.SettingsItem;
import com.furiah.visuals.module.watermark.SystemItem;
import com.furiah.visuals.module.watermark.TextItem;
import com.furiah.visuals.module.watermark.TimeItem;
import com.furiah.visuals.module.watermark.UsernameItem;
import com.furiah.visuals.module.watermark.WeatherItem;
import com.furiah.visuals.module.watermark.XyzItem;
import com.furiah.visuals.module.watermark.audio.AudioBridge;
import com.furiah.visuals.module.watermark.audio.MediaState;
import com.furiah.visuals.module.watermark.data.SystemStats;
import com.furiah.visuals.module.watermark.data.WeatherService;
import com.furiah.visuals.module.watermark.discord.DiscordClient;
import com.furiah.visuals.module.watermark.discord.DiscordEvent;
import com.furiah.visuals.module.watermark.discord.DiscordSecrets;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.NoteSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.StringListSetting;
import com.furiah.visuals.setting.WidgetSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.awt.image.RenderedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.BooleanSupplier;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

public final class WaterMarkModule
extends Module
implements PresetManager.Listener {
    static final int GREEN = -12723068;
    static final int RED = -43674;
    private static final int MAX_QUEUED = 6;
    private static final long SOURCE_CLICK_MS = 3000L;
    private static final String[] SOUND_WORDS = new String[]{"sound", "sounds", "audio", "volume", "mute", "sfx"};
    final Setting previewRow;
    final ModeSetting<Anchor> anchor;
    final Setting positionRow;
    final SliderSetting offsetX;
    final SliderSetting offsetY;
    final SliderSetting scale;
    final Setting modulesRow;
    final StringListSetting order;
    final ModeSetting<PanelColumns> panelColumns;
    final BooleanSetting panelLiveValues;
    final SliderSetting opacity;
    final ModeSetting<GlassMode> glassMode;
    final BooleanSetting outline;
    final BooleanSetting shadow;
    final BooleanSetting icons;
    final BooleanSetting separators;
    final ModeSetting<FvColor> fvColor;
    final SliderSetting fontSize;
    final ColorSetting accent;
    final ModeSetting<GradientSpread> gradients;
    final BooleanSetting glint;
    final SliderSetting glintEvery;
    final SliderSetting glintTime;
    final SliderSetting glintAngle;
    final SliderSetting glintWidth;
    final SliderSetting glintStrength;
    final ModeSetting<GlintDirection> glintDirection;
    final ModeSetting<GlintColor> glintColor;
    final SliderSetting speed;
    final BooleanSetting rollingDigits;
    final BooleanSetting notifications;
    final BooleanSetting notifySections;
    final BooleanSetting notifyPresets;
    final BooleanSetting notifyTrack;
    final BooleanSetting notifySource;
    final SliderSetting notifyDuration;
    final BooleanSetting hideF3;
    final BooleanSetting hideTab;
    final BooleanSetting showInMenus;
    final Setting audioStatus;
    final ModeSetting<SourcePref> sourcePref;
    final AppListSetting onlyApps;
    final AppListSetting ignoredApps;
    final ModeSetting<Listen> listen;
    final ModeSetting<VisStyle> visStyle;
    final BooleanSetting audioCover;
    final BooleanSetting audioVisualizer;
    final BooleanSetting audioTitle;
    final BooleanSetting audioArtist;
    final BooleanSetting audioSource;
    final BooleanSetting audioControls;
    final BooleanSetting audioProgress;
    final BooleanSetting audioHideIdle;
    final SliderSetting audioMaxWidth;
    final ModeSetting<WeatherSource> weatherSource;
    final CitySetting city;
    final ModeSetting<Units> weatherUnits;
    final Setting discordConnection;
    final BooleanSetting discordStatus;
    final BooleanSetting discordOnline;
    final BooleanSetting discordRing;
    final BooleanSetting discordMuteButton;
    final BooleanSetting discordDeafenButton;
    final BooleanSetting discordLeaveButton;
    final BooleanSetting discordDms;
    final BooleanSetting discordVoice;
    final BooleanSetting discordMentions;
    final BooleanSetting discordStreamer;
    final BooleanSetting discordQuiet;
    final BooleanSetting islandSounds;
    final SliderSetting islandVolume;
    final BooleanSetting soundDm;
    final BooleanSetting soundVoice;
    final BooleanSetting soundMentions;
    final BooleanSetting soundKill;
    final BooleanSetting soundStreak;
    final BooleanSetting soundNowPlaying;
    final BooleanSetting soundOther;
    final BooleanSetting soundClicks;
    final BooleanSetting soundWhoosh;
    final Setting discordSoundsTip;
    final FvItem fv;
    final UsernameItem user;
    final ServerItem server;
    final FpsItem fps;
    final PingItem ping;
    final BpsItem bps;
    final XyzItem xyz;
    final SystemItem system;
    final TimeItem time;
    final WeatherItem weatherItem;
    final TextItem text;
    final AudioItem audioItem;
    final DiscordItem discordItem;
    final SettingsItem gear;
    private final List<IslandItem> all = new ArrayList<IslandItem>();
    private final List<IslandItem> ordered = new ArrayList<IslandItem>();
    private int orderVersion = -1;
    private final SystemStats stats = new SystemStats();
    private final WeatherService weather = new WeatherService();
    private final AudioBridge audio = new AudioBridge(FuriahsVisuals.instance.getDataDir());
    private final DiscordClient discord = new DiscordClient(DiscordSecrets.file());
    final TextEdit discordIdField = new TextEdit(24);
    final TextEdit discordSecretField = new TextEdit(80);
    private long lastTickMs;
    private String audioConfig = "";
    private int audioConfigStamp = -1;
    private int audioSettingsVersion;
    final IslandRenderer island;
    private final ArrayDeque<Notice> queue = new ArrayDeque();
    private Notice current;
    private final ArrayDeque<Notice> held = new ArrayDeque();
    private int discordSeq;
    private boolean suppressSections;
    private String lastApp = "";
    private String lastTitle = "";
    private long audioSinceMs;
    private boolean unavailableShown;
    private boolean settingsView;
    private boolean moduleRowOpen;
    private boolean discordView;
    private ConfigManager config;
    private PresetManager presets;
    private final float[] skyLevels = new float[17];
    private boolean skyWantsLevels;
    private long sourceClickedMs;
    private String expandRequest;

    public WaterMarkModule() {
        super("watermark", "WaterMark", "A dynamic island at the top of your screen: FPS, ping, time, music and more.", true);
        final WaterMarkModule wm = this;
        this.previewRow = new WidgetSetting("preview", "Preview", "How the island looks right now."){

            @Override
            public Widget createWidget() {
                return new IslandPreviewWidget(wm);
            }
        };
        this.anchor = (ModeSetting)new ModeSetting<Anchor>("position", "Position", "Where the island sits.", Anchor.class, Anchor.TOP_CENTER).nested();
        this.positionRow = new WidgetSetting("positionPicker", "Position", "Where the island sits: click a dot."){

            @Override
            public Widget createWidget() {
                return new PositionPickerWidget(wm);
            }
        };
        this.offsetX = new SliderSetting("offsetX", "Offset X", "Moves the island away from its corner, sideways (at 1080p; scales with the screen).", -400.0, 400.0, 0.0, 1.0).unit(" px");
        this.offsetY = new SliderSetting("offsetY", "Offset Y", "Moves the island away from its edge, towards the middle (at 1080p; scales with the screen).", -40.0, 400.0, 0.0, 1.0).unit(" px");
        this.scale = new SliderSetting("scale", "Scale", "Size of the island (its own scale; Minecraft's GUI scale does not change it).", 0.5, 2.0, 1.0, 0.05).unit("\u00d7");
        this.modulesRow = new WidgetSetting("modules", "Modules", "What the island shows. Drag the handles to reorder; click a row for its options."){

            @Override
            public Widget createWidget() {
                return new ModuleListWidget(wm);
            }
        };
        this.order = (StringListSetting)new StringListSetting("order", "Order", "The order of the island's modules.", "user", "server", "fps", "ping", "bps", "xyz", "system", "time", "weather", "text", "audio", "discord").nested();
        this.panelColumns = (ModeSetting)new ModeSetting<PanelColumns>("panelColumns", "Quick Settings Panel: Columns", "With chat open, \u2699 \u203a Modules lists every module in a panel: in how many columns.", PanelColumns.class, PanelColumns.AUTO).keywords("modules panel", "quick settings panel", "columns");
        this.panelLiveValues = (BooleanSetting)new BooleanSetting("panelLiveValues", "Quick Settings Panel: Live Values", "The panel's rows show each module's value now (144 fps, 23 ms); off: a short description of each.", true).keywords("modules panel", "quick settings panel", "values");
        this.opacity = new SliderSetting("opacity", "Opacity", "How solid the island's background is.", 0.0, 1.0, 0.85, 0.05);
        this.glassMode = (ModeSetting)new ModeSetting<GlassMode>("glass", "Glass", "Frosted glass: the world shows through the island, softly blurred.", GlassMode.class, GlassMode.AUTO).keywords("blur", "frosted", "transparent");
        this.outline = new BooleanSetting("outline", "Outline", "A thin line around the island.", true);
        this.shadow = new BooleanSetting("shadow", "Shadow", "A soft shadow under the island.", true);
        this.icons = new BooleanSetting("icons", "Icons", "Small icons before the values (each module can pick its own, or none).", true);
        this.separators = new BooleanSetting("separators", "Separators", "Thin lines between the modules.", true);
        this.fvColor = new ModeSetting<FvColor>("fvColor", "FV Color", "The color of the initials.", FvColor.class, FvColor.ACCENT);
        this.fontSize = new SliderSetting("fontSize", "Font Size", "Text size (at 1080p and scale 1\u00d7; the island grows with it).", 10.0, 18.0, 13.0, 0.5);
        this.accent = new ColorSetting("accent", "Accent", "The island's accent: FV, icons and highlights.", ColorSetting.Mode.STATIC, -7635713, -45096, 1.0).skipSetAll();
        this.gradients = new ModeSetting<GradientSpread>("gradients", "Gradient Colors", "How a gradient or chroma accent or Global Color spreads over the island.", GradientSpread.class, GradientSpread.SAME);
        this.glint = new BooleanSetting("glint", "Glint", "A tilted shine sweeps across the island every few seconds.", false);
        this.glintEvery = new SliderSetting("glintEvery", "Every", "Seconds from one glint to the next.", 1.5, 30.0, 6.0, 0.5).unit(" s");
        this.glintTime = new SliderSetting("glintTime", "Sweep Time", "How long one glint takes to cross the island.", 0.3, 3.0, 0.9, 0.05).unit(" s");
        this.glintDirection = new ModeSetting<GlintDirection>("glintDirection", "Direction", "Which way the glint crosses the island.", GlintDirection.class, GlintDirection.LEFT_TO_RIGHT);
        this.glintAngle = new SliderSetting("glintAngle", "Tilt", "How far the glint leans (0 is upright).", -60.0, 60.0, 25.0, 1.0).unit("\u00b0");
        this.glintWidth = new SliderSetting("glintWidth", "Width", "How wide the glint is (at 1080p; scales with the island).", 6.0, 80.0, 22.0, 1.0).unit(" px");
        this.glintStrength = new SliderSetting("glintStrength", "Strength", "How bright the glint is.", 0.05, 1.0, 0.45, 0.05);
        this.glintColor = new ModeSetting<GlintColor>("glintColor", "Color", "The glint's color.", GlintColor.class, GlintColor.AUTO);
        this.speed = new SliderSetting("speed", "Animation Speed", "How fast the island moves and changes shape.", 0.5, 2.0, 1.0, 0.05).unit("\u00d7");
        this.rollingDigits = (BooleanSetting)new BooleanSetting("rolling", "Rolling Digits", "Changing numbers roll into place like a counter.", true).keywords("odometer", "counter");
        this.notifications = (BooleanSetting)new BooleanSetting("notifications", "Notifications", "Short messages in the island (a section switched, a preset loaded).", true).keywords("toast", "popup", "alert");
        this.notifySections = new BooleanSetting("notifySections", "Section Switched", "\"Hit Effect enabled\", \"Glow disabled\".", true);
        this.notifyPresets = new BooleanSetting("notifyPresets", "Preset Loaded", "\"Preset 'Tournament' loaded\".", true);
        this.notifyTrack = new BooleanSetting("notifyTrack", "New Song", "The title of each new song (needs the Audio module).", false);
        this.notifySource = new BooleanSetting("notifySource", "Audio Source", "\"Audio source: Chrome\" when another app starts playing.", true);
        this.notifyDuration = new SliderSetting("notifyDuration", "Notification Time", "How long each message stays.", 1.0, 6.0, 2.5, 0.1).unit(" s");
        this.hideF3 = new BooleanSetting("hideF3", "Hide with F3", "The island steps aside while the debug screen is open.", true);
        this.hideTab = new BooleanSetting("hideTab", "Hide with Tab List", "The island steps aside while you hold the player list key.", true);
        this.showInMenus = new BooleanSetting("showInMenus", "Show in Menus", "Also show the island in inventories and menus (always shown in chat).", false);
        this.audioStatus = new WidgetSetting("audioStatus", "Status", "Whether the audio helper runs."){

            @Override
            public Widget createWidget() {
                return new AudioStatusWidget(wm);
            }
        };
        this.sourcePref = new ModeSetting<SourcePref>("audioPreference", "Player", "Which player the island follows when several are open.", SourcePref.class, SourcePref.CURRENT);
        this.onlyApps = new AppListSetting(this, "audioOnlyApps", "Only These Apps", "The apps the island follows (with \"Only these apps\").", false, new String[0]);
        this.ignoredApps = new AppListSetting(this, "audioIgnored", "Ignored Apps", "Apps whose sound never moves the visualizer. Minecraft is always ignored.", true, "Discord.exe", "DiscordPTB.exe", "DiscordCanary.exe", "@system");
        this.listen = new ModeSetting<Listen>("audioListen", "Visualizer Listens To", "Which sound moves the visualizer.", Listen.class, Listen.EXCEPT_IGNORED);
        this.visStyle = new ModeSetting<VisStyle>("audioVisStyle", "Visualizer Style", "How the music is shown.", VisStyle.class, VisStyle.BARS);
        this.audioCover = new BooleanSetting("audioCover", "Cover", "The album cover or video thumbnail (center-cropped).", true);
        this.audioVisualizer = new BooleanSetting("audioVisualizer", "Visualizer", "Bars (or a pulse) moving with the sound.", true);
        this.audioTitle = new BooleanSetting("audioTitle", "Title", "The song's title.", true);
        this.audioArtist = new BooleanSetting("audioArtist", "Artist", "The artist after the title.", true);
        this.audioSource = new BooleanSetting("audioSourceBadge", "Source Badge", "Which app plays (click it with chat open to switch players).", false);
        this.audioControls = new BooleanSetting("audioControls", "Controls", "Previous, play/pause and next (click them with chat open).", true);
        this.audioProgress = new BooleanSetting("audioProgress", "Progress Line", "A thin line showing how far the song is (click it to jump).", true);
        this.audioMaxWidth = new SliderSetting("audioMaxWidth", "Max Title Width", "Longer titles scroll back and forth.", 60.0, 400.0, 180.0, 5.0).unit(" px");
        this.audioHideIdle = new BooleanSetting("audioHideIdle", "Hide When Idle", "Hide the Audio module while nothing is playing.", false);
        this.weatherSource = new ModeSetting<WeatherSource>("weatherSource", "Weather Source", "Real weather asks Open-Meteo (the only internet the mod uses); in-game needs none.", WeatherSource.class, WeatherSource.INGAME);
        this.city = new CitySetting(this, "weatherCity", "City", "Your city for real weather (never part of shared presets).");
        this.weatherUnits = new ModeSetting<Units>("weatherUnits", "Units", "Temperature units.", Units.class, Units.CELSIUS);
        this.discordConnection = new WidgetSetting("discordConnection", "Connection", "Your own Discord app: its Client ID and Client Secret, Connect, and Disconnect Discord."){

            @Override
            public Widget createWidget() {
                return new DiscordConnectionWidget(wm);
            }
        }.keywords("discord", "client id", "client secret", "connect", "disconnect", "developer portal", "application", "oauth", "redirect", "sign in", "login", "token", "rpc", "setup");
        this.discordStatus = (BooleanSetting)new BooleanSetting("discordStatus", "Voice Status", "\"\u25cf channel \u00b7 4\" while you are in a voice channel.", true).keywords("channel", "voice", "members");
        this.discordOnline = new BooleanSetting("discordOnline", "Show Online", "\"\u25cf Online\" while you are not in a voice channel.", false);
        this.discordRing = (BooleanSetting)new BooleanSetting("discordRing", "Speaking Ring", "A soft ring pulses around the logo while you speak.", true).keywords("talking", "voice activity");
        this.discordMuteButton = (BooleanSetting)new BooleanSetting("discordMute", "Mute Button", "Mute and unmute yourself (click it with chat open).", true).keywords("microphone", "mic");
        this.discordDeafenButton = (BooleanSetting)new BooleanSetting("discordDeafen", "Deafen Button", "Deafen and undeafen yourself.", true).keywords("headphones", "headset");
        this.discordLeaveButton = (BooleanSetting)new BooleanSetting("discordLeave", "Disconnect Button", "Leave the voice channel (click it twice).", true).keywords("leave", "hang up", "call");
        this.discordDms = (BooleanSetting)new BooleanSetting("discordDms", "Direct Messages", "Your DMs as notifications (click one with chat open to open it in Discord). They follow Discord's own notification settings.", true).keywords("dm", "message", "chat", "notification");
        this.discordVoice = (BooleanSetting)new BooleanSetting("discordVoice", "Voice Joins and Leaves", "\"\u2192 Alex joined\" and \"\u2190 Alex left\" for your voice channel.", true).keywords("join", "leave", "voice", "notification");
        this.discordMentions = (BooleanSetting)new BooleanSetting("discordMentions", "Server Mentions", "Messages in servers that notify you (mentions).", false).keywords("ping", "mention", "@", "notification");
        this.discordStreamer = (BooleanSetting)new BooleanSetting("discordStreamer", "Streamer Mode", "Hides names and messages: \"New direct message\".", false).keywords("privacy", "hide", "stream", "obs");
        this.discordQuiet = (BooleanSetting)new BooleanSetting("discordQuiet", "Quiet in Combat", "While you fight, Discord notifications wait and show afterwards.", true).keywords("combat", "fight", "pvp", "hold");
        this.islandSounds = (BooleanSetting)((BooleanSetting)new BooleanSetting("islandSounds", "Island Sounds", "Sounds for the island's notifications and buttons.", true).keywords(SOUND_WORDS)).preview(this.sample(Notice.Kind.SOURCE));
        this.islandVolume = (SliderSetting)((SliderSetting)new SliderSetting("islandVolume", "Island Volume", "How loud the island's sounds are.", 0.0, 100.0, 100.0, 1.0).unit("%").keywords(SOUND_WORDS)).preview(this.sample(Notice.Kind.SOURCE));
        this.soundDm = (BooleanSetting)((BooleanSetting)new BooleanSetting("soundDm", "Discord DM", "A two-tone chime for a direct message.", true).keywords(SOUND_WORDS)).preview(this.sample(Notice.Kind.DISCORD_DM));
        this.soundVoice = (BooleanSetting)((BooleanSetting)new BooleanSetting("soundVoice", "Discord Voice Joins and Leaves", "Two notes: rising when someone joins your voice channel, falling when someone leaves.", true).keywords(SOUND_WORDS)).preview(this.sample(Notice.Kind.DISCORD_VOICE));
        this.soundMentions = (BooleanSetting)((BooleanSetting)new BooleanSetting("soundMentions", "Discord Mentions", "A brighter single chime for a server mention.", true).keywords(SOUND_WORDS)).preview(this.sample(Notice.Kind.DISCORD_MENTION));
        this.discordSoundsTip = new NoteSetting("discordSoundsTip", "Discord's own sounds (messages, voice joins and leaves) still play. Turn them off in Discord's notification settings if you don't want to hear both.");
        this.soundKill = (BooleanSetting)((BooleanSetting)new BooleanSetting("soundKill", "Kill Notification", "A crisp ping over a soft thump the moment you kill a player (with Kill Effects > Island Notification).", true).keywords(SOUND_WORDS)).preview(this.sample(Notice.Kind.KILL));
        this.soundStreak = (BooleanSetting)((BooleanSetting)new BooleanSetting("soundStreak", "Streak Pitch Rise", "Each kill of a streak pings a note higher, up to \u00d75.", true).keywords(SOUND_WORDS)).preview(new Runnable(){

            @Override
            public void run() {
                WaterMarkModule.this.showSample(Notice.Kind.KILL, 3);
            }
        });
        this.soundNowPlaying = (BooleanSetting)((BooleanSetting)new BooleanSetting("soundNowPlaying", "Now Playing", "A soft pop when the island shows a new song.", false).keywords(SOUND_WORDS)).preview(this.sample(Notice.Kind.TRACK));
        this.soundOther = (BooleanSetting)((BooleanSetting)new BooleanSetting("soundOther", "Other Notifications", "A soft pop for the island's other messages, like \"Audio source: Chrome\" when it changes by itself. Notices of changes you make yourself (a section, a preset) stay silent.", true).keywords(SOUND_WORDS)).preview(this.sample(Notice.Kind.SOURCE));
        this.soundClicks = (BooleanSetting)((BooleanSetting)new BooleanSetting("soundClicks", "Island Clicks", "Clicks and switch blips for the island's buttons (with chat open).", true).keywords(SOUND_WORDS)).preview(new Runnable(){

            @Override
            public void run() {
                ModSounds.preview(Sfx.CLICK, WaterMarkModule.this.islandVolume.getFloat() / 100.0f);
            }
        });
        this.soundWhoosh = (BooleanSetting)((BooleanSetting)new BooleanSetting("soundWhoosh", "Expand Whoosh", "A very quiet whoosh when the island opens or closes its quick settings or the Discord view.", true).keywords(SOUND_WORDS)).preview(new Runnable(){

            @Override
            public void run() {
                ModSounds.preview(Sfx.WHOOSH, WaterMarkModule.this.islandVolume.getFloat() / 100.0f);
            }
        });
        this.fv = this.register(new FvItem(this), true);
        this.user = this.register(new UsernameItem(this), true);
        this.server = this.register(new ServerItem(this), true);
        this.fps = this.register(new FpsItem(this), true);
        this.ping = this.register(new PingItem(this), true);
        this.bps = this.register(new BpsItem(this), false);
        this.xyz = this.register(new XyzItem(this), false);
        this.system = this.register(new SystemItem(this), false);
        this.time = this.register(new TimeItem(this), true);
        this.weatherItem = this.register(new WeatherItem(this), false);
        this.text = this.register(new TextItem(this), false);
        this.audioItem = this.register(new AudioItem(this), false);
        this.discordItem = this.register(new DiscordItem(this), false);
        this.gear = this.register(new SettingsItem(this), true);
        this.add(this.previewRow);
        this.add(this.positionRow.group("Position"));
        this.add(this.anchor.group("Position"));
        this.add(this.offsetX.group("Position"));
        this.add(this.offsetY.group("Position"));
        this.add(this.scale.group("Position"));
        this.add(this.modulesRow.group("Modules"));
        this.add(this.order.group("Modules"));
        this.add(this.panelColumns.group("Modules"));
        this.add(this.panelLiveValues.group("Modules"));
        this.add(this.opacity.group("Style"));
        this.add(this.glassMode.group("Style"));
        this.add(this.outline.group("Style"));
        this.add(this.shadow.group("Style"));
        this.add(this.icons.group("Style"));
        this.add(this.separators.group("Style"));
        this.add(this.fvColor.group("Style"));
        this.add(this.fontSize.group("Style"));
        this.add(this.accent.group("Style"));
        this.add(this.gradients.group("Style"));
        this.add(this.glint.group("Glint"));
        BooleanSupplier glintOn = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return WaterMarkModule.this.glint.get();
            }
        };
        this.add(((Setting)this.glintEvery.group("Glint")).visibleWhen(glintOn));
        this.add(((Setting)this.glintTime.group("Glint")).visibleWhen(glintOn));
        this.add(((Setting)this.glintDirection.group("Glint")).visibleWhen(glintOn));
        this.add(((Setting)this.glintAngle.group("Glint")).visibleWhen(glintOn));
        this.add(((Setting)this.glintWidth.group("Glint")).visibleWhen(glintOn));
        this.add(((Setting)this.glintStrength.group("Glint")).visibleWhen(glintOn));
        this.add(((Setting)this.glintColor.group("Glint")).visibleWhen(glintOn));
        this.add(this.speed.group("Motion"));
        this.add(this.rollingDigits.group("Motion"));
        this.add(this.notifications.group("Motion"));
        BooleanSupplier notifyOn = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return WaterMarkModule.this.notifications.get();
            }
        };
        this.add(((Setting)this.notifySections.group("Motion")).visibleWhen(notifyOn));
        this.add(((Setting)this.notifyPresets.group("Motion")).visibleWhen(notifyOn));
        this.add(((Setting)this.notifyTrack.group("Motion")).visibleWhen(notifyOn));
        this.add(((Setting)this.notifySource.group("Motion")).visibleWhen(notifyOn));
        this.add(((Setting)this.notifyDuration.group("Motion")).visibleWhen(notifyOn));
        this.add(this.hideF3.group("Visibility"));
        this.add(this.hideTab.group("Visibility"));
        this.add(this.showInMenus.group("Visibility"));
        this.add(this.audioStatus.group("Audio"));
        this.add(this.sourcePref.group("Audio"));
        this.add(((Setting)this.onlyApps.group("Audio")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return WaterMarkModule.this.sourcePref.get() == SourcePref.ONLY;
            }
        }));
        this.add(this.ignoredApps.group("Audio"));
        this.add(this.listen.group("Audio"));
        this.add(this.visStyle.group("Audio"));
        this.add(this.audioCover.group("Audio"));
        this.add(this.audioVisualizer.group("Audio"));
        this.add(this.audioTitle.group("Audio"));
        this.add(this.audioArtist.group("Audio"));
        this.add(this.audioSource.group("Audio"));
        this.add(this.audioControls.group("Audio"));
        this.add(this.audioProgress.group("Audio"));
        this.add(this.audioMaxWidth.group("Audio"));
        this.add(this.audioHideIdle.group("Audio"));
        this.add(this.discordConnection.group("Discord"));
        this.add(this.discordStatus.group("Discord"));
        this.add(this.discordOnline.group("Discord"));
        this.add(this.discordRing.group("Discord"));
        this.add(this.discordMuteButton.group("Discord"));
        this.add(this.discordDeafenButton.group("Discord"));
        this.add(this.discordLeaveButton.group("Discord"));
        this.add(this.discordDms.group("Discord Notifications"));
        this.add(this.discordVoice.group("Discord Notifications"));
        this.add(this.discordMentions.group("Discord Notifications"));
        this.add(this.discordStreamer.group("Discord Notifications"));
        this.add(this.discordQuiet.group("Discord Notifications"));
        this.add(this.weatherSource.group("Weather"));
        this.add(((Setting)this.city.group("Weather")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return WaterMarkModule.this.weatherSource.get() == WeatherSource.REAL;
            }
        }));
        this.add(this.weatherUnits.group("Weather"));
        this.add(this.islandSounds.group("Sounds"));
        BooleanSupplier soundsOn = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return WaterMarkModule.this.islandSounds.get();
            }
        };
        this.add(((Setting)this.islandVolume.group("Sounds")).visibleWhen(soundsOn));
        this.add(((Setting)this.soundDm.group("Sounds")).visibleWhen(soundsOn));
        this.add(((Setting)this.soundVoice.group("Sounds")).visibleWhen(soundsOn));
        this.add(((Setting)this.soundMentions.group("Sounds")).visibleWhen(soundsOn));
        this.add(((Setting)this.discordSoundsTip.group("Sounds")).visibleWhen(soundsOn));
        this.add(((Setting)this.soundKill.group("Sounds")).visibleWhen(soundsOn));
        this.add(((Setting)this.soundStreak.group("Sounds")).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return WaterMarkModule.this.islandSounds.get() && WaterMarkModule.this.soundKill.get();
            }
        }));
        this.add(((Setting)this.soundNowPlaying.group("Sounds")).visibleWhen(soundsOn));
        this.add(((Setting)this.soundOther.group("Sounds")).visibleWhen(soundsOn));
        this.add(((Setting)this.soundClicks.group("Sounds")).visibleWhen(soundsOn));
        this.add(((Setting)this.soundWhoosh.group("Sounds")).visibleWhen(soundsOn));
        Runnable audioChanged = new Runnable(){

            @Override
            public void run() {
                WaterMarkModule.this.audioSettingsVersion++;
            }
        };
        for (Setting s : new Setting[]{this.sourcePref, this.onlyApps, this.ignoredApps, this.listen, this.audioVisualizer}) {
            s.addListener(audioChanged);
        }
        this.audioItem.shown.addListener(audioChanged);
        this.island = new IslandRenderer(this);
    }

    private <I extends IslandItem> I register(I item, boolean on) {
        this.all.add(item);
        if (item != null && !(item instanceof FvItem)) {
            BooleanSetting b = (BooleanSetting)new BooleanSetting("item." + item.id, item.name, item.description, on).nested();
            item.shown = this.add(b);
        }
        return item;
    }

    <S extends Setting> S registerNested(S setting) {
        setting.nested();
        return this.add(setting);
    }

    public void connect(ConfigManager config, PresetManager presets) {
        this.config = config;
        this.presets = presets;
        presets.setListener(this);
        for (final Module m : FuriahsVisuals.instance.getModules().getModules()) {
            if (m == this) continue;
            m.getEnabledSetting().addListener(new Runnable(){

                @Override
                public void run() {
                    WaterMarkModule.this.sectionSwitched(m);
                }
            });
        }
    }

    IslandDraw draw() {
        return this.island.draw();
    }

    boolean rolling() {
        return this.rollingDigits.get();
    }

    int tint(IconTint tint, IslandStyle s, float x) {
        return s.paint(tint.paint, x);
    }

    boolean gradientsAcross() {
        return this.gradients.get() == GradientSpread.ACROSS;
    }

    SystemStats stats() {
        return this.stats;
    }

    WeatherService weather() {
        return this.weather;
    }

    AudioBridge audio() {
        return this.audio;
    }

    boolean realLevels() {
        return this.audio.isRunning() && (this.audio.processLoopback() || this.listen.get() == Listen.ALL);
    }

    boolean isSettingsViewOpen() {
        return this.settingsView;
    }

    void toggleSettingsView() {
        boolean bl = this.settingsView = !this.settingsView;
        if (this.settingsView) {
            this.discordView = false;
            this.moduleRowOpen = false;
        }
        this.islandWhoosh();
    }

    void closeSettingsView() {
        this.settingsView = false;
    }

    boolean isModulesRowOpen() {
        return this.settingsView && this.moduleRowOpen;
    }

    void openModulesRow(boolean open) {
        if (open && !this.moduleRowOpen) {
            this.island.modulesPanel().reset();
        }
        if (open != this.moduleRowOpen) {
            this.islandWhoosh();
        }
        this.moduleRowOpen = open;
    }

    void openMenuAtModules(IslandItem item) {
        this.settingsView = false;
        this.moduleRowOpen = false;
        FuriahScreen.openAt(this.getId(), item == null ? null : "module:" + item.id, item == null ? "modules" : null);
    }

    @Override
    public boolean onScreenKey(GuiScreen screen) {
        if (this.isModulesRowOpen() && Keyboard.getEventKeyState() && Keyboard.getEventKey() == 1 && ChatDetect.isChat(screen)) {
            this.openModulesRow(false);
            return true;
        }
        return false;
    }

    DiscordClient discord() {
        return this.discord;
    }

    boolean isDiscordViewOpen() {
        return this.discordView;
    }

    void toggleDiscordView() {
        boolean bl = this.discordView = !this.discordView;
        if (this.discordView) {
            this.settingsView = false;
        }
        this.islandWhoosh();
    }

    void closeDiscordView() {
        if (this.discordView) {
            this.islandWhoosh();
        }
        this.discordView = false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void setAllSections(boolean on) {
        this.suppressSections = true;
        try {
            for (Module m : this.island.settingsView().sections()) {
                m.setEnabled(on);
            }
        }
        finally {
            this.suppressSections = false;
        }
        this.post(new Notice(Notice.Kind.SECTION, "section:*", on ? "All sections enabled" : "All sections disabled", on ? -12723068 : -43674, null, null));
    }

    List<IslandItem> allItems() {
        return this.all;
    }

    @Override
    public String summary() {
        int n = 0;
        for (IslandItem item : this.middleItems()) {
            if (!this.isShown(item)) continue;
            ++n;
        }
        return n + (n == 1 ? " module" : " modules");
    }

    @Override
    public boolean hasMoveHud() {
        return true;
    }

    List<IslandItem> middleItems() {
        if (this.order.version() != this.orderVersion) {
            this.orderVersion = this.order.version();
            this.ordered.clear();
            for (String id : this.order.get()) {
                IslandItem item = this.find(id);
                if (item == null || item == this.fv || item == this.gear || this.ordered.contains(item)) continue;
                this.ordered.add(item);
            }
            for (IslandItem item : this.all) {
                if (item == this.fv || item == this.gear || this.ordered.contains(item)) continue;
                this.ordered.add(item);
            }
        }
        return this.ordered;
    }

    IslandItem find(String id) {
        for (int i = 0; i < this.all.size(); ++i) {
            if (!this.all.get((int)i).id.equals(id)) continue;
            return this.all.get(i);
        }
        return null;
    }

    void moveItem(int from, int to) {
        List<IslandItem> list = this.middleItems();
        if (from < 0 || to < 0 || from >= list.size() || to >= list.size() || from == to) {
            return;
        }
        ArrayList<String> ids = new ArrayList<String>(list.size());
        for (IslandItem item : list) {
            ids.add(item.id);
        }
        ids.add(to, (String)ids.remove(from));
        this.order.set(ids);
    }

    boolean isShown(IslandItem item) {
        return item.shown == null || item.shown.get();
    }

    int accentNow(double time) {
        return this.accent.getColor(0.0f, time) | 0xFF000000;
    }

    public float[] drawPanelSwitchForColorCheck(float x, float y, float w, float h) {
        return this.island.panelSwitchForCheck(x, y, w, h);
    }

    public int panelSwitchColorForCheck() {
        return this.island.panelSwitchColor | 0xFF000000;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public float[] drawIslandForColorCheck(float x, float y, float w, float h) {
        FvItem.colorCheck = true;
        try {
            this.island.renderPreview(x, y, w, h, -10000.0f, -10000.0f);
        }
        finally {
            FvItem.colorCheck = false;
        }
        return this.island.fvBoxForCheck();
    }

    public int[] fvColorForCheck() {
        return new int[]{this.fv.lastColor | 0xFF000000, this.fvColor.get() == FvColor.ACCENT ? 1 : 0};
    }

    public int lookAccent(double time) {
        return this.accentNow(time);
    }

    public float lookOpacity() {
        return this.opacity.getFloat();
    }

    public GlassMode lookGlass() {
        return this.glassMode.get();
    }

    public boolean lookOutline() {
        return this.outline.get();
    }

    public boolean lookShadow() {
        return this.shadow.get();
    }

    public boolean glintOn() {
        return this.glint.get();
    }

    public float glintEvery() {
        return this.glintEvery.getFloat();
    }

    public float glintSweep() {
        return this.glintTime.getFloat();
    }

    public GlintDirection glintDirection() {
        return this.glintDirection.get();
    }

    public float glintTilt() {
        return this.glintAngle.getFloat();
    }

    public float glintWidth() {
        return this.glintWidth.getFloat();
    }

    public float glintStrength() {
        return this.glintStrength.getFloat();
    }

    public GlintColor glintColor() {
        return this.glintColor.get();
    }

    Minecraft mc() {
        return Minecraft.func_71410_x();
    }

    public float[] islandBounds() {
        return this.isEnabled() ? this.island.boundsGui() : null;
    }

    public float[] islandBoundsAt(Anchor a) {
        return this.island.boundsAtGui(a);
    }

    public Anchor islandAnchor() {
        return this.anchor.get();
    }

    public void setIslandAnchor(Anchor a) {
        this.anchor.set(a);
    }

    public SliderSetting islandScale() {
        return this.scale;
    }

    public void resetIslandPlace() {
        this.anchor.reset();
        this.offsetX.reset();
        this.offsetY.reset();
        this.scale.reset();
    }

    void post(Notice n) {
        if (!this.notifications.get() || !this.isEnabled()) {
            return;
        }
        switch (n.kind) {
            case SECTION: {
                if (this.notifySections.get()) break;
                return;
            }
            case PRESET: {
                if (this.notifyPresets.get()) break;
                return;
            }
            case TRACK: {
                if (this.notifyTrack.get()) break;
                return;
            }
            case SOURCE: {
                if (this.notifySource.get()) break;
                return;
            }
            case DISCORD_DM: {
                if (this.discordDms.get()) break;
                return;
            }
            case DISCORD_MENTION: {
                if (this.discordMentions.get()) break;
                return;
            }
            case DISCORD_VOICE: {
                if (this.discordVoice.get()) break;
                return;
            }
        }
        Iterator<Notice> it = this.queue.iterator();
        while (it.hasNext()) {
            if (!it.next().key.equals(n.key)) continue;
            it.remove();
        }
        this.queue.addLast(n);
        while (this.queue.size() > 6) {
            this.queue.pollFirst();
        }
    }

    public void postKill(String text, int streak) {
        if (!this.notifications.get() || !this.isEnabled()) {
            return;
        }
        Notice n = new Notice(Notice.Kind.KILL, "kill", text, 0, IslandIcons.Icon.SKULL, null);
        Iterator<Notice> it = this.queue.iterator();
        while (it.hasNext()) {
            if (it.next().kind != Notice.Kind.KILL) continue;
            it.remove();
        }
        n.startedMs = ClientClock.millis();
        this.current = n;
        if (this.islandSounds.get() && this.soundKill.get()) {
            ModSounds.island(Sfx.KILL, WaterMarkModule.streakPitch(this.soundStreak.get() ? streak : 1), this.islandVolume.getFloat() / 100.0f);
        }
    }

    public void licenseNotice(String text, boolean ready) {
        if (!this.notifications.get() || !this.isEnabled()) {
            return;
        }
        Notice n = new Notice(Notice.Kind.INFO, "license-pack", text, ready ? -12723068 : 0, ready ? null : IslandIcons.Icon.HOURGLASS, null);
        if (this.current != null && "license-pack".equals(this.current.key)) {
            n.startedMs = ClientClock.millis();
            this.current = n;
            return;
        }
        this.post(n);
    }

    static float streakPitch(int streak) {
        float[] steps = new float[]{1.0f, 1.1892f, 1.3348f, 1.4983f, 1.7818f};
        return steps[Math.max(0, Math.min(steps.length, streak) - 1)];
    }

    Notice notice(long nowMs) {
        if (this.isModulesRowOpen()) {
            if (this.current != null) {
                this.queue.addFirst(this.current);
                this.current = null;
            }
            return null;
        }
        long duration = Math.round(this.notifyDuration.get() * 1000.0);
        if (this.current != null && nowMs - this.current.startedMs < duration) {
            return this.current;
        }
        this.current = this.queue.pollFirst();
        if (this.current != null) {
            this.current.startedMs = nowMs;
            this.playShown(this.current);
        }
        return this.current;
    }

    private void playShown(Notice n) {
        if (n.sound == null || n.silent) {
            return;
        }
        float volume = this.islandVolume.getFloat() / 100.0f;
        if (n.preview) {
            ModSounds.preview(n.sound, n.pitch, volume);
        } else if (this.islandSounds.get() && this.soundOn(n.kind)) {
            ModSounds.island(n.sound, n.pitch, volume);
        }
    }

    private boolean soundOn(Notice.Kind kind) {
        switch (kind) {
            case DISCORD_DM: {
                return this.soundDm.get();
            }
            case DISCORD_MENTION: {
                return this.soundMentions.get();
            }
            case DISCORD_VOICE: {
                return this.soundVoice.get();
            }
            case KILL: {
                return this.soundKill.get();
            }
            case TRACK: {
                return this.soundNowPlaying.get();
            }
        }
        return this.soundOther.get();
    }

    void islandClick() {
        if (this.islandSounds.get() && this.soundClicks.get()) {
            ModSounds.island(Sfx.CLICK, 1.0f, this.islandVolume.getFloat() / 100.0f);
        }
    }

    void islandToggle(boolean on) {
        if (this.islandSounds.get() && this.soundClicks.get()) {
            ModSounds.island(on ? Sfx.TOGGLE_ON : Sfx.TOGGLE_OFF, 1.0f, this.islandVolume.getFloat() / 100.0f);
        }
    }

    void islandConfirm() {
        if (this.islandSounds.get() && this.soundClicks.get()) {
            ModSounds.island(Sfx.CONFIRM, 1.0f, this.islandVolume.getFloat() / 100.0f);
        }
    }

    void islandWhoosh() {
        if (this.islandSounds.get() && this.soundWhoosh.get()) {
            ModSounds.island(Sfx.WHOOSH, 1.0f, this.islandVolume.getFloat() / 100.0f);
        }
    }

    public void accountSkinUpdated() {
        this.post(new Notice(Notice.Kind.SECTION, "account-skin", "Account skin updated", -12723068, null, null));
    }

    public void soundMuteChanged(boolean muted) {
        this.post(new Notice(Notice.Kind.INFO, "sound-mute", muted ? "Mod sounds off" : "Mod sounds on", 0, muted ? IslandIcons.Icon.SPEAKER_OFF : IslandIcons.Icon.SPEAKER, null));
    }

    public void uiNotice(String key, String text, IslandIcons.Icon icon) {
        Notice n = new Notice(Notice.Kind.INFO, "ui:" + key, text, 0, icon, null);
        if (this.current != null && this.current.key.equals(n.key) && this.notifications.get() && this.isEnabled()) {
            n.startedMs = ClientClock.millis();
            this.current = n;
            return;
        }
        this.post(n);
    }

    private Runnable sample(final Notice.Kind kind) {
        return new Runnable(){

            @Override
            public void run() {
                WaterMarkModule.this.showSample(kind, 1);
            }
        };
    }

    void showSample(Notice.Kind kind, int streak) {
        Notice n;
        switch (kind) {
            case DISCORD_DM: {
                n = new Notice(kind, "sample", "Alex: are you on tonight?", 0, IslandIcons.Icon.CHAT, null).sound(Sfx.DISCORD_DM);
                break;
            }
            case DISCORD_MENTION: {
                n = new Notice(kind, "sample", "Alex in #general: @you ready?", 0, IslandIcons.Icon.AT, null).sound(Sfx.DISCORD_MENTION);
                break;
            }
            case DISCORD_VOICE: {
                n = new Notice(kind, "sample", "\u2192 Alex joined", 0, null, null).sound(Sfx.VOICE_JOIN);
                break;
            }
            case KILL: {
                n = new Notice(kind, "sample", "Steve" + (streak > 1 ? "  \u00d7" + streak : ""), 0, IslandIcons.Icon.SKULL, null).sound(Sfx.KILL);
                n.pitch = WaterMarkModule.streakPitch(streak);
                break;
            }
            case TRACK: {
                n = new Notice(kind, "sample", "A new song  \u2014  An artist", 0, IslandIcons.Icon.NOTE, null).sound(Sfx.NOTIFY);
                break;
            }
            default: {
                n = new Notice(Notice.Kind.SOURCE, "sample", "Audio source: Chrome", 0, IslandIcons.Icon.APP, null).sound(Sfx.NOTIFY);
            }
        }
        n.preview = true;
        n.startedMs = ClientClock.millis();
        this.current = n;
        this.playShown(n);
    }

    private void clearNotices() {
        this.queue.clear();
        this.held.clear();
        this.current = null;
    }

    Notice currentNotice() {
        return this.current;
    }

    private void postDiscord(Notice n) {
        if (this.discordQuiet.get() && Combat.fighting()) {
            this.held.addLast(n);
            while (this.held.size() > 6) {
                this.held.pollFirst();
            }
            return;
        }
        this.post(n);
    }

    private void releaseHeld() {
        if (this.held.isEmpty() || this.discordQuiet.get() && Combat.fighting()) {
            return;
        }
        boolean first = true;
        while (!this.held.isEmpty()) {
            Notice n = this.held.pollFirst();
            n.silent = !first;
            first = false;
            this.post(n);
        }
    }

    private void discordEvent(DiscordEvent e) {
        boolean streamer = this.discordStreamer.get();
        switch (e.kind) {
            case DM: {
                String text = streamer || e.name.isEmpty() ? "New direct message" : e.name + ": " + WaterMarkModule.preview(e.text);
                Notice n = new Notice(Notice.Kind.DISCORD_DM, "discord-dm:" + ++this.discordSeq, text, 0, IslandIcons.Icon.CHAT, null).sound(Sfx.DISCORD_DM);
                this.openOnClick(n, e.channelId);
                this.postDiscord(n);
                break;
            }
            case MENTION: {
                String text = streamer || e.name.isEmpty() ? "New mention" : e.name + (e.where.isEmpty() ? "" : " in " + e.where) + ": " + WaterMarkModule.preview(e.text);
                Notice n = new Notice(Notice.Kind.DISCORD_MENTION, "discord-mention:" + ++this.discordSeq, text, 0, IslandIcons.Icon.AT, null).sound(Sfx.DISCORD_MENTION);
                this.openOnClick(n, e.channelId);
                this.postDiscord(n);
                break;
            }
            case JOIN: 
            case LEAVE: {
                boolean join = e.kind == DiscordEvent.Kind.JOIN;
                String who = streamer || e.name.isEmpty() ? "Someone" : e.name;
                this.postDiscord(new Notice(Notice.Kind.DISCORD_VOICE, "discord-voice:" + e.name, (join ? "\u2192 " : "\u2190 ") + who + (join ? " joined" : " left"), 0, null, null).sound(join ? Sfx.VOICE_JOIN : Sfx.VOICE_LEAVE));
                break;
            }
        }
    }

    private void openOnClick(Notice n, final String channelId) {
        if (channelId != null) {
            n.onClick(new Runnable(){

                @Override
                public void run() {
                    WaterMarkModule.this.discord.openChannel(channelId);
                }
            }, "Open in Discord");
        }
    }

    static String preview(String text) {
        String t = text.replace('\n', ' ').replace('\r', ' ').replaceAll("\\s+", " ").trim();
        return t.length() > 90 ? t.substring(0, 89).trim() + "\u2026" : t;
    }

    public void partSwitched(String id, String name, boolean on) {
        if (Minecraft.func_71410_x().field_71462_r instanceof FuriahScreen) {
            return;
        }
        this.post(new Notice(Notice.Kind.SECTION, "section:" + id, name + (on ? " enabled" : " disabled"), on ? -12723068 : -43674, null, null));
    }

    public void partOnOff(String id, String name, boolean on) {
        if (Minecraft.func_71410_x().field_71462_r instanceof FuriahScreen) {
            return;
        }
        this.post(new Notice(Notice.Kind.SECTION, "section:" + id, name + (on ? " on" : " off"), on ? -12723068 : -43674, null, null));
    }

    public void settingNotice(String id, String text) {
        if (Minecraft.func_71410_x().field_71462_r instanceof FuriahScreen) {
            return;
        }
        this.post(new Notice(Notice.Kind.SECTION, "section:" + id, text, -12723068, null, null));
    }

    private void sectionSwitched(Module m) {
        if (this.suppressSections || this.config != null && this.config.isLoading() || this.presets != null && this.presets.isApplying()) {
            return;
        }
        GuiScreen screen = Minecraft.func_71410_x().field_71462_r;
        if (screen instanceof FuriahScreen) {
            return;
        }
        boolean on = m.isEnabled();
        this.post(new Notice(Notice.Kind.SECTION, "section:" + m.getId(), m.getName() + (on ? " enabled" : " disabled"), on ? -12723068 : -43674, null, null));
    }

    @Override
    public void presetLoaded(String name, String warning) {
        this.post(new Notice(Notice.Kind.PRESET, "preset", "Preset '" + name + "' loaded", 0, IslandIcons.Icon.LAYERS, null));
        if (warning != null) {
            this.post(new Notice(Notice.Kind.INFO, "preset-warning", warning, -43674, null, warning));
        }
    }

    @Override
    public void onClientTick() {
        this.tickItems();
        boolean sys = this.isShown(this.system);
        this.stats.want(sys && this.system.wantsCpu(), sys && this.system.wantsGpu());
        if (this.isShown(this.weatherItem) && this.weatherSource.get() == WeatherSource.REAL && this.city.isSet()) {
            this.weather.tick(this.city.getLatitude(), this.city.getLongitude());
        }
        this.weather.pollCallbacks();
        this.tickAudio();
        this.tickDiscord();
        IslandCheck.tick();
        if (!this.island.isInteractive() && !IslandCheck.isRunning()) {
            this.settingsView = false;
            this.discordView = false;
        }
    }

    private void tickDiscord() {
        DiscordEvent e;
        boolean want = this.isShown(this.discordItem);
        this.discord.setWanted(want);
        while ((e = this.discord.pollEvent()) != null) {
            if (!want) continue;
            this.discordEvent(e);
        }
        this.releaseHeld();
        if (!(!this.discordView || want && this.discord.state().connected())) {
            this.discordView = false;
        }
    }

    private void tickItems() {
        this.lastTickMs = System.currentTimeMillis();
        List<IslandItem> items = this.all;
        for (int i = 0; i < items.size(); ++i) {
            IslandItem item = items.get(i);
            if (!this.isShown(item)) continue;
            item.tick();
        }
    }

    void ensureTicked() {
        if (System.currentTimeMillis() - this.lastTickMs > 100L) {
            this.tickItems();
        }
    }

    void sourceClicked() {
        this.sourceClickedMs = System.currentTimeMillis();
    }

    public void wantLevelsForSky(boolean on) {
        if (on != this.skyWantsLevels) {
            this.skyWantsLevels = on;
            ++this.audioSettingsVersion;
        }
    }

    public String musicUnavailableReason() {
        if (!this.isEnabled() || !this.isShown(this.audioItem)) {
            return "Needs the WaterMark's Audio module: turn it on in WaterMark, Modules";
        }
        if (this.audio.unavailable() != null) {
            return "The Audio module is unavailable here: " + this.audio.unavailable();
        }
        if (!this.audio.isRunning()) {
            return "Waiting for the Audio module to start";
        }
        if (this.listen.get() == Listen.ALL) {
            return "The Audio module hears all sound, Minecraft too: set Visualizer Listens To to All but Ignored";
        }
        if (!this.audio.processLoopback()) {
            return "This Windows can't leave Minecraft's sound out, so the sky can't tell the music apart";
        }
        return null;
    }

    public float musicBass() {
        if (this.musicUnavailableReason() != null || !this.audio.levels(this.skyLevels)) {
            return -1.0f;
        }
        return this.skyLevels[16];
    }

    private void tickAudio() {
        boolean settled;
        boolean want = this.isShown(this.audioItem);
        if (this.audioConfigStamp != this.audioSettingsVersion) {
            this.audioConfigStamp = this.audioSettingsVersion;
            this.audioConfig = AudioBridge.configJson(this.sourcePref.get().wire(), WaterMarkModule.keys(this.onlyApps.get()), WaterMarkModule.keys(this.ignoredApps.get()), this.listen.get().wire(), this.audioVisualizer.get() || this.skyWantsLevels);
        }
        boolean wasRunning = this.audio.isRunning();
        this.audio.tick(want, this.audioConfig);
        if (!want) {
            this.lastApp = "";
            this.lastTitle = "";
            return;
        }
        if (!wasRunning && this.audio.isRunning()) {
            this.audioSinceMs = System.currentTimeMillis();
        }
        if (this.audio.unavailable() != null && !this.unavailableShown) {
            this.unavailableShown = true;
            this.post(new Notice(Notice.Kind.INFO, "audio-unavailable", "Audio unavailable", -43674, IslandIcons.Icon.NOTE, this.audio.unavailable()).sound(Sfx.NOTIFY));
        }
        MediaState m = this.audio.media();
        if (!m.active) {
            return;
        }
        boolean bl = settled = System.currentTimeMillis() - this.audioSinceMs > 1500L;
        if (!m.app.isEmpty() && !m.app.equals(this.lastApp)) {
            if (settled && !this.lastApp.isEmpty()) {
                boolean byClick = System.currentTimeMillis() - this.sourceClickedMs < 3000L;
                this.post(new Notice(Notice.Kind.SOURCE, "source", "Audio source: " + m.app, 0, IslandIcons.Icon.APP, null).sound(byClick ? null : Sfx.NOTIFY));
            }
            this.lastApp = m.app;
        }
        if (!m.title.isEmpty() && !m.title.equals(this.lastTitle)) {
            if (settled && !this.lastTitle.isEmpty()) {
                this.post(new Notice(Notice.Kind.TRACK, "track", m.title + (m.artist.isEmpty() ? "" : "  \u2014  " + m.artist), 0, IslandIcons.Icon.NOTE, null).sound(Sfx.NOTIFY));
            }
            this.lastTitle = m.title;
        }
    }

    private static List<String> keys(List<String> names) {
        ArrayList<String> out = new ArrayList<String>(names.size());
        for (String n : names) {
            out.add("@system".equals(n) ? n : StringListSetting.appKey(n));
        }
        return out;
    }

    @Override
    public void onRenderHud(float partialTicks) {
        this.island.renderHud();
    }

    @Override
    public void onScreenDrawn(GuiScreen screen) {
        this.island.renderOverScreen(screen);
    }

    @Override
    public boolean onScreenMouse(GuiScreen screen) {
        return this.island.mouseInput(screen);
    }

    @Override
    public void onWorldChange() {
        this.bps.reset();
    }

    @Override
    protected void onEnable() {
        this.unavailableShown = false;
    }

    @Override
    protected void onDisable() {
        this.stats.stop();
        this.audio.stop();
        this.audioItem.release();
        this.discord.setWanted(false);
        this.island.discordView().avatars().release();
        this.clearNotices();
        this.settingsView = false;
        this.discordView = false;
        this.lastApp = "";
        this.lastTitle = "";
    }

    public void shutdown() {
        this.stats.stop();
        this.audio.stop();
        this.weather.shutdown();
        this.discord.shutdown();
    }

    @Override
    public int getAccentColor(double time) {
        return this.accentNow(time);
    }

    @Override
    public boolean isGroupCollapsible(String group) {
        return "Audio".equals(group) || "Weather".equals(group) || "Motion".equals(group) || "Visibility".equals(group) || "Glint".equals(group) || "Discord".equals(group) || "Discord Notifications".equals(group);
    }

    @Override
    public boolean isGroupCollapsedByDefault(String group) {
        if ("Audio".equals(group)) {
            return !this.isShown(this.audioItem);
        }
        if ("Discord".equals(group) || "Discord Notifications".equals(group)) {
            return !this.isShown(this.discordItem);
        }
        if ("Weather".equals(group)) {
            return !this.isShown(this.weatherItem);
        }
        return false;
    }

    @Override
    public String getPreviewInfo() {
        return this.island.costInfo();
    }

    @Override
    public void resetToDefaults() {
        for (Setting s : this.getSettings()) {
            if (s == this.enabled || s.isPersonal()) continue;
            s.reset();
        }
    }

    public float[] pillForTest() {
        return this.island.pillForTest();
    }

    public float costForTest() {
        return this.island.costForTest();
    }

    public float visibilityForTest() {
        return this.island.visibilityForTest();
    }

    public int layerForTest() {
        return this.island.layerForTest();
    }

    public boolean clickForTest(float x, float y) {
        return this.island.clickForTest(x, y);
    }

    public String tooltipForTest(float x, float y) {
        IslandItem.Hit h = this.island.hitForTest(x, y);
        return h == null ? null : h.tooltip;
    }

    public float[] blockForTest(String id) {
        IslandItem item = this.find(id);
        return item == null ? null : this.island.blockForTest(item);
    }

    public float[] chipForTest(int n) {
        return this.island.chipForTest(n);
    }

    public boolean glassForTest() {
        return IslandGlass.isAvailable();
    }

    public List<String> orderForTest() {
        ArrayList<String> ids = new ArrayList<String>();
        ids.add(this.fv.id);
        for (IslandItem item : this.middleItems()) {
            ids.add(item.id);
        }
        ids.add(this.gear.id);
        return ids;
    }

    public void showItemForTest(String id, boolean on) {
        IslandItem item = this.find(id);
        if (item != null && item.shown != null) {
            item.shown.set(on);
        }
    }

    public void moveItemForTest(int from, int to) {
        this.moveItem(from, to);
    }

    public void noticeForTest(String text, boolean on) {
        this.post(new Notice(Notice.Kind.SECTION, "test:" + text, text, on ? -12723068 : -43674, null, null));
    }

    public String currentNoticeForTest() {
        return this.current == null ? null : this.current.text;
    }

    public String lastQueuedNoticeForTest() {
        return this.queue.isEmpty() ? null : this.queue.peekLast().text;
    }

    public String weatherForTest() {
        this.weatherItem.tick();
        return this.weatherItem.panelValue();
    }

    public int queuedNoticesForTest() {
        return this.queue.size();
    }

    public void discordEventForTest(DiscordEvent e) {
        this.discordEvent(e);
    }

    public void noticeForTest(String kind, String text, boolean byClick) {
        if ("source".equals(kind)) {
            if (byClick) {
                this.sourceClicked();
            }
            boolean clicked = System.currentTimeMillis() - this.sourceClickedMs < 3000L;
            this.post(new Notice(Notice.Kind.SOURCE, "source", text, 0, IslandIcons.Icon.APP, null).sound(clicked ? null : Sfx.NOTIFY));
            if (!byClick) {
                this.sourceClickedMs = 0L;
            }
        } else if ("track".equals(kind)) {
            this.post(new Notice(Notice.Kind.TRACK, "track", text, 0, IslandIcons.Icon.NOTE, null).sound(Sfx.NOTIFY));
        } else if ("info".equals(kind)) {
            this.post(new Notice(Notice.Kind.INFO, "audio-unavailable", text, -43674, IslandIcons.Icon.NOTE, null).sound(Sfx.NOTIFY));
        } else {
            this.post(new Notice(Notice.Kind.SECTION, "section:test", text, -12723068, null, null));
        }
    }

    public void clearNoticesForTest() {
        this.clearNotices();
    }

    public void sampleForTest(String kind, int streak) {
        Notice.Kind k = "dm".equals(kind) ? Notice.Kind.DISCORD_DM : ("mention".equals(kind) ? Notice.Kind.DISCORD_MENTION : ("voice".equals(kind) ? Notice.Kind.DISCORD_VOICE : ("kill".equals(kind) ? Notice.Kind.KILL : ("track".equals(kind) ? Notice.Kind.TRACK : Notice.Kind.SOURCE))));
        this.showSample(k, streak);
    }

    public int chipIndexForTest(String id) {
        List<Module> s = this.island.settingsView().sections();
        for (int i = 0; i < s.size(); ++i) {
            if (!s.get(i).getId().equals(id)) continue;
            return i;
        }
        return -1;
    }

    public void quickSettingsClickForTest(int chip) {
        this.island.settingsView().sections();
        this.island.settingsView().click(chip < 0 ? 450 : 200 + chip);
    }

    public AudioBridge audioForTest() {
        return this.audio;
    }

    public SystemStats statsForTest() {
        return this.stats;
    }

    public void settingsViewForTest(boolean open) {
        this.settingsView = open;
        this.moduleRowOpen = false;
    }

    public float[] panelForTest() {
        return this.island.panelForTest();
    }

    public float[] panelRowForTest(String id) {
        return this.island.panelRowForTest(id);
    }

    public float[] panelButtonsForTest() {
        return this.island.panelButtonsForTest();
    }

    public List<String> panelDetailsForTest() {
        return this.island.modulesPanel().detailsForTest();
    }

    public boolean panelWheelForTest(int dwheel) {
        return this.island.modulesPanel().wheel(dwheel);
    }

    public boolean modulesRowOpenForTest() {
        return this.isModulesRowOpen();
    }

    public boolean escapeForTest() {
        if (this.isModulesRowOpen()) {
            this.openModulesRow(false);
            return true;
        }
        return false;
    }

    public void roomForTest(float units) {
        this.island.roomForTest = units;
    }

    public float[] fvOffsetForTest() {
        return this.island.fvOffsetForTest();
    }

    public void glintForTest(float progress) {
        this.island.glintForTest(progress);
    }

    public void fvEffectTimeForTest(double seconds) {
        this.fv.effectTimeForTest(seconds);
    }

    public int[] colorsForTest() {
        IslandStyle s = this.island.styleForTest();
        float[] p = this.island.pillForTest();
        float mid = p[0] + p[2] / 2.0f;
        return new int[]{this.fv.lastColor, this.fps.lastIconColor, this.weatherItem.lastIconColor, this.text.lastColor, this.xyz.lastLetterColor, s.globalAt(mid), s.accentAt(mid)};
    }

    public void expandRowForTest(String id) {
        this.expandRequest = id;
    }

    String takeExpandRequest() {
        String id = this.expandRequest;
        this.expandRequest = null;
        return id;
    }

    public DiscordClient discordForTest() {
        return this.discord;
    }

    public void discordViewForTest(boolean open) {
        this.discordView = open;
        if (open) {
            this.settingsView = false;
        }
    }

    public float[] discordItemForTest() {
        float[] b = this.discordItem.testButtonX;
        return new float[]{this.discordItem.testLogoX, this.discordItem.testCy, b[0], b[1], b[2]};
    }

    public float[] discordViewButtonForTest(int n) {
        return this.island.discordButtonForTest(n);
    }

    public int[] discordAvatarsForTest() {
        return this.island.discordView().avatars().countsForTest();
    }

    public static void discordSyntheticAvatarsForTest(boolean on) {
        DiscordAvatars.syntheticForTest = on;
    }

    public int heldNoticesForTest() {
        return this.held.size();
    }

    public Boolean currentNoticeSilentForTest() {
        return this.current == null ? null : Boolean.valueOf(this.current.silent);
    }

    public String currentNoticeActionForTest() {
        return this.current == null ? null : this.current.actionTip;
    }

    public boolean discordConnectForTest(String clientId, String clientSecret) {
        DiscordConnectionWidget w = DiscordConnectionWidget.lastForTest;
        if (w == null) {
            return false;
        }
        w.connectForTest(clientId, clientSecret);
        return true;
    }

    public boolean discordForgetForTest() {
        DiscordConnectionWidget w = DiscordConnectionWidget.lastForTest;
        if (w == null) {
            return false;
        }
        w.forgetForTest();
        return true;
    }

    public String discordStatusLineForTest() {
        DiscordConnectionWidget w = DiscordConnectionWidget.lastForTest;
        return w == null ? null : w.statusForTest();
    }

    public String discordLogoTooltipForTest() {
        return DiscordItem.logoTooltip(this.discord.state());
    }

    public static void saveIconsForTest(File file) throws IOException {
        ImageIO.write((RenderedImage)IslandIcons.paint(), "png", file);
    }

    public List<String> personalIdsForTest() {
        ArrayList<String> ids = new ArrayList<String>();
        for (Setting s : this.getSettings()) {
            if (!s.isPersonal()) continue;
            ids.add(s.getId());
        }
        return Collections.unmodifiableList(ids);
    }

    static final class Notice {
        final Kind kind;
        final String key;
        final String text;
        final int dot;
        final IslandIcons.Icon icon;
        final String tooltip;
        Runnable action;
        String actionTip;
        Sfx sound;
        float pitch = 1.0f;
        boolean silent;
        boolean preview;
        long startedMs;
        float textW = -1.0f;
        int measuredPx;
        String shown;

        Notice(Kind kind, String key, String text, int dot, IslandIcons.Icon icon, String tooltip) {
            this.kind = kind;
            this.key = key;
            this.text = text;
            this.dot = dot;
            this.icon = icon;
            this.tooltip = tooltip;
        }

        Notice onClick(Runnable action, String tip) {
            this.action = action;
            this.actionTip = tip;
            return this;
        }

        Notice sound(Sfx sfx) {
            this.sound = sfx;
            return this;
        }

        boolean isDiscord() {
            return this.kind == Kind.DISCORD_DM || this.kind == Kind.DISCORD_MENTION || this.kind == Kind.DISCORD_VOICE;
        }

        static enum Kind {
            SECTION,
            PRESET,
            TRACK,
            SOURCE,
            INFO,
            KILL,
            DISCORD_DM,
            DISCORD_MENTION,
            DISCORD_VOICE;

        }
    }

    public static enum Listen implements Displayable
    {
        EXCEPT_IGNORED("All but Ignored", "Every app's sound except the ignored apps (and Minecraft)"),
        MEDIA_APP("Media App Only", "Only the app that plays the music"),
        ALL("All System Audio", "Everything you hear (Minecraft too)");

        private final String displayName;
        private final String description;

        private Listen(String displayName, String description) {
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

        String wire() {
            return this == EXCEPT_IGNORED ? "except" : (this == MEDIA_APP ? "media" : "all");
        }
    }

    public static enum SourcePref implements Displayable
    {
        CURRENT("Current", "The player Windows shows in its media controls"),
        RECENT("Most Recent", "The player that started playing last"),
        ONLY("Only These Apps", "Only the apps in your list below");

        private final String displayName;
        private final String description;

        private SourcePref(String displayName, String description) {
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

        String wire() {
            return this == CURRENT ? "current" : (this == RECENT ? "recent" : "only");
        }
    }

    public static enum Units implements Displayable
    {
        CELSIUS("\u00b0C", "Degrees Celsius"),
        FAHRENHEIT("\u00b0F", "Degrees Fahrenheit");

        private final String displayName;
        private final String description;

        private Units(String displayName, String description) {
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

    public static enum WeatherSource implements Displayable
    {
        INGAME("In-game", "The world's own weather (no internet)"),
        REAL("Real", "Your city's weather from Open-Meteo");

        private final String displayName;
        private final String description;

        private WeatherSource(String displayName, String description) {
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

    public static enum VisStyle implements Displayable
    {
        BARS("Bars", "Five bars dancing to the music"),
        BASS_PULSE("Bass Pulse", "A dot that pulses with the bass");

        private final String displayName;
        private final String description;

        private VisStyle(String displayName, String description) {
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

    public static enum GlintColor implements Displayable
    {
        AUTO("Auto", "White, or the accent on Light Mode (white does not show on a white island)"),
        WHITE("White", "A white shine"),
        ACCENT("Accent", "The island's accent"),
        GLOBAL("Global", "The Global Color");

        private final String displayName;
        private final String description;

        private GlintColor(String displayName, String description) {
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

    public static enum GlintDirection implements Displayable
    {
        LEFT_TO_RIGHT("Left to Right", "Every glint starts at the left end"),
        RIGHT_TO_LEFT("Right to Left", "Every glint starts at the right end"),
        BACK_AND_FORTH("Back and Forth", "Left to right, then right to left");

        private final String displayName;
        private final String description;

        private GlintDirection(String displayName, String description) {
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

    public static enum GradientSpread implements Displayable
    {
        SAME("Same Everywhere", "Every part set to the same color shows exactly the same color"),
        ACROSS("Across the Island", "Gradients and chroma run from one end of the island to the other");

        private final String displayName;
        private final String description;

        private GradientSpread(String displayName, String description) {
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

    public static enum IconTint implements Displayable
    {
        SOFT("Soft", "The text color with a touch of the accent", IslandStyle.Paint.SOFT),
        ACCENT("Accent", "The island's accent", IslandStyle.Paint.ACCENT),
        TEXT("Text", "The text color", IslandStyle.Paint.TEXT),
        GLOBAL("Global", "The Global Color (static, gradient or chroma)", IslandStyle.Paint.GLOBAL);

        private final String displayName;
        private final String description;
        final IslandStyle.Paint paint;

        private IconTint(String displayName, String description, IslandStyle.Paint paint) {
            this.displayName = displayName;
            this.description = description;
            this.paint = paint;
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

    public static enum FvColor implements Displayable
    {
        ACCENT("Accent", "The island's accent color", IslandStyle.Paint.ACCENT),
        GLOBAL("Global Color", "The Global Color (static, gradient or chroma)", IslandStyle.Paint.GLOBAL),
        TEXT("Text", "The text color", IslandStyle.Paint.TEXT);

        private final String displayName;
        private final String description;
        final IslandStyle.Paint paint;

        private FvColor(String displayName, String description, IslandStyle.Paint paint) {
            this.displayName = displayName;
            this.description = description;
            this.paint = paint;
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

    public static enum GlassMode implements Displayable
    {
        AUTO("Auto", "Glass on the glass themes, solid on the others"),
        ON("On", "Always frosted glass"),
        OFF("Off", "Always solid");

        private final String displayName;
        private final String description;

        private GlassMode(String displayName, String description) {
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

    public static enum PanelColumns implements Displayable
    {
        AUTO("Auto", "Two; one on narrow screens or a big island, three on very wide screens", 0),
        ONE("1", "One column", 1),
        TWO("2", "Two columns", 2),
        THREE("3", "Three columns", 3);

        private final String displayName;
        private final String description;
        final int count;

        private PanelColumns(String displayName, String description, int count) {
            this.displayName = displayName;
            this.description = description;
            this.count = count;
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

    public static enum Anchor implements Displayable
    {
        TOP_LEFT("Top Left"),
        TOP_CENTER("Top Center"),
        TOP_RIGHT("Top Right"),
        BOTTOM_LEFT("Bottom Left"),
        BOTTOM_RIGHT("Bottom Right");

        private final String displayName;

        private Anchor(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return "The island sits in the " + this.displayName.toLowerCase() + " of the screen.";
        }

        boolean isLeft() {
            return this == TOP_LEFT || this == BOTTOM_LEFT;
        }

        boolean isRight() {
            return this == TOP_RIGHT || this == BOTTOM_RIGHT;
        }

        boolean isBottom() {
            return this == BOTTOM_LEFT || this == BOTTOM_RIGHT;
        }
    }
}

