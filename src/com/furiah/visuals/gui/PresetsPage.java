/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.PresetManager;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.search.SearchEntry;
import com.furiah.visuals.gui.search.SearchIndex;
import com.furiah.visuals.gui.search.SearchQuery;
import com.furiah.visuals.gui.search.SearchResult;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.ScrollBar;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.TextSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiScreen;

final class PresetsPage {
    private static final float TOP = 64.0f;
    private static final float FIELD_H = 22.0f;
    private static final int MODIFIED = -19129;
    private final PresetManager presets = FuriahsVisuals.instance.getPresets();
    private final ScrollBar bar = new ScrollBar();
    private final Pill save = new Pill();
    private final Pill importCode = new Pill();
    private final Pill folder = new Pill();
    private final SimpleDateFormat date = new SimpleDateFormat("MMM d, yyyy \u00b7 HH:mm", Locale.ENGLISH);
    private RowPills[] rows = new RowPills[0];
    private int hoverIndex = -1;
    private float x;
    private float y;
    private float w;
    private float h;
    private float listY;
    private float listH;
    private float fieldX;
    private float fieldW;
    private boolean fieldFocused;
    private String fieldText = "";
    private float caret;
    private String renaming;
    private String renameText = "";
    private String deleteArmed;
    private long deleteUntil;
    private String hoverRow;
    private String lastClick;
    private long lastClickMs;
    private String message;
    private boolean messageError;
    private long messageUntil;
    private float pencilX = -1.0f;
    private String filterText = "";
    private SearchQuery filterQuery = SearchQuery.of("");
    private final List<PresetManager.Preset> filtered = new ArrayList<PresetManager.Preset>();
    private final List<SearchResult> filterResults = new ArrayList<SearchResult>();
    private List<PresetManager.Preset> filteredFrom;
    private int filteredFromSize = -1;
    private float restore = -1.0f;
    private float extraTop;

    PresetsPage() {
    }

    private static float rowH() {
        return Density.dense() ? 30.0f : (Density.compact() ? 36.0f : 44.0f);
    }

    private static float nameY() {
        return Density.dense() ? 10.0f : (Density.compact() ? 11.0f : 12.0f);
    }

    private static float subY() {
        return Density.dense() ? 16.5f : (Density.compact() ? 19.0f : 21.0f);
    }

    private static float nameSize() {
        return Density.dense() ? 8.8f : (Density.compact() ? 9.4f : 10.0f);
    }

    private static float subSize() {
        return Density.dense() ? 7.2f : (Density.compact() ? 7.6f : 8.2f);
    }

    void filter(String text) {
        if (!text.equals(this.filterText)) {
            this.filterText = text;
            this.filterQuery = SearchQuery.of(text);
            this.filteredFrom = null;
            this.bar.jumpTo(0.0f);
        }
    }

    boolean isFiltering() {
        return !this.filterQuery.isEmpty();
    }

    int matchCount() {
        this.visible();
        return this.filtered.size();
    }

    private List<PresetManager.Preset> visible() {
        List<PresetManager.Preset> all = this.presets.list();
        if (this.filterQuery.isEmpty()) {
            return all;
        }
        int signature = all.size();
        for (PresetManager.Preset p : all) {
            signature = signature * 31 + p.name.hashCode();
        }
        if (this.filteredFrom != all || this.filteredFromSize != signature) {
            this.filteredFrom = all;
            this.filteredFromSize = signature;
            SearchIndex index = new SearchIndex("#presets", "Presets");
            for (PresetManager.Preset p : all) {
                index.add(SearchEntry.Kind.BLOCK, null, p, p.name, null, null, null, null, null);
            }
            index.search(this.filterQuery, this.filterResults);
            this.filtered.clear();
            for (SearchResult r : this.filterResults) {
                this.filtered.add((PresetManager.Preset)r.entry.key);
            }
        }
        return this.filtered;
    }

    void opened() {
        this.presets.refresh();
        this.fieldFocused = false;
        this.renaming = null;
    }

    void restoreScroll(float units) {
        this.restore = units;
    }

    float scrollTarget() {
        return this.restore >= 0.0f ? this.restore : this.bar.target;
    }

    void render(float x, float y, float w, float h, float mx, float my, float dt, int accent) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.caret += dt;
        long now = System.currentTimeMillis();
        if (now > this.deleteUntil) {
            this.deleteArmed = null;
        }
        String saveLabel = "Save as new";
        String importLabel = "Import code";
        String folderLabel = "Open folder";
        float right = x + w;
        float buttonsW = Ui.width(folderLabel, 8.8f) + 20.0f + 6.0f + Ui.width(importLabel, 8.8f) + 20.0f + 12.0f + Ui.width(saveLabel, 8.8f) + 20.0f;
        boolean below = w - buttonsW - 8.0f < 120.0f;
        float by = below ? y + 22.0f + 4.0f : y + 1.0f;
        this.extraTop = below ? 24.0f : 0.0f;
        this.folder.layout(right - (Ui.width(folderLabel, 8.8f) + 20.0f), by, folderLabel);
        this.importCode.layout(this.folder.x - 6.0f - (Ui.width(importLabel, 8.8f) + 20.0f), by, importLabel);
        this.save.layout(this.importCode.x - 12.0f - (Ui.width(saveLabel, 8.8f) + 20.0f), by, saveLabel);
        this.fieldX = x;
        this.fieldW = below ? w : this.save.x - 8.0f - x;
        boolean overField = PresetsPage.inside(mx, my, this.fieldX, y, this.fieldW, 22.0f);
        Ui.surface(this.fieldX, y, this.fieldW, 22.0f, 7.0f, overField || this.fieldFocused ? Theme.SURFACE_HOVER : Theme.SURFACE);
        Ui.outline(this.fieldX, y, this.fieldW, 22.0f, 7.0f, 0.9f, this.fieldFocused ? accent | 0xFF000000 : Theme.OUTLINE);
        if (this.fieldText.isEmpty() && !this.fieldFocused) {
            Ui.textMiddle(Ui.ellipsize("Name for a new preset\u2026", 9.0f, this.fieldW - 18.0f, false), this.fieldX + 9.0f, y + 11.0f, 9.0f, Theme.TEXT_MUTED, false);
        } else {
            String shown = PresetsPage.tail(this.fieldText, 9.0f, this.fieldW - 20.0f);
            Ui.textMiddle(shown, this.fieldX + 9.0f, y + 11.0f, 9.0f, Theme.TEXT, false);
            if (this.fieldFocused && this.caret % 1.0f < 0.55f) {
                Ui.rect(this.fieldX + 9.0f + Ui.width(shown, 9.0f) + 1.0f, y + 5.0f, 0.8f, 12.0f, Theme.TEXT);
            }
        }
        this.save.draw(saveLabel, mx, my, dt, accent, true, true);
        this.importCode.draw(importLabel, mx, my, dt, accent, false, true);
        this.folder.draw(folderLabel, mx, my, dt, accent, false, true);
        float sy = y + 22.0f + 9.0f + this.extraTop;
        long clock = ClientClock.millis();
        if (this.message != null && clock < this.messageUntil) {
            float a = Easing.clamp01((float)(this.messageUntil - clock) / 400.0f);
            Ui.pushAlpha(a);
            Ui.text(Ui.ellipsize(this.message, 8.4f, w, false), x, sy, 8.4f, this.messageError ? Theme.DANGER : accent);
            Ui.popAlpha();
        } else {
            Ui.text(Ui.ellipsize("Everything is saved: every section, the WaterMark, the Global Color and the theme.", 8.4f, w, false), x, sy, 8.4f, Theme.TEXT_MUTED);
        }
        this.listY = y + 64.0f - 18.0f + this.extraTop;
        this.listH = y + h - this.listY;
        Ui.rect(x, this.listY - 7.0f, w, 0.6f, Theme.DIVIDER);
        List<PresetManager.Preset> list = this.visible();
        PresetManager.Preset active = this.presets.getActive();
        boolean inList = PresetsPage.inside(mx, my, x - 6.0f, this.listY, w + 14.0f, this.listH);
        float rmx = inList && !this.bar.isDragging() ? mx : -10000.0f;
        float rmy = inList && !this.bar.isDragging() ? my : -10000.0f;
        this.hoverRow = null;
        this.hoverIndex = -1;
        Ui.pushScissor(x - 8.0f, this.listY, w + 16.0f, this.listH);
        if (list.isEmpty()) {
            String none = this.isFiltering() ? "No presets match \u201c" + Ui.ellipsize(this.filterText.trim(), 9.0f, w * 0.6f, false) + "\u201d" : "No presets yet: name the current settings above and click Save as new.";
            Ui.textMiddle(none, x, this.listY + 18.0f, 9.0f, Theme.TEXT_MUTED, false);
        }
        for (int i = 0; i < list.size(); ++i) {
            PresetManager.Preset p = list.get(i);
            float ry = this.listY + (float)i * PresetsPage.rowH() - this.bar.scroll;
            if (ry + PresetsPage.rowH() < this.listY || ry > this.listY + this.listH) continue;
            this.drawRow(i, p, p == active, ry, rmx, rmy, dt, accent);
        }
        Ui.popScissor();
        this.bar.update((float)list.size() * PresetsPage.rowH() + 4.0f, this.listH, dt);
        if (this.restore >= 0.0f) {
            this.bar.jumpTo(this.restore);
            this.restore = -1.0f;
        }
        this.bar.draw(x + w + 5.0f, this.listY, this.listH, mx, my, dt, accent);
    }

    private RowPills pills(int i) {
        if (i >= this.rows.length) {
            RowPills[] grown = new RowPills[Math.max(i + 1, this.rows.length * 2)];
            System.arraycopy(this.rows, 0, grown, 0, this.rows.length);
            this.rows = grown;
        }
        if (this.rows[i] == null) {
            this.rows[i] = new RowPills();
        }
        return this.rows[i];
    }

    private float layoutRow(RowPills rp, float ry, boolean all, boolean armed) {
        rp.all = all;
        float right = this.x + this.w - 2.0f;
        float py = ry + (PresetsPage.rowH() - 3.0f - 20.0f) / 2.0f;
        if (all) {
            String del = armed ? "Click again" : "Delete";
            right -= rp.delete.layout(right - (Ui.width(del, 8.8f) + 20.0f), py, del) + 5.0f;
            right -= rp.export.layout(right - (Ui.width("Export", 8.8f) + 20.0f), py, "Export") + 5.0f;
            right -= rp.duplicate.layout(right - (Ui.width("Duplicate", 8.8f) + 20.0f), py, "Duplicate") + 5.0f;
            right -= rp.update.layout(right - (Ui.width("Update", 8.8f) + 20.0f), py, "Update") + 5.0f;
        } else {
            rp.update.w = 0.0f;
            rp.duplicate.w = 0.0f;
            rp.export.w = 0.0f;
            rp.delete.w = 0.0f;
        }
        right -= rp.load.layout(right - (Ui.width("Load", 8.8f) + 20.0f), py, "Load") + 10.0f;
        return right;
    }

    private void drawRow(int index, PresetManager.Preset p, boolean isActive, float ry, float mx, float my, float dt, int accent) {
        boolean over = PresetsPage.inside(mx, my, this.x - 6.0f, ry, this.w + 6.0f, PresetsPage.rowH() - 3.0f);
        boolean armed = p.name.equals(this.deleteArmed);
        boolean editing = p.name.equals(this.renaming);
        if (over) {
            this.hoverRow = p.name;
            this.hoverIndex = index;
            Ui.roundRect(this.x - 6.0f, ry, this.w + 6.0f, PresetsPage.rowH() - 3.0f, 8.0f, Theme.SURFACE_HOVER);
        } else if (isActive) {
            Ui.roundRect(this.x - 6.0f, ry, this.w + 6.0f, PresetsPage.rowH() - 3.0f, 8.0f, Theme.ACCENT_FAINT);
        }
        if (isActive) {
            Ui.roundRect(this.x - 6.0f, ry + 9.0f, 3.0f, PresetsPage.rowH() - 21.0f, 1.5f, accent);
        }
        RowPills rp = this.pills(index);
        boolean all = over || armed || editing;
        float right = this.layoutRow(rp, ry, all, armed);
        String del = armed ? "Click again" : "Delete";
        float nx = this.x + 4.0f;
        float nameW = right - nx - 26.0f;
        float ny = PresetsPage.nameY();
        float ns = PresetsPage.nameSize();
        if (editing) {
            float fw = Math.max(90.0f, nameW);
            Ui.roundRect(nx - 3.0f, ry + ny - 8.0f, fw, 16.0f, 4.0f, Theme.SURFACE);
            Ui.accentOutline(nx - 3.0f, ry + ny - 8.0f, fw, 16.0f, 4.0f, 0.9f, accent);
            String shown = PresetsPage.tail(this.renameText, ns, fw - 12.0f);
            Ui.textMiddle(shown, nx, ry + ny, ns, Theme.TEXT, true);
            if (this.caret % 1.0f < 0.55f) {
                Ui.rect(nx + Ui.widthBold(shown, ns) + 1.0f, ry + ny - 5.5f, 0.8f, 11.0f, Theme.TEXT);
            }
        } else {
            String name = Ui.ellipsize(p.name, ns, nameW, true);
            Ui.textMiddle(name, nx, ry + ny, ns, p.isBroken() ? Theme.TEXT_MUTED : Theme.TEXT, true);
            float after = nx + Ui.widthBold(name, ns) + 7.0f;
            if (!p.isBroken() && this.presets.isModified(p) && isActive) {
                Ui.glow(after + 2.5f, ry + ny + 0.5f, 12.0f, ColorUtil.withAlpha(-19129, 0.5f));
                Ui.circle(after + 2.5f, ry + ny + 0.5f, 2.5f, -19129);
                after += 10.0f;
            }
            if (over && !p.isBroken()) {
                this.pencilX = after;
                PresetsPage.pencil(after + 4.0f, ry + ny, ColorUtil.lerp(Theme.TEXT_MUTED, accent, PresetsPage.inside(mx, my, after - 2.0f, ry + ny - 9.0f, 14.0f, 18.0f) ? 1.0f : 0.3f));
            }
        }
        String sub = p.isBroken() ? p.error : "Saved " + this.date.format(new Date(p.saved)) + (isActive ? (this.presets.isModified(p) ? "  \u00b7  active, changed since" : "  \u00b7  active") : "");
        float ss = PresetsPage.subSize();
        Ui.text(Ui.ellipsize(sub, ss, right - nx - 4.0f, false), nx, ry + PresetsPage.subY(), ss, p.isBroken() ? Theme.DANGER : Theme.TEXT_DIM);
        rp.load.draw("Load", mx, my, dt, accent, true, !p.isBroken());
        if (all) {
            rp.update.draw("Update", mx, my, dt, accent, false, !p.isBroken());
            rp.duplicate.draw("Duplicate", mx, my, dt, accent, false, !p.isBroken());
            rp.export.draw("Export", mx, my, dt, accent, false, !p.isBroken());
            rp.delete.draw(del, mx, my, dt, accent, armed, true);
        }
    }

    private static void pencil(float cx, float cy, int color) {
        for (int i = 0; i < 7; ++i) {
            float t = (float)i / 6.0f;
            Ui.circle(cx - 3.5f + 7.0f * t, cy + 3.5f - 7.0f * t, 0.9f, color);
        }
        Ui.circle(cx - 4.0f, cy + 4.0f, 0.7f, color);
    }

    private void say(String text, boolean error) {
        this.say(text, error, error ? Sfx.ERROR : Sfx.SUCCESS);
    }

    private void say(String text, boolean error, Sfx sound) {
        this.message = text;
        this.messageError = error;
        this.messageUntil = ClientClock.millis() + (error ? 5000L : 3200L);
        ModSounds.gui(sound);
    }

    boolean mouseDown(float mx, float my, int button) {
        if (!(this.renaming == null || this.hoverRow != null && this.hoverRow.equals(this.renaming) && PresetsPage.inside(mx, my, this.x, this.listY, this.w, this.listH))) {
            this.commitRename();
        }
        if (this.bar.mouseDown(mx, my)) {
            return true;
        }
        if (button != 0) {
            return PresetsPage.inside(mx, my, this.x, this.y, this.w, this.h);
        }
        boolean wasFocused = this.fieldFocused;
        this.fieldFocused = PresetsPage.inside(mx, my, this.fieldX, this.y, this.fieldW, 22.0f);
        if (this.fieldFocused) {
            if (!wasFocused) {
                ModSounds.gui(Sfx.CLICK);
            }
            this.caret = 0.0f;
            return true;
        }
        if (this.save.contains(mx, my)) {
            this.createFromField();
            return true;
        }
        if (this.importCode.contains(mx, my)) {
            String result = this.presets.importCode(GuiScreen.func_146277_j());
            if (result.startsWith("!")) {
                this.say(result.substring(1), true);
            } else {
                this.say("Imported \"" + result + "\" (load it to use it)", false);
                this.reveal(result);
            }
            return true;
        }
        if (this.folder.contains(mx, my)) {
            ModSounds.gui(Sfx.CLICK);
            this.openFolder();
            return true;
        }
        if (!PresetsPage.inside(mx, my, this.x - 6.0f, this.listY, this.w + 6.0f, this.listH)) {
            return PresetsPage.inside(mx, my, this.x, this.y, this.w, this.h);
        }
        List<PresetManager.Preset> list = this.visible();
        int i = (int)Math.floor((my - this.listY + this.bar.scroll) / PresetsPage.rowH());
        if (i < 0 || i >= list.size()) {
            return true;
        }
        PresetManager.Preset p = list.get(i);
        float ry = this.listY + (float)i * PresetsPage.rowH() - this.bar.scroll;
        RowPills rp = this.pills(i);
        boolean all = p.name.equals(this.hoverRow) || p.name.equals(this.deleteArmed) || p.name.equals(this.renaming);
        this.layoutRow(rp, ry, all, p.name.equals(this.deleteArmed));
        if (rp.load.contains(mx, my) && !p.isBroken()) {
            String warning = this.presets.load(p);
            this.say(warning == null ? "Loaded \"" + p.name + "\"" : "Loaded \"" + p.name + "\". " + warning, warning != null, Sfx.SUCCESS);
            return true;
        }
        if (all && rp.update.contains(mx, my) && !p.isBroken()) {
            this.report(this.presets.update(p), "Updated \"" + p.name + "\" with the current settings");
            return true;
        }
        if (all && rp.duplicate.contains(mx, my) && !p.isBroken()) {
            this.report(this.presets.duplicate(p), "Duplicated \"" + p.name + "\"");
            return true;
        }
        if (all && rp.export.contains(mx, my) && !p.isBroken()) {
            GuiScreen.func_146275_d((String)this.presets.exportCode(p));
            this.say("Code of \"" + p.name + "\" copied (without your weather city)", false);
            return true;
        }
        if (all && rp.delete.contains(mx, my)) {
            if (p.name.equals(this.deleteArmed)) {
                this.deleteArmed = null;
                this.report(this.presets.delete(p), "Deleted \"" + p.name + "\"");
            } else {
                this.deleteArmed = p.name;
                this.deleteUntil = System.currentTimeMillis() + 3000L;
                ModSounds.gui(Sfx.CONFIRM);
            }
            return true;
        }
        if (p.isBroken()) {
            return true;
        }
        boolean onPencil = this.pencilX > 0.0f && PresetsPage.inside(mx, my, this.pencilX - 2.0f, ry + 3.0f, 14.0f, 18.0f);
        boolean onName = my < ry + 20.0f;
        long now = System.currentTimeMillis();
        boolean doubleClick = p.name.equals(this.lastClick) && now - this.lastClickMs < 400L;
        this.lastClick = p.name;
        this.lastClickMs = now;
        if (onPencil || onName && doubleClick) {
            this.renaming = p.name;
            this.renameText = p.name;
            this.caret = 0.0f;
            ModSounds.gui(Sfx.CLICK);
        }
        return true;
    }

    void mouseDrag(float mx, float my) {
        this.bar.mouseDrag(mx, my);
    }

    void mouseUp() {
        this.bar.mouseUp();
    }

    void wheel(float mx, float my, int dWheel) {
        if (PresetsPage.inside(mx, my, this.x - 8.0f, this.listY, this.w + 20.0f, this.listH)) {
            this.bar.wheel(dWheel);
        }
    }

    boolean isFocused() {
        return this.fieldFocused || this.renaming != null;
    }

    void unfocus() {
        this.fieldFocused = false;
        if (this.renaming != null) {
            this.commitRename();
        }
    }

    boolean keyTyped(char c, int key) {
        if (this.renaming != null) {
            if (key == 1) {
                this.renaming = null;
            } else if (key == 28 || key == 156) {
                this.commitRename();
            } else {
                this.renameText = PresetsPage.edit(this.renameText, c, key);
                ModSounds.key();
            }
            this.caret = 0.0f;
            return true;
        }
        if (this.fieldFocused) {
            if (key == 1) {
                this.fieldFocused = false;
            } else if (key == 28 || key == 156) {
                this.createFromField();
            } else {
                this.fieldText = PresetsPage.edit(this.fieldText, c, key);
                ModSounds.key();
            }
            this.caret = 0.0f;
            return true;
        }
        return false;
    }

    private static String edit(String text, char c, int key) {
        if (key == 14) {
            return text.isEmpty() ? text : text.substring(0, text.length() - 1);
        }
        if (GuiScreen.func_175278_g((int)key)) {
            return "";
        }
        String add = GuiScreen.func_175279_e((int)key) ? GuiScreen.func_146277_j() : String.valueOf(c);
        return TextSetting.clean(text + TextSetting.clean(add, 32), 32);
    }

    private void createFromField() {
        String name = this.fieldText.trim();
        String error = this.presets.create(name);
        if (error != null) {
            this.say(error, true);
            this.fieldFocused = true;
            return;
        }
        this.say("Saved the current settings as \"" + name + "\"", false);
        this.fieldText = "";
        this.fieldFocused = false;
        this.reveal(name);
    }

    private void commitRename() {
        String from = this.renaming;
        this.renaming = null;
        if (from == null) {
            return;
        }
        PresetManager.Preset p = this.presets.find(from);
        if (p == null || this.renameText.trim().equals(p.name)) {
            return;
        }
        String error = this.presets.rename(p, this.renameText);
        if (error != null) {
            this.say(error, true);
        } else {
            this.say("Renamed to \"" + this.renameText.trim() + "\"", false);
        }
    }

    private void report(String error, String success) {
        if (error != null) {
            this.say(error, true);
        } else {
            this.say(success, false);
        }
    }

    private void reveal(String name) {
        List<PresetManager.Preset> list = this.presets.list();
        for (int i = 0; i < list.size(); ++i) {
            if (!list.get((int)i).name.equalsIgnoreCase(name)) continue;
            this.bar.reveal((float)i * PresetsPage.rowH(), PresetsPage.rowH());
            return;
        }
    }

    private void openFolder() {
        final File dir = this.presets.getDir();
        Thread t = new Thread(new Runnable(){

            @Override
            public void run() {
                try {
                    String os;
                    if (!dir.isDirectory()) {
                        dir.mkdirs();
                    }
                    if ((os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT)).contains("win")) {
                        Runtime.getRuntime().exec(new String[]{"explorer.exe", dir.getAbsolutePath()});
                    } else if (os.contains("mac")) {
                        Runtime.getRuntime().exec(new String[]{"/usr/bin/open", dir.getAbsolutePath()});
                    } else {
                        Runtime.getRuntime().exec(new String[]{"xdg-open", dir.getAbsolutePath()});
                    }
                }
                catch (Throwable e) {
                    FuriahsVisuals.LOG.warn("Could not open {}", new Object[]{dir, e});
                }
            }
        }, "Furiah's Visuals open folder");
        t.setDaemon(true);
        t.start();
    }

    String tooltip(float mx, float my) {
        if (this.save.contains(mx, my)) {
            return "Saves every setting of the mod under the name on the left";
        }
        if (this.importCode.contains(mx, my)) {
            return "Adds the preset whose code is on the clipboard (FVP2-\u2026, from the game or the website; older FVP1-\u2026 codes too)";
        }
        if (this.folder.contains(mx, my)) {
            return "config/furiahsvisuals/presets: one .json file per preset";
        }
        if (this.hoverRow == null || this.hoverIndex < 0 || this.hoverIndex >= this.rows.length || this.rows[this.hoverIndex] == null) {
            return null;
        }
        RowPills rp = this.rows[this.hoverIndex];
        if (rp.load.contains(mx, my)) {
            return "Applies this preset now";
        }
        if (rp.all && rp.update.contains(mx, my)) {
            return "Overwrites this preset with the current settings";
        }
        if (rp.all && rp.duplicate.contains(mx, my)) {
            return "Makes a copy of this preset";
        }
        if (rp.all && rp.export.contains(mx, my)) {
            return "Copies this preset as a code to share (your weather city is left out)";
        }
        if (rp.all && rp.delete.contains(mx, my)) {
            return "Deletes this preset (click twice)";
        }
        return "Double-click the name to rename it";
    }

    private static String tail(String text, float size, float maxWidth) {
        String s = text;
        while (!s.isEmpty() && Ui.width(s, size) > maxWidth) {
            s = s.substring(1);
        }
        return s;
    }

    private static boolean inside(float mx, float my, float x, float y, float w, float h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    void typeNameForTest(String name) {
        this.fieldText = name;
    }

    void createForTest() {
        this.createFromField();
    }

    String messageForTest() {
        return this.message;
    }

    private static final class RowPills {
        final Pill load = new Pill();
        final Pill update = new Pill();
        final Pill duplicate = new Pill();
        final Pill export = new Pill();
        final Pill delete = new Pill();
        boolean all;

        private RowPills() {
        }
    }
}

