/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuIcons;
import com.furiah.visuals.gui.SectionCategories;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.popup.Popover;
import com.furiah.visuals.gui.popup.Popovers;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class SectionsPopover
extends Popover {
    private static final float PAD = 5.0f;
    private final Host host;
    private final List<Object> rows = new ArrayList<Object>();
    private final Map<Module, float[]> anim = new IdentityHashMap<Module, float[]>();

    SectionsPopover(Host host, List<Module> modules) {
        this.host = host;
        for (String category : SectionCategories.NAMES) {
            List<Module> in = SectionCategories.in(category, modules);
            if (in.isEmpty()) continue;
            this.rows.add(category);
            this.rows.addAll(in);
        }
    }

    private static float row() {
        return Math.max(17.0f, Density.row());
    }

    private static float titleH() {
        return 13.0f;
    }

    @Override
    protected float preferredW() {
        return 210.0f;
    }

    @Override
    protected float preferredH() {
        float h = 10.0f;
        for (Object r : this.rows) {
            h += r instanceof Module ? SectionsPopover.row() : SectionsPopover.titleH();
        }
        return h;
    }

    private float[] anim(Module m) {
        float[] a = this.anim.get(m);
        if (a == null) {
            a = new float[]{0.0f, 0.0f};
            this.anim.put(m, a);
        }
        return a;
    }

    private float dotX() {
        return this.x + this.w - 5.0f - 10.0f;
    }

    private boolean onDot(float mx, float my, float ry) {
        return Math.abs(mx - this.dotX()) <= 8.0f && my >= ry && my < ry + SectionsPopover.row();
    }

    @Override
    protected void renderContent(float mx, float my, float dt, int accent) {
        float ry = this.y + 5.0f;
        float ts = Density.text();
        float small = Density.small();
        Module shown = this.host.shown();
        for (Object r : this.rows) {
            boolean sel;
            if (!(r instanceof Module)) {
                String t = ((String)r).toUpperCase(Locale.ROOT);
                Ui.textMiddle(t, this.x + 5.0f + 6.0f, ry + SectionsPopover.titleH() / 2.0f + 1.0f, 6.6f, Theme.TEXT_MUTED, true);
                ry += SectionsPopover.titleH();
                continue;
            }
            Module m = (Module)r;
            float rh = SectionsPopover.row();
            float cy = ry + rh / 2.0f;
            boolean over = mx >= this.x && mx < this.x + this.w && my >= ry && my < ry + rh;
            boolean dot = over && this.onDot(mx, my, ry);
            float[] a = this.anim(m);
            a[0] = Easing.approach(a[0], over && !dot ? 1.0f : 0.0f, 18.0f, dt);
            a[1] = Easing.approach(a[1], dot ? 1.0f : 0.0f, 18.0f, dt);
            boolean bl = sel = m == shown;
            if (sel) {
                Ui.roundRect(this.x + 5.0f, ry + 1.0f, this.w - 10.0f, rh - 2.0f, 5.0f, Theme.ACCENT_SOFT);
            } else if (a[0] > 0.01f) {
                Ui.roundRect(this.x + 5.0f, ry + 1.0f, this.w - 10.0f, rh - 2.0f, 5.0f, ColorUtil.mulAlpha(Theme.SURFACE_HOVER, a[0]));
            }
            MenuIcons.section(m.getId(), this.x + 5.0f + 11.0f, cy, Math.min(10.0f, rh * 0.5f), sel ? accent : ColorUtil.lerp(Theme.TEXT_MUTED, Theme.TEXT_DIM, 0.4f + 0.6f * a[0]));
            float tx = this.x + 5.0f + 22.0f;
            float room = this.dotX() - 10.0f - tx;
            String name = Ui.ellipsize(m.getName(), ts, room * 0.62f, sel);
            Ui.textMiddle(name, tx, cy, ts, sel ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, a[0]), sel);
            String summary = m.summary();
            if (summary != null) {
                float sx = tx + (sel ? Ui.widthBold(name, ts) : Ui.width(name, ts)) + 6.0f;
                Ui.textMiddle(Ui.ellipsize(summary, small, this.dotX() - 10.0f - sx, false), sx, cy, small, Theme.TEXT_MUTED, false);
            }
            FuriahScreen.navDot(this.dotX(), cy, m.isEnabled(), a[1], accent, Density.compact() ? 2.4f : 2.8f);
            ry += rh;
        }
    }

    private Object[] at(float mx, float my) {
        if (mx < this.x || mx >= this.x + this.w) {
            return null;
        }
        float ry = this.y + 5.0f;
        for (Object r : this.rows) {
            float rh;
            float f = rh = r instanceof Module ? SectionsPopover.row() : SectionsPopover.titleH();
            if (r instanceof Module && my >= ry && my < ry + rh) {
                return new Object[]{r, this.onDot(mx, my, ry)};
            }
            ry += rh;
        }
        return null;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        Object[] hit = this.at(mx, my);
        if (hit == null || button != 0) {
            return true;
        }
        Module m = (Module)hit[0];
        if (((Boolean)hit[1]).booleanValue()) {
            m.setEnabled(!m.isEnabled());
            ModSounds.toggle(m.isEnabled());
            return true;
        }
        if (m != this.host.shown()) {
            ModSounds.gui(Sfx.SECTION);
        }
        Popovers.close(this);
        this.host.open(m);
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        Object[] hit = this.at(mx, my);
        if (hit == null) {
            return null;
        }
        Module m = (Module)hit[0];
        return (Boolean)hit[1] != false ? "Turn " + m.getName() + (m.isEnabled() ? " off" : " on") : m.getDescription();
    }

    float[] rowForTest(String id, boolean dot) {
        float ry = this.y + 5.0f;
        for (Object r : this.rows) {
            float rh;
            float f = rh = r instanceof Module ? SectionsPopover.row() : SectionsPopover.titleH();
            if (r instanceof Module && ((Module)r).getId().equals(id)) {
                return new float[]{dot ? this.dotX() : this.x + 5.0f + 40.0f, ry + rh / 2.0f};
            }
            ry += rh;
        }
        return null;
    }

    static interface Host {
        public void open(Module var1);

        public Module shown();
    }
}

