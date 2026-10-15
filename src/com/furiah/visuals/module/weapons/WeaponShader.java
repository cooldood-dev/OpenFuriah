/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL20
 *  org.lwjgl.opengl.GLContext
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.asset.ShaderFiles;
import com.furiah.visuals.core.FuriahsVisuals;
import java.util.HashMap;
import java.util.Map;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLContext;

final class WeaponShader {
    private static final String ROOT = "weapons/";
    private Program weapon;
    private Program composite;
    private Program blur;
    private Program icon;
    private Program beam;
    private Program pixel;
    private Program pixelFx;
    private boolean weaponFailed;
    private boolean compositeFailed;
    private boolean blurFailed;
    private boolean iconFailed;
    private boolean beamFailed;
    private boolean pixelFailed;
    private boolean pixelFxFailed;
    private Boolean supported;
    private int filesGeneration = AssetSource.generation();

    WeaponShader() {
    }

    private void checkFiles() {
        int g = AssetSource.generation();
        if (g == this.filesGeneration) {
            return;
        }
        this.filesGeneration = g;
        for (Program p : new Program[]{this.weapon, this.composite, this.blur, this.icon, this.beam, this.pixel, this.pixelFx}) {
            if (p == null) continue;
            GL20.glDeleteProgram((int)p.id);
        }
        this.pixelFx = null;
        this.pixel = null;
        this.beam = null;
        this.icon = null;
        this.blur = null;
        this.composite = null;
        this.weapon = null;
        this.pixelFxFailed = false;
        this.pixelFailed = false;
        this.beamFailed = false;
        this.iconFailed = false;
        this.blurFailed = false;
        this.compositeFailed = false;
        this.weaponFailed = false;
    }

    Program pixel() {
        this.checkFiles();
        if (this.pixel == null && !this.pixelFailed) {
            this.pixel = this.make("pixel.vsh", "pixel.fsh", "pixel");
            boolean bl = this.pixelFailed = this.pixel == null;
            if (this.pixel != null) {
                int previous = GL11.glGetInteger((int)35725);
                this.pixel.use();
                this.pixel.set1i("uPalette", 0);
                this.pixel.set1i("uGlintTex", 2);
                GL20.glUseProgram((int)previous);
            }
        }
        return this.pixel;
    }

    Program pixelFx() {
        this.checkFiles();
        if (this.pixelFx == null && !this.pixelFxFailed) {
            this.pixelFx = this.make("composite.vsh", "pixelfx.fsh", "pixelfx");
            boolean bl = this.pixelFxFailed = this.pixelFx == null;
            if (this.pixelFx != null) {
                int previous = GL11.glGetInteger((int)35725);
                this.pixelFx.use();
                this.pixelFx.set1i("uTex", 0);
                this.pixelFx.set1f("uLevels", 4.0f);
                GL20.glUseProgram((int)previous);
            }
        }
        return this.pixelFx;
    }

    Program beam() {
        this.checkFiles();
        if (this.beam == null && !this.beamFailed) {
            this.beam = this.make("beam.vsh", "beam.fsh", "beam");
            boolean bl = this.beamFailed = this.beam == null;
            if (this.beam != null) {
                int previous = GL11.glGetInteger((int)35725);
                this.beam.use();
                this.beam.set1i("uTex", 0);
                GL20.glUseProgram((int)previous);
            }
        }
        return this.beam;
    }

    boolean supported() {
        if (this.supported == null) {
            try {
                this.supported = GLContext.getCapabilities().OpenGL20;
            }
            catch (LinkageError | RuntimeException e) {
                this.supported = false;
            }
        }
        return this.supported;
    }

    Program weapon() {
        this.checkFiles();
        if (this.weapon == null && !this.weaponFailed) {
            this.weapon = this.make("weapon.vsh", "weapon.fsh", "weapon");
            boolean bl = this.weaponFailed = this.weapon == null;
            if (this.weapon != null) {
                int previous = GL11.glGetInteger((int)35725);
                this.weapon.use();
                this.weapon.set1i("uAlbedo", 0);
                this.weapon.set1i("uMaterial", 1);
                this.weapon.set1i("uNormalMap", 2);
                GL20.glUseProgram((int)previous);
            }
        }
        return this.weapon;
    }

    Program composite() {
        this.checkFiles();
        if (this.composite == null && !this.compositeFailed) {
            this.composite = this.make("composite.vsh", "composite.fsh", "composite");
            boolean bl = this.compositeFailed = this.composite == null;
            if (this.composite != null) {
                int previous = GL11.glGetInteger((int)35725);
                this.composite.use();
                this.composite.set1i("uTex", 0);
                this.composite.set1i("uBloomTex", 1);
                GL20.glUseProgram((int)previous);
            }
        }
        return this.composite;
    }

    Program blur() {
        this.checkFiles();
        if (this.blur == null && !this.blurFailed) {
            this.blur = this.make("composite.vsh", "blur.fsh", "blur");
            boolean bl = this.blurFailed = this.blur == null;
            if (this.blur != null) {
                int previous = GL11.glGetInteger((int)35725);
                this.blur.use();
                this.blur.set1i("uTex", 0);
                GL20.glUseProgram((int)previous);
            }
        }
        return this.blur;
    }

    Program icon() {
        this.checkFiles();
        if (this.icon == null && !this.iconFailed) {
            this.icon = this.make("icon.vsh", "icon.fsh", "icon");
            boolean bl = this.iconFailed = this.icon == null;
            if (this.icon != null) {
                int previous = GL11.glGetInteger((int)35725);
                this.icon.use();
                this.icon.set1i("uTex", 0);
                GL20.glUseProgram((int)previous);
            }
        }
        return this.icon;
    }

    boolean weaponFailed() {
        this.checkFiles();
        return this.weaponFailed;
    }

    private Program make(String vertex, String fragment, String name) {
        if (!this.supported()) {
            return null;
        }
        String vs = WeaponShader.read(vertex);
        String fs = WeaponShader.read(fragment);
        if (vs == null || fs == null) {
            if (AssetSource.ready()) {
                FuriahsVisuals.LOG.warn("Weapon shader '{}' is missing from the mod's files", new Object[]{name});
            }
            return null;
        }
        int id = WeaponShader.link(vs, fs, name);
        return id == 0 ? null : new Program(id);
    }

    static String read(String path) {
        return ShaderFiles.text(ROOT + path);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static int link(String vertex, String fragment, String name) {
        int previous = GL11.glGetInteger((int)35725);
        try {
            int vs = WeaponShader.compile(35633, vertex, name);
            int fs = WeaponShader.compile(35632, fragment, name);
            if (vs == 0 || fs == 0) {
                int n = 0;
                return n;
            }
            int p = GL20.glCreateProgram();
            GL20.glAttachShader((int)p, (int)vs);
            GL20.glAttachShader((int)p, (int)fs);
            GL20.glLinkProgram((int)p);
            GL20.glDeleteShader((int)vs);
            GL20.glDeleteShader((int)fs);
            if (GL20.glGetProgrami((int)p, (int)35714) == 0) {
                FuriahsVisuals.LOG.warn("Weapon shader '{}' failed to link: {}", new Object[]{name, GL20.glGetProgramInfoLog((int)p, (int)4096)});
                GL20.glDeleteProgram((int)p);
                int n = 0;
                return n;
            }
            int n = p;
            return n;
        }
        catch (LinkageError | RuntimeException e) {
            FuriahsVisuals.LOG.warn("Weapon shader '{}' failed", new Object[]{name, e});
            int n = 0;
            return n;
        }
        finally {
            GL20.glUseProgram((int)previous);
        }
    }

    private static int compile(int type, String source, String name) {
        int s = GL20.glCreateShader((int)type);
        GL20.glShaderSource((int)s, (CharSequence)source);
        GL20.glCompileShader((int)s);
        if (GL20.glGetShaderi((int)s, (int)35713) == 0) {
            FuriahsVisuals.LOG.warn("Weapon shader '{}' failed to compile: {}", new Object[]{name, GL20.glGetShaderInfoLog((int)s, (int)4096)});
            GL20.glDeleteShader((int)s);
            return 0;
        }
        return s;
    }

    static final class Program {
        final int id;
        private final Map<String, Integer> locations = new HashMap<String, Integer>();

        Program(int id) {
            this.id = id;
        }

        int loc(String name) {
            Integer l = this.locations.get(name);
            if (l == null) {
                l = GL20.glGetUniformLocation((int)this.id, (CharSequence)name);
                this.locations.put(name, l);
            }
            return l;
        }

        void use() {
            GL20.glUseProgram((int)this.id);
        }

        void set1f(String name, float v) {
            int l = this.loc(name);
            if (l >= 0) {
                GL20.glUniform1f((int)l, (float)v);
            }
        }

        void set2f(String name, float a, float b) {
            int l = this.loc(name);
            if (l >= 0) {
                GL20.glUniform2f((int)l, (float)a, (float)b);
            }
        }

        void set3f(String name, float a, float b, float c) {
            int l = this.loc(name);
            if (l >= 0) {
                GL20.glUniform3f((int)l, (float)a, (float)b, (float)c);
            }
        }

        void set4f(String name, float a, float b, float c, float d) {
            int l = this.loc(name);
            if (l >= 0) {
                GL20.glUniform4f((int)l, (float)a, (float)b, (float)c, (float)d);
            }
        }

        void setColor(String name, int argb) {
            this.set3f(name, (float)(argb >> 16 & 0xFF) / 255.0f, (float)(argb >> 8 & 0xFF) / 255.0f, (float)(argb & 0xFF) / 255.0f);
        }

        void set1i(String name, int v) {
            int l = this.loc(name);
            if (l >= 0) {
                GL20.glUniform1i((int)l, (int)v);
            }
        }
    }
}

