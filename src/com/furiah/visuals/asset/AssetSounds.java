/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.audio.ISoundEventAccessor
 *  net.minecraft.client.audio.SoundCategory
 *  net.minecraft.client.audio.SoundEventAccessorComposite
 *  net.minecraft.client.audio.SoundHandler
 *  net.minecraft.client.audio.SoundManager
 *  net.minecraft.client.audio.SoundPoolEntry
 *  net.minecraft.client.audio.SoundRegistry
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.asset;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.BuildInfo;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.mixin.AccessorSoundHandler;
import com.furiah.visuals.module.ui.UiHooks;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISoundEventAccessor;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.audio.SoundEventAccessorComposite;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SoundManager;
import net.minecraft.client.audio.SoundPoolEntry;
import net.minecraft.client.audio.SoundRegistry;
import net.minecraft.util.ResourceLocation;

public final class AssetSounds {
    private static final String DIR = "sounds/weapons/";
    private static final String[] NAMES = new String[]{"chainsaw_idle", "chainsaw_full", "chainsaw_start", "chainsaw_pull", "chainsaw_stop", "chainsaw_bite", "chainsaw_others"};
    private static boolean warned;

    private AssetSounds() {
    }

    public static ResourceLocation event(String name) {
        return new ResourceLocation("furiahsvisuals", "weapons." + name);
    }

    public static URL url(ResourceLocation location) throws MalformedURLException {
        if (location == null || !"furiahsvisuals".equals(location.func_110624_b())) {
            return null;
        }
        final String path = location.func_110623_a();
        if (!path.startsWith(DIR) || !AssetSource.safe(path)) {
            return null;
        }
        return new URL(null, "furiahsvisuals-asset:" + path, new URLStreamHandler(){

            @Override
            protected URLConnection openConnection(URL u) {
                return new URLConnection(u){

                    @Override
                    public void connect() {
                    }

                    @Override
                    public InputStream getInputStream() throws IOException {
                        InputStream in = AssetSource.open(path);
                        if (in == null) {
                            throw new FileNotFoundException(path);
                        }
                        return in;
                    }
                };
            }
        });
    }

    public static boolean ensure() {
        if (!AssetSource.ready() || BuildInfo.thin() && !UiHooks.installed("soundUrl", SoundManager.class)) {
            return false;
        }
        try {
            SoundHandler handler = Minecraft.func_71410_x().func_147118_V();
            if (handler == null) {
                return false;
            }
            if (handler.func_147680_a(AssetSounds.event(NAMES[0])) != null) {
                return true;
            }
            SoundRegistry registry = ((AccessorSoundHandler)handler).getFvSoundRegistry();
            for (String n : NAMES) {
                SoundEventAccessorComposite c = new SoundEventAccessorComposite(AssetSounds.event(n), 1.0, 1.0, SoundCategory.PLAYERS);
                c.func_148727_a((ISoundEventAccessor)new Entry(new SoundPoolEntry(new ResourceLocation("furiahsvisuals", DIR + n + ".ogg"), 1.0, 1.0, false)));
                registry.func_148762_a(c);
            }
            return true;
        }
        catch (LinkageError | RuntimeException e) {
            if (!warned) {
                warned = true;
                FuriahsVisuals.LOG.warn("The weapons' sounds could not be added to the game's sounds; they stay silent", e);
            }
            return false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static String checkForTest() {
        StringBuilder sb = new StringBuilder("events added " + AssetSounds.ensure());
        try {
            Method m = null;
            for (String name : new String[]{"getURLForSoundResource", "func_148612_a"}) {
                try {
                    m = SoundManager.class.getDeclaredMethod(name, ResourceLocation.class);
                    break;
                }
                catch (NoSuchMethodException noSuchMethodException) {
                }
            }
            if (m == null) {
                return sb.append("; SoundManager.getURLForSoundResource not found").toString();
            }
            m.setAccessible(true);
            SoundHandler handler = Minecraft.func_71410_x().func_147118_V();
            for (String n : NAMES) {
                URL url = (URL)m.invoke(null, new ResourceLocation("furiahsvisuals", DIR + n + ".ogg"));
                InputStream in = url.openStream();
                byte[] head = new byte[4];
                long total = 0L;
                try {
                    int r;
                    byte[] buf = new byte[8192];
                    while ((r = in.read(buf)) > 0) {
                        if (total < 4L) {
                            System.arraycopy(buf, 0, head, (int)total, (int)Math.min(4L - total, (long)r));
                        }
                        total += (long)r;
                    }
                }
                finally {
                    in.close();
                }
                sb.append("; ").append(n).append(": event ").append(handler.func_147680_a(AssetSounds.event(n)) != null ? "yes" : "NO").append(", ").append(url.getProtocol()).append(", ").append(total).append(" bytes").append(new String(head, StandardCharsets.ISO_8859_1).equals("OggS") ? " (Ogg)" : " (NOT Ogg)");
            }
        }
        catch (Exception e) {
            sb.append("; failed: ").append(e);
        }
        return sb.toString();
    }

    private static final class Entry
    implements ISoundEventAccessor<SoundPoolEntry> {
        private final SoundPoolEntry entry;

        Entry(SoundPoolEntry entry) {
            this.entry = entry;
        }

        public int func_148721_a() {
            return 1;
        }

        public SoundPoolEntry cloneEntry() {
            return new SoundPoolEntry(this.entry);
        }
    }
}

