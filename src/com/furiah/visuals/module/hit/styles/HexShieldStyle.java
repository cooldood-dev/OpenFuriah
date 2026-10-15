/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Distortion;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class HexShieldStyle
extends HitStyleBase {
    public final SliderSetting cellSize;
    public final BooleanSetting shimmer;
    private static final int MAX_CELLS = 600;
    private final double[] cellX = new double[600];
    private final double[] cellY = new double[600];
    private final double[] cellZ = new double[600];
    private final double[] cellTheta = new double[600];
    private final double[] cellLocalY = new double[600];
    private final double[] cellS = new double[600];
    private final int[] cellColor = new int[600];
    private final float[] cellK = new float[600];
    private final float[] cellGlow = new float[600];
    private int cells;

    public HexShieldStyle(HitEffectModule module) {
        super(module, HitStyle.HEX_SHIELD, 0.5f, new ColorSetting("hexshield.color", "Color", "Shield cells (gradient: from the impact outwards).", -12845096));
        this.cellSize = this.setting(new SliderSetting("hexshield.cellSize", "Cell Size", "Size of the hexagons.", 0.6, 1.6, 1.0, 0.05).unit("x"));
        this.shimmer = this.setting(new BooleanSetting("hexshield.shimmer", "Shimmer", "A faint glow over the whole shield.", true));
    }

    @Override
    public void render(HitFx fx, FxFrame f) {
        int i;
        double ez;
        double ey;
        float p = fx.progress();
        float a = fx.alpha() * (1.0f - Easing.smoothstep(0.72f, 1.0f, p)) * Easing.smoothstep(0.0f, 0.04f, p);
        if (a <= 0.003f) {
            return;
        }
        double cx = fx.cx();
        double cy = fx.cy();
        double cz = fx.cz();
        double ra = ((double)fx.hit.width * 0.5 + 0.34) * (double)fx.size;
        double rb = ((double)fx.hit.height * 0.5 + 0.28) * (double)fx.size;
        double ex = fx.ix() - cx;
        double el = Math.sqrt(ex * ex + (ey = (fx.iy() - cy) * ra / rb) * ey + (ez = fx.iz() - cz) * ez);
        if (el < 1.0E-6) {
            ex = -fx.basis.fx;
            ey = 0.0;
            ez = -fx.basis.fz;
            el = Math.sqrt(ex * ex + ez * ez);
        }
        double hx = cx + (ex /= el) * ra;
        double hy = cy + (ey /= el) * rb;
        double hz = cz + (ez /= el) * ra;
        if (this.shimmer.get()) {
            float shim = 0.2f * a * (1.0f - Easing.smoothstep(0.2f, 0.9f, p));
            this.drawShell(f, cx, cy, cz, ra, rb, shim);
        }
        this.cells = 0;
        double s = 0.13 * this.cellSize.get() * (double)fx.size;
        int columns = Math.max(6, (int)Math.round(Math.PI * 2 * ra / (1.5 * s)));
        columns += columns % 2;
        double colStep = Math.PI * 2 / (double)columns;
        double rowStep = Math.sqrt(3.0) * s;
        int rows = (int)Math.floor(rb * 0.82 / rowStep);
        double front = 2.3 * (double)fx.size * (double)Easing.outQuad(Easing.clamp01(p / 0.85f));
        Camera cam = Vfx.camera();
        for (int col = 0; col < columns; ++col) {
            double theta = (double)col * colStep;
            double shift = (double)(col % 2) * rowStep * 0.5;
            for (int row = -rows; row <= rows; ++row) {
                float base;
                float trail;
                double off;
                float wave;
                double vz;
                double vy;
                double yLocal = (double)row * rowStep + shift;
                if (Math.abs(yLocal) > rb * 0.86) continue;
                double ringR = ra * Math.sqrt(Math.max(0.0, 1.0 - yLocal / rb * (yLocal / rb)));
                double px = cx + Math.cos(theta) * ringR;
                double py = cy + yLocal;
                double pz = cz + Math.sin(theta) * ringR;
                double nx = Math.cos(theta);
                double ny = yLocal / rb * (ra / rb);
                double nz = Math.sin(theta);
                double vx = f.rx(px) - cam.posX;
                if (nx * vx + ny * (vy = f.ry(py) - cam.posY) + nz * (vz = f.rz(pz) - cam.posZ) > 0.0) continue;
                double dx = px - hx;
                double dy = py - hy;
                double dz = pz - hz;
                double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                float patch = (float)Math.exp(-(d * d) / 0.12) * (1.0f - Easing.smoothstep(0.1f, 0.45f, p));
                float glow = Math.max(patch, Math.max(wave = (float)Math.exp(-(off = (d - front) / 0.22) * off) * (1.0f - 0.6f * Easing.smoothstep(0.8f, 2.6f, (float)d)), trail = d < front ? 0.3f * (float)Math.exp(-(front - d) * 2.5) : 0.0f));
                float k = Math.max(glow, base = this.shimmer.get() ? 0.1f * (1.0f - Easing.smoothstep(0.6f, 2.0f, (float)d)) : 0.0f) * a;
                if (k <= 0.01f) continue;
                int c = this.color.getColor(Easing.clamp01((float)(d / 1.8)));
                this.keep(px, py, pz, theta, yLocal, s * (0.92 - 0.08 * (double)glow), c, k, glow);
            }
        }
        RenderState.translucent(false);
        for (i = 0; i < this.cells; ++i) {
            this.cell(f, i, ra, rb, HexShieldStyle.alpha(this.cellColor[i], Math.min(1.0f, this.cellK[i] * (0.45f + 0.5f * this.cellGlow[i]))), 1.0f);
        }
        RenderState.additive();
        for (i = 0; i < this.cells; ++i) {
            this.cell(f, i, ra, rb, HexShieldStyle.alpha(Neon.tint(this.cellColor[i]), Math.min(1.0f, this.cellK[i] * 0.8f * this.cellGlow[i])), 0.9f);
        }
        for (i = 0; i < this.cells; ++i) {
            if (!(this.cellGlow[i] > 0.45f)) continue;
            Vfx.sprite(Textures.GLOW, f.rx(this.cellX[i]), f.ry(this.cellY[i]), f.rz(this.cellZ[i]), this.cellS[i] * 2.6, 0.0f, HexShieldStyle.alpha(this.cellColor[i], 0.3f * this.cellK[i] * this.cellGlow[i]));
        }
    }

    private void keep(double px, double py, double pz, double theta, double yLocal, double s, int c, float k, float glow) {
        if (this.cells >= 600) {
            return;
        }
        int i = this.cells++;
        this.cellX[i] = px;
        this.cellY[i] = py;
        this.cellZ[i] = pz;
        this.cellTheta[i] = theta;
        this.cellLocalY[i] = yLocal;
        this.cellS[i] = s;
        this.cellColor[i] = c;
        this.cellK[i] = k;
        this.cellGlow[i] = glow;
    }

    private void cell(FxFrame f, int i, double ra, double rb, int color, float scale) {
        double theta = this.cellTheta[i];
        double yLocal = this.cellLocalY[i];
        double s = this.cellS[i] * (double)scale;
        double tx = -Math.sin(theta);
        double tz = Math.cos(theta);
        double slope = -(yLocal / (rb * rb)) * ra * ra / Math.max(0.001, ra * Math.sqrt(Math.max(1.0E-4, 1.0 - yLocal / rb * (yLocal / rb))));
        double ux = Math.cos(theta) * slope;
        double uy = 1.0;
        double uz = Math.sin(theta) * slope;
        double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
        double x = f.rx(this.cellX[i]);
        double y = f.ry(this.cellY[i]);
        double z = f.rz(this.cellZ[i]);
        Vfx.quadUV(Textures.HEX_FILL, x - tx * s - ux * s, y - (uy /= ul) * s, z - tz * s - (uz /= ul) * s, 0.0, 1.0, color, x + tx * s - (ux /= ul) * s, y - uy * s, z + tz * s - uz * s, 1.0, 1.0, color, x + tx * s + ux * s, y + uy * s, z + tz * s + uz * s, 1.0, 0.0, color, x - tx * s + ux * s, y + uy * s, z - tz * s + uz * s, 0.0, 0.0, color);
    }

    private void drawShell(FxFrame f, double cx, double cy, double cz, double ra, double rb, float a) {
        if (a <= 0.003f) {
            return;
        }
        int around = 28;
        int rings = 14;
        Distortion.begin(f.frameId, 0.0f, this.color.getColor(0.5f), 0.9f, a, false);
        for (int j = 0; j < rings; ++j) {
            double lat0 = -1.5707963267948966 + Math.PI * (double)j / (double)rings;
            double lat1 = -1.5707963267948966 + Math.PI * (double)(j + 1) / (double)rings;
            for (int i = 0; i < around; ++i) {
                double lon0 = Math.PI * 2 * (double)i / (double)around;
                double lon1 = Math.PI * 2 * (double)(i + 1) / (double)around;
                HexShieldStyle.shellVertex(f, cx, cy, cz, ra, rb, lat0, lon0);
                HexShieldStyle.shellVertex(f, cx, cy, cz, ra, rb, lat0, lon1);
                HexShieldStyle.shellVertex(f, cx, cy, cz, ra, rb, lat1, lon1);
                HexShieldStyle.shellVertex(f, cx, cy, cz, ra, rb, lat1, lon0);
            }
        }
        Distortion.end();
    }

    private static void shellVertex(FxFrame f, double cx, double cy, double cz, double ra, double rb, double lat, double lon) {
        double cl = Math.cos(lat);
        double dx = cl * Math.cos(lon);
        double dy = Math.sin(lat);
        double dz = cl * Math.sin(lon);
        double nx = dx / ra;
        double ny = dy / rb;
        double nz = dz / ra;
        double nl = Math.sqrt(nx * nx + ny * ny + nz * nz);
        Distortion.vertex(f.rx(cx + dx * ra), f.ry(cy + dy * rb), f.rz(cz + dz * ra), nx / nl, ny / nl, nz / nl);
    }
}

