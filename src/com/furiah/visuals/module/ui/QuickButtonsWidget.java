/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.module.ui;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import net.minecraft.client.Minecraft;

final class QuickButtonsWidget
extends Widget {
    private static final float H = 22.0f;
    private static final float TEXT = 9.0f;
    private static final String APPLY = "Apply mod theme to all";
    private static final String BACK = "Back to vanilla";
    private static final String MOVE = "Move HUD";
    private final UiModule module;
    private float hoverApply;
    private float hoverBack;
    private float hoverMove;
    private float applyX;
    private float applyW;
    private float backX;
    private float backW;
    private float moveX;
    private float moveW;

    QuickButtonsWidget(UiModule module) {
        this.module = module;
    }

    @Override
    public float height() {
        return 32.0f;
    }

    private void layout() {
        this.applyX = this.x;
        this.applyW = Ui.width(APPLY, 9.0f) + 26.0f;
        this.backX = this.applyX + this.applyW + 6.0f;
        this.backW = Ui.width(BACK, 9.0f) + 26.0f;
        this.moveW = Ui.width(MOVE, 9.0f) + 26.0f;
        this.moveX = this.x + this.w - this.moveW;
    }

    private static boolean inWorld() {
        return Minecraft.func_71410_x().field_71441_e != null;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        this.layout();
        float by = this.y + 3.0f;
        boolean overApply = mx >= this.applyX && mx < this.applyX + this.applyW && my >= by && my < by + 22.0f;
        boolean overBack = mx >= this.backX && mx < this.backX + this.backW && my >= by && my < by + 22.0f;
        boolean overMove = mx >= this.moveX && mx < this.moveX + this.moveW && my >= by && my < by + 22.0f;
        this.hoverApply = Easing.approach(this.hoverApply, overApply ? 1.0f : 0.0f, 16.0f, dt);
        this.hoverBack = Easing.approach(this.hoverBack, overBack ? 1.0f : 0.0f, 16.0f, dt);
        this.hoverMove = Easing.approach(this.hoverMove, overMove && QuickButtonsWidget.inWorld() ? 1.0f : 0.0f, 16.0f, dt);
        Ui.roundRect(this.applyX, by, this.applyW, 22.0f, 11.0f, ColorUtil.lerp(Theme.ACCENT_SOFT, Theme.ACCENT_SOFT_HOVER, this.hoverApply));
        Ui.accentOutline(this.applyX, by, this.applyW, 22.0f, 11.0f, 0.9f, accent);
        Ui.textMiddle(APPLY, this.applyX + 13.0f, by + 11.0f, 9.0f, Theme.TEXT, true);
        Ui.surface(this.backX, by, this.backW, 22.0f, 11.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.hoverBack));
        Ui.textMiddle(BACK, this.backX + 13.0f, by + 11.0f, 9.0f, ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.hoverBack), false);
        float moveA = QuickButtonsWidget.inWorld() ? 1.0f : 0.45f;
        Ui.pushAlpha(moveA);
        Ui.surface(this.moveX, by, this.moveW, 22.0f, 11.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.hoverMove));
        Ui.outline(this.moveX, by, this.moveW, 22.0f, 11.0f, 0.9f, ColorUtil.lerp(Theme.ACCENT_LINE, Theme.ACCENT, this.hoverMove));
        Ui.textMiddle(MOVE, this.moveX + 13.0f, by + 11.0f, 9.0f, ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.hoverMove), false);
        Ui.popAlpha();
        int on = this.module.onCount();
        int all = this.module.sections().size();
        String state = on == 0 ? "All vanilla" : (on == all ? "All " + all + " restyled" : on + " of " + all + " restyled");
        float stateX = this.backX + this.backW + 10.0f;
        if (stateX + Ui.width(state, 8.5f) < this.moveX - 8.0f) {
            Ui.textMiddle(state, stateX, by + 11.0f, 8.5f, Theme.TEXT_MUTED, false);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        this.layout();
        float by = this.y + 3.0f;
        if (my >= by && my < by + 22.0f) {
            if (mx >= this.applyX && mx < this.applyX + this.applyW) {
                this.module.applyThemeToAll();
            } else if (mx >= this.backX && mx < this.backX + this.backW) {
                this.module.backToVanilla();
            } else if (mx >= this.moveX && mx < this.moveX + this.moveW) {
                if (QuickButtonsWidget.inWorld()) {
                    this.module.openMoveHud();
                } else {
                    ModSounds.gui(Sfx.ERROR);
                }
            }
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        this.layout();
        float by = this.y + 3.0f;
        if (my < by || my >= by + 22.0f) {
            return null;
        }
        if (mx >= this.applyX && mx < this.applyX + this.applyW) {
            return "Turns every mini section on, in the mod's themed style (the island's look)";
        }
        if (mx >= this.backX && mx < this.backX + this.backW) {
            return "Turns every mini section off: the game looks exactly as vanilla (your settings stay)";
        }
        if (mx >= this.moveX && mx < this.moveX + this.moveW) {
            return QuickButtonsWidget.inWorld() ? "Place the scoreboard, chat, hotbar and island: drag, scroll to resize, right-click to reset" : "Join a world first: Move HUD places the HUD over the game";
        }
        return null;
    }
}

