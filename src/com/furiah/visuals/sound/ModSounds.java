/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.audio.ISound
 *  net.minecraft.client.audio.SoundCategory
 *  net.minecraft.client.audio.SoundHandler
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.sound;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.sound.ModSound;
import com.furiah.visuals.sound.Sfx;
import com.furiah.visuals.sound.SoundSettings;
import com.furiah.visuals.sound.SoundTheme;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.util.ResourceLocation;

public final class ModSounds {
    private static final long SAME_SOUND_GAP_MS = 40L;
    private static final long SLIDER_TICK_GAP_MS = 50L;
    private static final int MAX_PLAYING = 4;
    private static final int MAX_VARIANTS = 12;
    private static SoundSettings settings;
    private static final long[] lastPlayed;
    private static final ArrayDeque<ModSound> playing;
    private static final Random RANDOM;
    private static final Map<String, Integer> lastVariant;
    private static List<String> recorded;
    private static SoundTheme themeOverride;
    private static int requests;
    private static int eventKey;
    private static volatile int demo;

    private ModSounds() {
    }

    public static void init(SoundSettings s) {
        settings = s;
    }

    public static SoundSettings settings() {
        return settings;
    }

    public static void gui(Sfx sfx) {
        ModSounds.gui(sfx, 1.0f);
    }

    public static void gui(Sfx sfx, float pitch) {
        ModSounds.gui(sfx, null, pitch);
    }

    private static void gui(Sfx sfx, String file, float pitch) {
        ++requests;
        if (settings == null || !ModSounds.settings.gui.get()) {
            return;
        }
        ModSounds.play(sfx, file, pitch, ModSounds.settings.guiVolume.getFloat() / 100.0f, false, false);
    }

    public static int requestCount() {
        return requests;
    }

    public static void toggle(boolean on) {
        ModSounds.gui(on ? Sfx.TOGGLE_ON : Sfx.TOGGLE_OFF);
    }

    public static void sliderTick(double fraction) {
        ++requests;
        if (settings != null && ModSounds.settings.sliderTicks.get()) {
            ModSounds.gui(Sfx.SLIDER_TICK, 0.8f + 0.5f * (float)Math.max(0.0, Math.min(1.0, fraction)));
        }
    }

    public static void hover() {
        if (settings != null && ModSounds.settings.hover.get()) {
            ModSounds.gui(Sfx.HOVER);
        }
    }

    public static void keyEvent(int keyCode) {
        eventKey = keyCode;
    }

    public static void key() {
        if (settings != null && ModSounds.settings.typing.get()) {
            ModSounds.gui(Sfx.KEY, ModSounds.specialKey(eventKey), 1.0f);
        }
    }

    public static void keyUp(int keyCode) {
        if (settings != null && ModSounds.settings.typing.get()) {
            ModSounds.gui(Sfx.KEY_UP, null, 1.0f);
        }
    }

    private static String specialKey(int keyCode) {
        switch (keyCode) {
            case 57: {
                return "key_space";
            }
            case 28: 
            case 156: {
                return "key_enter";
            }
            case 14: {
                return "key_backspace";
            }
        }
        return null;
    }

    public static void noResults() {
        if (settings != null && ModSounds.settings.noResults.get()) {
            ModSounds.gui(Sfx.EMPTY);
        }
    }

    public static void island(Sfx sfx, float pitch, float channelVolume) {
        ++requests;
        ModSounds.play(sfx, null, pitch, channelVolume, true, false);
    }

    public static void preview(Sfx sfx, float channelVolume) {
        ModSounds.preview(sfx, 1.0f, channelVolume);
    }

    public static void preview(Sfx sfx, float pitch, float channelVolume) {
        ++requests;
        ModSounds.play(sfx, null, pitch, channelVolume, true, true);
    }

    public static void previewTheme() {
        ++requests;
        if (settings == null) {
            return;
        }
        SoundTheme theme = ModSounds.theme();
        if (ModSounds.exists(theme, "key_1")) {
            ModSounds.typingDemo(theme);
        } else {
            ModSounds.play(Sfx.SUCCESS, null, 1.0f, ModSounds.settings.guiVolume.getFloat() / 100.0f, true, true);
        }
    }

    private static void typingDemo(SoundTheme theme) {
        final int id = ++demo;
        final float volume = ModSounds.settings.guiVolume.getFloat() / 100.0f;
        final ArrayList<long[]> events = new ArrayList<long[]>();
        String text = "hello world\n";
        Random r = new Random();
        long t = 0L;
        for (int i = 0; i < text.length(); ++i) {
            char c = text.charAt(i);
            int code = c == ' ' ? 57 : (c == '\n' ? 28 : 30);
            events.add(new long[]{t += i == 0 ? 0L : (c == ' ' || c == '\n' ? 170L : 95L) + (long)r.nextInt(60), code, 1L});
            events.add(new long[]{t + 60L + (long)r.nextInt(30), code, 0L});
        }
        Collections.sort(events, new Comparator<long[]>(){

            @Override
            public int compare(long[] a, long[] b) {
                return Long.compare(a[0], b[0]);
            }
        });
        Thread thread = new Thread(new Runnable(){

            @Override
            public void run() {
                long start = System.currentTimeMillis();
                for (long[] e : events) {
                    long wait = start + e[0] - System.currentTimeMillis();
                    if (wait > 0L) {
                        try {
                            Thread.sleep(wait);
                        }
                        catch (InterruptedException ex) {
                            return;
                        }
                    }
                    if (demo != id) {
                        return;
                    }
                    if (e[2] == 1L) {
                        ModSounds.play(Sfx.KEY, ModSounds.specialKey((int)e[1]), 1.0f, volume, true, true);
                        continue;
                    }
                    ModSounds.play(Sfx.KEY_UP, null, 1.0f, volume, true, true);
                }
            }
        }, "Furiah's Visuals typing demo");
        thread.setDaemon(true);
        thread.start();
    }

    public static void previewGui(Sfx sfx) {
        if (settings != null) {
            ModSounds.preview(sfx, ModSounds.settings.guiVolume.getFloat() / 100.0f);
        }
    }

    private static SoundTheme theme() {
        return themeOverride != null ? themeOverride : ModSounds.settings.theme.get();
    }

    private static boolean exists(SoundTheme theme, String file) {
        try {
            SoundHandler handler = Minecraft.func_71410_x().func_147118_V();
            return handler != null && handler.func_147680_a(new ResourceLocation("furiahsvisuals", theme.dir() + "." + file)) != null;
        }
        catch (RuntimeException e) {
            return false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static String fileFor(SoundTheme theme, Sfx sfx, String special) {
        int count;
        String base = special != null && ModSounds.exists(theme, special) ? special : sfx.file();
        for (count = 0; count < 12 && ModSounds.exists(theme, base + "_" + (count + 1)); ++count) {
        }
        if (count > 0) {
            int pick;
            String key = theme.dir() + "." + base;
            Map<String, Integer> map = lastVariant;
            synchronized (map) {
                Integer last = lastVariant.get(key);
                pick = 1 + RANDOM.nextInt(count);
                if (count > 1 && last != null && pick == last) {
                    pick = pick % count + 1;
                }
                lastVariant.put(key, pick);
            }
            return base + "_" + pick;
        }
        return sfx.isOptional() && !ModSounds.exists(theme, base) ? null : base;
    }

    private static void play(Sfx sfx, String special, float pitch, float channelVolume, boolean priority, boolean preview) {
        boolean menu;
        long gap;
        if (settings == null || ModSounds.settings.mute.get()) {
            return;
        }
        float volume = Math.min(1.0f, channelVolume * ModSounds.settings.volume.getFloat() / 100.0f);
        if (volume <= 0.001f) {
            return;
        }
        long now = System.currentTimeMillis();
        long l = gap = sfx == Sfx.SLIDER_TICK ? 50L : 40L;
        if (!preview && now - lastPlayed[sfx.ordinal()] < gap) {
            return;
        }
        SoundTheme theme = ModSounds.theme();
        String file = ModSounds.fileFor(theme, sfx, special);
        if (file == null) {
            return;
        }
        ModSounds.lastPlayed[sfx.ordinal()] = now;
        float p = Math.max(0.5f, Math.min(2.0f, pitch * (0.97f + RANDOM.nextFloat() * 0.06f)));
        final ResourceLocation location = new ResourceLocation("furiahsvisuals", theme.dir() + "." + file);
        final Minecraft mc = Minecraft.func_71410_x();
        if (recorded != null) {
            float master = mc.field_71474_y.func_151438_a(SoundCategory.MASTER);
            recorded.add(String.format(Locale.ROOT, "%s.%s x%.2f vol %.2f", theme.dir(), file, Float.valueOf(p), Float.valueOf(volume * master)));
        }
        final float vol = volume;
        final float pit = p;
        final boolean prio = priority;
        final boolean typing = sfx == Sfx.KEY || sfx == Sfx.KEY_UP;
        boolean bl = menu = !priority || preview;
        if (mc.func_152345_ab()) {
            ModSounds.start(mc, location, vol, pit, prio, typing, menu);
        } else {
            mc.func_152344_a(new Runnable(){

                @Override
                public void run() {
                    ModSounds.start(mc, location, vol, pit, prio, typing, menu);
                }
            });
        }
    }

    private static void start(Minecraft mc, ResourceLocation location, float volume, float pitch, boolean priority, boolean typing, boolean menu) {
        SoundHandler handler = mc.func_147118_V();
        if (handler == null) {
            return;
        }
        Iterator<ModSound> it = playing.iterator();
        while (it.hasNext()) {
            if (handler.func_147692_c((ISound)it.next())) continue;
            it.remove();
        }
        if (playing.size() >= 4) {
            ModSound victim = null;
            if (priority) {
                victim = playing.peekFirst();
            } else if (typing) {
                for (ModSound s : playing) {
                    if (!s.menu) continue;
                    victim = s;
                    break;
                }
            }
            if (victim == null) {
                return;
            }
            playing.remove((Object)victim);
            handler.func_147683_b((ISound)victim);
        }
        ModSound sound = new ModSound(location, volume, pitch, menu);
        try {
            handler.func_147682_a((ISound)sound);
            playing.addLast(sound);
        }
        catch (RuntimeException e) {
            FuriahsVisuals.LOG.debug("Could not play {}", new Object[]{location, e});
        }
    }

    public static void recordForTest(boolean on) {
        recorded = on ? Collections.synchronizedList(new ArrayList()) : null;
    }

    public static void noteForTest(String name, float pitch, float volume) {
        List<String> r = recorded;
        if (r != null) {
            float master = Minecraft.func_71410_x().field_71474_y.func_151438_a(SoundCategory.MASTER);
            float players = Minecraft.func_71410_x().field_71474_y.func_151438_a(SoundCategory.PLAYERS);
            r.add(String.format(Locale.ROOT, "%s x%.2f vol %.2f", name, Float.valueOf(pitch), Float.valueOf(volume * master * players)));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static List<String> playedForTest() {
        List<String> r = recorded;
        if (r == null) {
            return new ArrayList<String>();
        }
        List<String> list = r;
        synchronized (list) {
            ArrayList<String> out = new ArrayList<String>(r);
            r.clear();
            return out;
        }
    }

    public static int playedCountForTest() {
        return recorded == null ? 0 : recorded.size();
    }

    public static void resetSpamGuardForTest() {
        Arrays.fill(lastPlayed, 0L);
    }

    public static void themeForTest(SoundTheme theme) {
        themeOverride = theme;
    }

    static {
        lastPlayed = new long[Sfx.values().length];
        playing = new ArrayDeque();
        RANDOM = new Random();
        lastVariant = new HashMap<String, Integer>();
        eventKey = 0;
    }
}

