/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.search.SearchList;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.PresetSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiScreen;

public final class PresetsWidget
extends Widget
implements SearchList {
    private static final float CHIP_H = 22.0f;
    private static final float GAP = 6.0f;
    private static final float TEXT = 9.0f;
    private static final int MAX_CHIPS = 64;
    private final PresetSetting setting;
    private final float[] chipX = new float[64];
    private final float[] chipY = new float[64];
    private final float[] chipW = new float[64];
    private final float[] chipHover = new float[64];
    private int chipCount;
    private float chipsH = 22.0f;
    private final Pill apply = new Pill();
    private final Pill save = new Pill();
    private final Pill copy = new Pill();
    private final Pill paste = new Pill();
    private String removeArmed;
    private long removeUntil;
    private String status;
    private long statusUntil;

    public PresetsWidget(PresetSetting setting) {
        this.setting = setting;
    }

    @Override
    public float height() {
        return this.chipsH + 10.0f + 24.0f + 26.0f + 6.0f;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    private static float chipWidth(PresetSetting.Chip chip) {
        return 24.0f + Ui.width(chip.name, 9.0f) + 10.0f;
    }

    private void layout(List<PresetSetting.Chip> chips, boolean custom) {
        float cx = this.x;
        float cy = this.y;
        this.chipCount = Math.min(63, chips.size());
        for (int i = 0; i <= this.chipCount; ++i) {
            float cw;
            boolean isCustom;
            boolean bl = isCustom = i == this.chipCount;
            if (isCustom && !custom) break;
            float f = isCustom ? Ui.width("Custom", 9.0f) + 22.0f : (cw = PresetsWidget.chipWidth(chips.get(i)) + (chips.get((int)i).removable ? 12.0f : 0.0f));
            if (cx > this.x && cx + cw > this.x + this.w) {
                cx = this.x;
                cy += 28.0f;
            }
            this.chipX[i] = cx;
            this.chipY[i] = cy;
            this.chipW[i] = cw;
            cx += cw + 6.0f;
        }
        this.chipsH = cy - this.y + 22.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        List<PresetSetting.Chip> chips = this.setting.chips();
        String current = this.setting.current();
        boolean custom = "custom".equals(current);
        this.layout(chips, custom);
        long now = System.currentTimeMillis();
        if (now > this.removeUntil) {
            this.removeArmed = null;
        }
        PresetSetting.Chip shown = null;
        for (int i = 0; i <= this.chipCount; ++i) {
            int text;
            boolean selected;
            boolean isCustom;
            boolean bl = isCustom = i == this.chipCount;
            if (isCustom && !custom) break;
            PresetSetting.Chip chip = isCustom ? null : chips.get(i);
            boolean bl2 = selected = isCustom || chip.id.equals(current);
            if (selected && chip != null) {
                shown = chip;
            }
            boolean over = mx >= this.chipX[i] && mx < this.chipX[i] + this.chipW[i] && my >= this.chipY[i] && my < this.chipY[i] + 22.0f;
            this.chipHover[i] = Easing.approach(this.chipHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            float cx = this.chipX[i];
            float cy = this.chipY[i];
            float cw = this.chipW[i];
            if (selected) {
                Ui.glow(cx + cw / 2.0f, cy + 11.0f, cw * 1.1f, ColorUtil.withAlpha(accent, 0.14f));
                Ui.roundRect(cx, cy, cw, 22.0f, 11.0f, Theme.ACCENT_SOFT);
                Ui.accentOutline(cx, cy, cw, 22.0f, 11.0f, 1.0f, accent);
            } else {
                Ui.surface(cx, cy, cw, 22.0f, 11.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.chipHover[i]));
            }
            int n = text = selected ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.chipHover[i]);
            if (isCustom) {
                Ui.textMiddle("Custom", cx + 11.0f, cy + 11.0f, 9.0f, text, true);
                continue;
            }
            Pill.dot(cx + 12.0f, cy + 11.0f, 4.2f, chip.colorA, chip.colorB, chip.mode);
            Ui.textMiddle(chip.name, cx + 22.0f, cy + 11.0f, 9.0f, text, selected);
            if (!chip.removable || !(this.chipHover[i] > 0.01f) && !chip.id.equals(this.removeArmed)) continue;
            boolean armed = chip.id.equals(this.removeArmed);
            float rx = cx + cw - 12.0f;
            float ry = cy + 11.0f;
            Ui.circle(rx, ry, 5.5f, armed ? Theme.DANGER : ColorUtil.withAlpha(Theme.TEXT_MUTED, 0.35f * this.chipHover[i]));
            Ui.textMiddle("\u00d7", rx - Ui.width("\u00d7", 8.6f) / 2.0f, ry - 0.5f, 8.6f, armed ? -1 : Theme.TEXT_DIM, false);
        }
        float ry = this.y + this.chipsH + 10.0f;
        if (shown != null) {
            Pill.dot(this.x + 7.0f, ry + 10.0f, 5.5f, shown.colorA, shown.colorB, shown.mode);
            String label = Ui.ellipsize("Suggested color of " + shown.name, 8.6f, this.w - 170.0f, false);
            Ui.textMiddle(label, this.x + 18.0f, ry + 10.0f, 8.6f, Theme.TEXT_DIM, false);
            String a = "Apply suggested color";
            this.apply.layout(this.x + this.w - (Ui.width(a, 8.8f) + 20.0f), ry, a);
            this.apply.draw(a, mx, my, dt, accent, true, true);
        } else {
            this.apply.w = 0.0f;
            Ui.textMiddle("Custom: your own mix of settings", this.x, ry + 10.0f, 8.6f, Theme.TEXT_MUTED, false);
        }
        float by = ry + 26.0f;
        float bx = this.x;
        bx += this.save.layout(bx, by, "Save as preset") + 6.0f;
        bx += this.copy.layout(bx, by, "Copy code") + 6.0f;
        this.paste.layout(bx, by, "Paste code");
        this.save.draw("Save as preset", mx, my, dt, accent, false, true);
        this.copy.draw("Copy code", mx, my, dt, accent, false, true);
        this.paste.draw("Paste code", mx, my, dt, accent, false, true);
        long clock = ClientClock.millis();
        if (this.status != null && clock < this.statusUntil) {
            float a = Easing.clamp01((float)(this.statusUntil - clock) / 400.0f);
            float sx = this.paste.x + this.paste.w + 10.0f;
            Ui.pushAlpha(a);
            Ui.textMiddleHeavy(Ui.ellipsizeHeavy(this.status, 8.4f, this.x + this.w - sx), sx, by + 10.0f, 8.4f, accent | 0xFF000000);
            Ui.popAlpha();
        }
    }

    private void say(String message) {
        this.status = message;
        this.statusUntil = ClientClock.millis() + 3200L;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my)) {
            return false;
        }
        List<PresetSetting.Chip> chips = this.setting.chips();
        for (int i = 0; i < this.chipCount && i < chips.size(); ++i) {
            if (!(mx >= this.chipX[i]) || !(mx < this.chipX[i] + this.chipW[i]) || !(my >= this.chipY[i]) || !(my < this.chipY[i] + 22.0f)) continue;
            PresetSetting.Chip chip = chips.get(i);
            if (button == 1) {
                GuiScreen.func_146275_d((String)this.setting.codeOf(chip.id));
                this.say("Code of " + chip.name + " copied");
                ModSounds.gui(Sfx.SUCCESS);
            } else if (button == 0 && chip.removable && mx >= this.chipX[i] + this.chipW[i] - 20.0f) {
                if (chip.id.equals(this.removeArmed)) {
                    this.setting.remove(chip.id);
                    this.removeArmed = null;
                    this.say("Removed " + chip.name);
                    ModSounds.gui(Sfx.CLICK);
                } else {
                    this.removeArmed = chip.id;
                    this.removeUntil = System.currentTimeMillis() + 3000L;
                    this.say("Click \u00d7 again to remove " + chip.name);
                    ModSounds.gui(Sfx.CONFIRM);
                }
            } else if (button == 0) {
                this.setting.apply(chip.id);
                ModSounds.gui(Sfx.SUCCESS);
            }
            return true;
        }
        if (button != 0) {
            return true;
        }
        if (this.apply.w > 0.0f && this.apply.contains(mx, my)) {
            this.setting.applySuggestedColor(this.setting.current());
            this.say("Colors set to the suggestion");
            ModSounds.gui(Sfx.SUCCESS);
        } else if (this.save.contains(mx, my)) {
            String id = this.setting.saveCurrent();
            this.say("Saved as \"" + id.substring("user:".length()) + "\"");
            ModSounds.gui(Sfx.SUCCESS);
        } else if (this.copy.contains(mx, my)) {
            GuiScreen.func_146275_d((String)this.setting.exportCode());
            this.say("Preset code copied");
            ModSounds.gui(Sfx.SUCCESS);
        } else if (this.paste.contains(mx, my)) {
            String result = this.setting.importCode(GuiScreen.func_146277_j());
            this.say(result);
            ModSounds.gui(result.startsWith("Added") ? Sfx.SUCCESS : Sfx.ERROR);
        }
        return true;
    }

    @Override
    public void searchItems(SearchList.Items out) {
        for (PresetSetting.Chip chip : this.setting.chips()) {
            out.item(chip.id, chip.name, chip.description, "preset");
        }
    }

    @Override
    public void searchFilter(Set<Object> keys) {
    }

    @Override
    public float reveal(Object key) {
        List<PresetSetting.Chip> chips = this.setting.chips();
        for (int i = 0; i < this.chipCount && i < chips.size(); ++i) {
            if (!chips.get((int)i).id.equals(key)) continue;
            return this.chipY[i] - this.y;
        }
        return 0.0f;
    }

    @Override
    public float revealHeight(Object key) {
        return 22.0f;
    }

    @Override
    public int searchVersion() {
        int v = 1;
        for (PresetSetting.Chip chip : this.setting.chips()) {
            v = v * 31 + chip.id.hashCode();
        }
        return v;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        List<PresetSetting.Chip> chips = this.setting.chips();
        for (int i = 0; i < this.chipCount && i < chips.size(); ++i) {
            if (!(mx >= this.chipX[i]) || !(mx < this.chipX[i] + this.chipW[i]) || !(my >= this.chipY[i]) || !(my < this.chipY[i] + 22.0f)) continue;
            return chips.get((int)i).description + "  (right-click: copy code)";
        }
        if (this.apply.w > 0.0f && this.apply.contains(mx, my)) {
            return "Sets the glow color to this preset's suggestion";
        }
        if (this.save.contains(mx, my)) {
            return "Keeps the current settings (and colors) as a preset of your own";
        }
        if (this.copy.contains(mx, my)) {
            return "Copies the current settings as a short code to share";
        }
        if (this.paste.contains(mx, my)) {
            return "Adds the preset whose code is on the clipboard";
        }
        return null;
    }
}

