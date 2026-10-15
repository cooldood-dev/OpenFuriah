/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.trails;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.trails.TrailPreview;
import com.furiah.visuals.module.trails.TrailPreviews;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;

final class TrailPreviewWidget
extends Widget {
    private static final String[] MOVES = new String[]{"Walk", "Sprint", "Jump", "Sneak", "Stop"};
    private static final String[] VIEWS = new String[]{"Side", "Behind", "Orbit", "Dark", "Day", "Other player"};
    private static final float RADIUS = 8.0f;
    static TrailPreviewWidget lastShown;
    private final TrailsModule module;
    private final Pill[] movePills = new Pill[MOVES.length];
    private final Pill[] viewPills = new Pill[VIEWS.length];
    private float buttonsH = 45.0f;
    private boolean dragging;
    private float lastX;
    private float lastY;
    private final TrailStyleBase[] run = new TrailStyleBase[3];

    TrailPreviewWidget(TrailsModule module) {
        int i;
        this.module = module;
        for (i = 0; i < this.movePills.length; ++i) {
            this.movePills[i] = new Pill();
        }
        for (i = 0; i < this.viewPills.length; ++i) {
            this.viewPills[i] = new Pill();
        }
        module.previews().day = MenuMemory.previewDay(module.getId());
    }

    private float stageH() {
        return Math.max(96.0f, Math.min(230.0f, (float)Math.round(this.w * 0.42f)));
    }

    @Override
    public float height() {
        if (this.w > 0.0f) {
            this.buttonsH = this.lines(MOVES, true) * 25.0f + this.lines(VIEWS, false) * 25.0f - 5.0f;
        }
        return this.stageH() + 6.0f + this.buttonsH + 2.0f;
    }

    private float lines(String[] labels, boolean moves) {
        float tx = 0.0f;
        int n = 1;
        for (int i = 0; i < labels.length; ++i) {
            float gap;
            float tw = Ui.width(labels[i], 8.8f) + 20.0f;
            float f = gap = !moves && (i == 3 || i == 5) ? 12.0f : 0.0f;
            if (tx > 0.0f && tx + gap + tw > this.w) {
                tx = 0.0f;
                ++n;
                gap = 0.0f;
            }
            tx += gap + tw + 5.0f;
        }
        return n;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        lastShown = this;
        TrailPreviews pv = this.module.previews();
        float sx = this.x;
        float sy = this.y;
        float sw = this.w;
        float sh = this.stageH();
        if (!Ui.clippedOut(sx, sy, sw, sh)) {
            int tex = pv.drawBig(Math.max(16, Math.round(sw * Ui.px)), Math.max(16, Math.round(sh * Ui.px)));
            if (tex > 0) {
                Ui.roundedImage(tex, sx, sy, sw, sh, 8.0f, 0.0f, 1.0f, 1.0f, 0.0f, -1);
            } else {
                Ui.gradientV(sx, sy, sw, sh, 8.0f, pv.day ? -13740654 : -15723493, pv.day ? -9801604 : -15065305);
            }
            Ui.outline(sx, sy, sw, sh, 8.0f, 0.8f, 0x24FFFFFF);
        }
        String note = this.note();
        float ns = 7.4f;
        float nw = Ui.width(note, ns) + 12.0f;
        Ui.roundRect(sx + 6.0f, sy + 6.0f, Math.min(nw, sw - 12.0f), 13.0f, 6.5f, -1610612736);
        Ui.textMiddle(Ui.ellipsize(note, ns, sw - 24.0f, false), sx + 12.0f, sy + 12.5f, ns, -251658241, false);
        float ty = this.y + sh + 6.0f;
        ty = this.row(MOVES, this.movePills, ty, mx, my, dt, accent, true);
        ty = this.row(VIEWS, this.viewPills, ty + 20.0f + 5.0f, mx, my, dt, accent, false);
        this.buttonsH = ty + 20.0f - (this.y + sh + 6.0f);
    }

    private float row(String[] labels, Pill[] pills, float top, float mx, float my, float dt, int accent, boolean moves) {
        TrailPreviews pv = this.module.previews();
        float tx = this.x;
        float ty = top;
        for (int i = 0; i < labels.length; ++i) {
            float gap;
            float tw = Ui.width(labels[i], 8.8f) + 20.0f;
            float f = gap = !moves && (i == 3 || i == 5) ? 12.0f : 0.0f;
            if (tx > this.x && tx + gap + tw > this.x + this.w) {
                tx = this.x;
                ty += 25.0f;
                gap = 0.0f;
            }
            pills[i].layout(tx += gap, ty, labels[i]);
            boolean lit = moves ? pv.big().move.ordinal() == i : (i < 3 ? pv.view.ordinal() == i : (i < 5 ? i == 4 == pv.day : pv.showOther));
            pills[i].draw(labels[i], mx, my, dt, accent, lit, true);
            tx += tw + 5.0f;
        }
        return ty;
    }

    private String note() {
        int n = this.module.runningStyles(this.run);
        StringBuilder b = new StringBuilder();
        boolean sprintOnly = false;
        for (int k = 0; k < n; ++k) {
            if (k > 0) {
                b.append(" + ");
            }
            b.append(this.run[k].getType().displayName());
            sprintOnly |= this.run[k].sprintOnly();
        }
        if (sprintOnly && this.module.previews().big().move != TrailPreview.Move.SPRINT) {
            b.append(n > 1 ? " (some only while sprinting)" : " (only while sprinting)");
        }
        if (this.module.previews().showOther) {
            b.append(this.module.otherColor.get() == TrailsModule.OtherColor.TEAM ? " \u00b7 another player in the red team" : " \u00b7 another player");
        }
        return this.module.isEnabled() ? b.toString() : b + " (Trails is off: this is how it would look)";
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        int i;
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        for (i = 0; i < this.movePills.length; ++i) {
            if (!this.movePills[i].contains(mx, my)) continue;
            this.pressMove(i);
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        for (i = 0; i < this.viewPills.length; ++i) {
            if (!this.viewPills[i].contains(mx, my)) continue;
            this.pressView(i);
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        if (my < this.y + this.stageH()) {
            this.dragging = true;
            this.lastX = mx;
            this.lastY = my;
        }
        return true;
    }

    @Override
    public void mouseDrag(float mx, float my) {
        if (!this.dragging) {
            return;
        }
        TrailPreviews pv = this.module.previews();
        float dx = mx - this.lastX;
        float dy = my - this.lastY;
        if (dx != 0.0f || dy != 0.0f) {
            pv.view = TrailPreviews.View.ORBIT;
            pv.orbitYaw += dx * 0.8f;
            pv.orbitPitch = Math.max(-5.0f, Math.min(60.0f, pv.orbitPitch + dy * 0.5f));
            pv.draggedAt = ClientClock.nanos();
        }
        this.lastX = mx;
        this.lastY = my;
    }

    @Override
    public void mouseUp(float mx, float my) {
        this.dragging = false;
    }

    @Override
    public boolean isDragging() {
        return this.dragging;
    }

    void pressMove(int i) {
        this.module.previews().big().move = TrailPreview.Move.values()[i];
    }

    void pressView(int i) {
        TrailPreviews pv = this.module.previews();
        if (i < 3) {
            pv.view = TrailPreviews.View.values()[i];
        } else if (i < 5) {
            pv.day = i == 4;
            MenuMemory.previewDay(this.module.getId(), pv.day);
        } else {
            pv.showOther = !pv.showOther;
        }
    }

    @Override
    public String tooltip(float mx, float my) {
        int i;
        for (i = 0; i < this.movePills.length; ++i) {
            if (!this.movePills[i].contains(mx, my)) continue;
            switch (i) {
                case 0: {
                    return "The figure walks (4.3 blocks/s)";
                }
                case 1: {
                    return "The figure sprints (5.6 blocks/s): Speed Scaling makes the trail longer, wider and brighter";
                }
                case 2: {
                    return "The figure walks and jumps: each jump draws its arc";
                }
                case 3: {
                    return "The figure sneaks (only with Sneaking on under Movement, dimmer with Sneak Dim)";
                }
            }
            return "The figure stops: what When I Stop does";
        }
        for (i = 0; i < this.viewPills.length; ++i) {
            if (!this.viewPills[i].contains(mx, my)) continue;
            switch (i) {
                case 0: {
                    return "The camera sees the whole figure-eight from the side";
                }
                case 1: {
                    return "The camera follows the figure from behind, like F5";
                }
                case 2: {
                    return "The camera circles the scene (drag the preview to turn it yourself)";
                }
                case 3: {
                    return "A dark backdrop, so the trail shows clearly (a dark style's on a lighter slate)";
                }
                case 4: {
                    return "The preview by day, to check its colors in daylight";
                }
            }
            return "A second figure runs along with Other Players' Color (Team color: a player of the red team)";
        }
        if (my < this.y + this.stageH()) {
            return "The styles that run, as they look with their settings now. Drag to turn the camera.";
        }
        return null;
    }
}

