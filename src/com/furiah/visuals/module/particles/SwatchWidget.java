/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.texture.ITextureObject
 *  net.minecraft.client.renderer.texture.TextureManager
 */
package com.furiah.visuals.module.particles;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.particles.ParticleRenderer;
import com.furiah.visuals.module.particles.ParticleSprites;
import com.furiah.visuals.module.particles.ParticlesModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;

final class SwatchWidget
extends Widget {
    private static final float TILE = 34.0f;
    private static final float GAP = 6.0f;
    private static final String[] LABELS = new String[]{"Vanilla", "Native", "Custom"};
    private final ParticlesModule module;
    private final float[] hover = new float[6];

    SwatchWidget(ParticlesModule module) {
        this.module = module;
    }

    private float blockW() {
        return 114.0f;
    }

    private boolean sideBySide() {
        return 2.0f * this.blockW() + 26.0f <= this.w;
    }

    private String hint() {
        boolean crit = this.plainNative(1);
        boolean sharp = this.plainNative(2);
        if (!crit && !sharp) {
            return null;
        }
        String which = crit && sharp ? "crit and sharpness sprites are" : (crit ? "crit sprites are" : "sharpness sprites are");
        return "Your pack's " + which + " white \u2014 Native will show white particles.";
    }

    private boolean plainNative(int kind) {
        return this.module.colorSource(kind).get() == ParticlesModule.ColorSource.NATIVE && this.module.sprites.isPlain(kind == 2) && this.module.images(kind).activeCount() == 0;
    }

    @Override
    public float height() {
        float blocks = this.sideBySide() ? 1.0f : 2.0f;
        return blocks * 64.0f + (this.hint() != null ? 14.0f : 0.0f) + 2.0f;
    }

    private float tileX(int kind, int source) {
        float bx = this.sideBySide() ? this.x + (float)(kind - 1) * (this.blockW() + 26.0f) : this.x;
        return bx + (float)source * 40.0f;
    }

    private float tileY(int kind) {
        return this.sideBySide() ? this.y + 14.0f : this.y + 14.0f + (float)(kind - 1) * 64.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        Minecraft mc = Minecraft.func_71410_x();
        TextureManager tm = mc.func_110434_K();
        tm.func_110577_a(ParticleSprites.PARTICLES);
        ITextureObject particles = tm.func_110581_b(ParticleSprites.PARTICLES);
        int particlesTex = particles == null ? -1 : particles.func_110552_b();
        double t = ColorSetting.clock();
        float life = (float)(t % 1.6 / 1.6);
        for (int kind = 1; kind <= 2; ++kind) {
            ModeSetting<ParticlesModule.ColorSource> setting = this.module.colorSource(kind);
            int selected = setting.get().ordinal();
            float titleY = this.tileY(kind) - 14.0f;
            Ui.textBold(kind == 1 ? "CRIT" : "SHARPNESS", this.tileX(kind, 0), titleY + 1.0f, 7.6f, Theme.TEXT_DIM);
            ParticleRenderer.ImageSet images = this.module.imageSet(kind);
            int imageTex = images.textures.length > 0 ? images.textures[0] : -1;
            int sprite = kind == 2 ? 66 : 65;
            float u0 = (float)(sprite % 16) / 16.0f;
            float v0 = (float)(sprite / 16) / 16.0f;
            for (int s = 0; s < 3; ++s) {
                float tx = this.tileX(kind, s);
                float ty = this.tileY(kind);
                int h = (kind - 1) * 3 + s;
                boolean over = mx >= tx && mx < tx + 34.0f && my >= ty && my < ty + 34.0f + 14.0f;
                this.hover[h] = Easing.approach(this.hover[h], over ? 1.0f : 0.0f, 16.0f, dt);
                boolean sel = s == selected;
                Ui.roundRect(tx, ty, 34.0f, 34.0f, 8.0f, ColorUtil.lerp(-15724008, -14933974, this.hover[h]));
                if (sel) {
                    Ui.glow(tx + 17.0f, ty + 17.0f, 54.4f, ColorUtil.withAlpha(accent, 0.18f));
                    Ui.accentOutline(tx, ty, 34.0f, 34.0f, 8.0f, 1.2f, accent);
                } else {
                    Ui.outline(tx, ty, 34.0f, 34.0f, 8.0f, 0.8f, ColorUtil.mulAlpha(Theme.OUTLINE_HOVER, 0.6f + 0.4f * this.hover[h]));
                }
                int tint = this.tint(kind, s, life);
                float pad = 5.0f;
                if (imageTex > 0) {
                    Ui.image(imageTex, tx + pad, ty + pad, 34.0f - 2.0f * pad, 34.0f - 2.0f * pad, 0.0f, 0.0f, 1.0f, 1.0f, tint);
                } else {
                    Ui.image(particlesTex, tx + pad, ty + pad, 34.0f - 2.0f * pad, 34.0f - 2.0f * pad, u0, v0, u0 + 0.0625f, v0 + 0.0625f, tint);
                }
                String label = LABELS[s];
                float lw = sel ? Ui.widthBold(label, 8.0f) : Ui.width(label, 8.0f);
                Ui.textMiddle(label, tx + (34.0f - lw) / 2.0f, ty + 34.0f + 8.0f, 8.0f, sel ? Theme.TEXT : Theme.TEXT_DIM, sel);
            }
        }
        String hint = this.hint();
        if (hint != null) {
            float hy = this.sideBySide() ? this.y + 14.0f + 34.0f + 18.0f : this.y + 128.0f + 2.0f;
            Ui.text(Ui.ellipsize(hint, 8.2f, this.w, false), this.x, hy, 8.2f, Theme.TEXT_MUTED);
        }
    }

    private int tint(int kind, int source, float life) {
        float grey;
        if (source == 1) {
            return -1;
        }
        if (source == 2) {
            return this.module.customColor(kind).getColor(life) | 0xFF000000;
        }
        float age = life * 10.0f;
        float r = grey = 0.75f;
        float g = grey * (float)Math.pow(0.96, age);
        float b = grey * (float)Math.pow(0.9, age);
        if (kind == 2) {
            r *= 0.3f;
            g *= 0.8f;
        }
        return ColorUtil.argb(255, (int)(r * 255.0f), (int)(g * 255.0f), (int)(b * 255.0f));
    }

    private int hit(int kind, float mx, float my) {
        for (int s = 0; s < 3; ++s) {
            float tx = this.tileX(kind, s);
            float ty = this.tileY(kind);
            if (!(mx >= tx) || !(mx < tx + 34.0f) || !(my >= ty) || !(my < ty + 34.0f + 14.0f)) continue;
            return s;
        }
        return -1;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my) || button != 0) {
            return false;
        }
        for (int kind = 1; kind <= 2; ++kind) {
            int s = this.hit(kind, mx, my);
            if (s < 0) continue;
            this.module.colorSource(kind).set(ParticlesModule.ColorSource.values()[s]);
            return true;
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        for (int kind = 1; kind <= 2; ++kind) {
            int s = this.hit(kind, mx, my);
            if (s < 0) continue;
            return ParticlesModule.ColorSource.values()[s].description();
        }
        return null;
    }
}

