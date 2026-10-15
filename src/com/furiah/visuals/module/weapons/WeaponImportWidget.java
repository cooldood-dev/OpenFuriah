/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.weapons.WeaponImport;
import com.furiah.visuals.module.weapons.WeaponsModule;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class WeaponImportWidget
extends Widget {
    private static final float SIZE = 8.2f;
    private static final float LINE = 11.0f;
    private final WeaponsModule module;
    private final Pill importPill = new Pill();
    private final Pill folderPill = new Pill();
    private final Pill reloadPill = new Pill();
    private final List<String> lines = new ArrayList<String>();
    private final List<Integer> colors = new ArrayList<Integer>();

    WeaponImportWidget(WeaponsModule module) {
        this.module = module;
    }

    private void layoutText(int accent) {
        this.lines.clear();
        this.colors.clear();
        String m = this.module.importMessage();
        if (m != null) {
            this.wrap(m, this.module.importError() ? Theme.DANGER : accent);
        }
        for (Map.Entry<String, String> e : this.module.library.importProblems().entrySet()) {
            this.wrap("\"" + e.getKey() + "\" isn't loaded: " + e.getValue() + ".", Theme.DANGER);
        }
    }

    private void wrap(String text, int color) {
        StringBuilder line = new StringBuilder();
        int added = 0;
        for (String word : text.split(" ")) {
            String next;
            String string = next = line.length() == 0 ? word : line + " " + word;
            if (Ui.width(next, 8.2f) > this.w && line.length() > 0) {
                if (added == 2) {
                    line.append(" ").append(word);
                    continue;
                }
                this.lines.add(line.toString());
                this.colors.add(color);
                ++added;
                line.setLength(0);
                line.append(word);
                continue;
            }
            line.setLength(0);
            line.append(next);
        }
        if (line.length() > 0) {
            this.lines.add(Ui.ellipsize(line.toString(), 8.2f, this.w, false));
            this.colors.add(color);
        }
    }

    @Override
    public float height() {
        return 26.0f + (this.lines.isEmpty() ? 14.0f : (float)this.lines.size() * 11.0f + 4.0f);
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        this.layoutText(accent);
        float bx = this.x;
        String imp = WeaponImport.isPicking() ? "Picking\u2026" : "Import model\u2026";
        bx += this.importPill.layout(bx, this.y, imp) + 6.0f;
        bx += this.folderPill.layout(bx, this.y, "Open folder") + 6.0f;
        String rel = WeaponImport.isReloading() ? "Reloading\u2026" : "Reload";
        this.reloadPill.layout(bx, this.y, rel);
        this.importPill.draw(imp, mx, my, dt, accent, true, !WeaponImport.isPicking());
        this.folderPill.draw("Open folder", mx, my, dt, accent, false, true);
        this.reloadPill.draw(rel, mx, my, dt, accent, false, !WeaponImport.isReloading());
        float ty = this.y + 26.0f;
        if (this.lines.isEmpty()) {
            int n = this.module.library.imported().size();
            Ui.text(n == 0 ? "No imported weapons yet. Each one is a folder in config/furiahsvisuals/weapons (see the README)." : n + (n == 1 ? " imported weapon" : " imported weapons") + ": pick one under Weapons (Imported) to set its grip.", this.x, ty + 2.0f, 8.2f, Theme.TEXT_MUTED);
            return;
        }
        for (int i = 0; i < this.lines.size(); ++i) {
            Ui.text(this.lines.get(i), this.x, ty + (float)i * 11.0f, 8.2f, this.colors.get(i));
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my)) {
            return false;
        }
        if (button != 0) {
            return true;
        }
        if (this.importPill.contains(mx, my)) {
            WeaponImport.pick(this.module);
            return true;
        }
        if (this.folderPill.contains(mx, my)) {
            WeaponImport.openFolder(this.module);
            return true;
        }
        if (this.reloadPill.contains(mx, my)) {
            WeaponImport.reload(this.module);
            return true;
        }
        return true;
    }
}

