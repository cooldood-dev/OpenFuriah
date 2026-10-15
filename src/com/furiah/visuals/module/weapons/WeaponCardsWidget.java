/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.LicenseLock;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.search.SearchList;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponViews;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class WeaponCardsWidget
extends Widget
implements SearchList {
    private static final float GAP = 6.0f;
    private static final float MIN_CARD_W = 126.0f;
    private static final float ASPECT = 0.66f;
    private static final float RADIUS = 7.0f;
    private static final float NAME_SIZE = 8.8f;
    private static final float SUB_SIZE = 6.6f;
    private static final float BADGE_SIZE = 5.6f;
    private static final long DOUBLE_CLICK_MS = 350L;
    private static final float IDLE_SPEED = 26.0f;
    private static final float HOVER_SPEED = 190.0f;
    private final WeaponsModule module;
    private final List<WeaponDef> shown = new ArrayList<WeaponDef>();
    private final List<WeaponViews.Card> cards = new ArrayList<WeaponViews.Card>();
    private final List<WeaponViews.Card> pool = new ArrayList<WeaponViews.Card>();
    private final Map<String, float[]> anim = new HashMap<String, float[]>();
    private final float[] uv = new float[4];
    private Set<Object> searchKeys;
    private float selX = -1.0f;
    private float selY = -1.0f;
    private String lastClickId;
    private long lastClickAt;

    WeaponCardsWidget(WeaponsModule module) {
        this.module = module;
    }

    private List<WeaponDef> shown() {
        this.shown.clear();
        for (WeaponDef d : this.module.library.all()) {
            if (this.searchKeys != null) {
                if (!this.searchKeys.contains(d.id)) continue;
                this.shown.add(d);
                continue;
            }
            if (!d.isVanilla() && this.module.category != null && d.category != this.module.category) continue;
            this.shown.add(d);
        }
        return this.shown;
    }

    private int columns() {
        float min = 126.0f * Density.cardScale();
        int most = Density.dense() ? 6 : (Density.compact() ? 5 : 4);
        return Math.max(2, Math.min(most, (int)((this.w + 6.0f) / (min + 6.0f))));
    }

    private float nameSize() {
        return Density.dense() ? 7.0f : (Density.compact() ? 7.8f : 8.8f);
    }

    private boolean showsSub() {
        return !Density.dense();
    }

    private float cardW() {
        int cols = this.columns();
        return (this.w - 6.0f * (float)(cols - 1)) / (float)cols;
    }

    private float cardH() {
        return Math.round(this.cardW() * 0.66f);
    }

    private float cardX(int slot) {
        return this.x + (float)(slot % this.columns()) * (this.cardW() + 6.0f);
    }

    private float cardY(int slot) {
        return this.y + (float)(slot / this.columns()) * (this.cardH() + 6.0f);
    }

    private int slotAt(float mx, float my) {
        float cw = this.cardW();
        float ch = this.cardH();
        for (int s = 0; s < this.shown.size(); ++s) {
            float cx = this.cardX(s);
            float cy = this.cardY(s);
            if (!(mx >= cx) || !(mx < cx + cw) || !(my >= cy) || !(my < cy + ch)) continue;
            return s;
        }
        return -1;
    }

    private float[] equipButton(float cx, float cy) {
        float bw = Ui.width("Equip", 7.6f) + 16.0f;
        float bh = 15.0f;
        return new float[]{cx + this.cardW() - bw - 6.0f, cy + 6.0f, bw, bh};
    }

    private float[] styleTag(float cx, float cy, String tag) {
        float tw = WeaponCardsWidget.badgeW(tag);
        float th = 10.0f;
        return new float[]{cx + this.cardW() - tw - 6.0f, cy + this.cardH() - th - 4.0f, tw, th};
    }

    private boolean overTag(WeaponDef d, float cx, float cy, float mx, float my) {
        if (d.isVanilla() || this.module.importStyles(d) != 0) {
            return false;
        }
        if (d.id.equals(WeaponsModule.tagHoverForTest)) {
            return true;
        }
        float[] t = this.styleTag(cx, cy, "PX");
        return mx >= t[0] && mx < t[0] + t[2] && my >= t[1] && my < t[1] + t[3];
    }

    private float[] anim(WeaponDef d) {
        float[] a = this.anim.get(d.id);
        if (a == null) {
            a = new float[]{24.0f, 0.0f, 0.0f};
            this.anim.put(d.id, a);
        }
        return a;
    }

    @Override
    public float height() {
        int n = this.shown().size();
        int rows = (n + this.columns() - 1) / this.columns();
        return rows == 0 ? 22.0f : (float)rows * this.cardH() + (float)(rows - 1) * 6.0f + 4.0f;
    }

    @Override
    public boolean isVisible() {
        return !this.module.editing();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        float[] a;
        List<WeaponDef> list = this.shown();
        if (list.isEmpty()) {
            Ui.text("No weapon matches.", this.x, this.y + 4.0f, 8.4f, Theme.TEXT_MUTED);
            return;
        }
        int cols = this.columns();
        float cw = this.cardW();
        float ch = this.cardH();
        String selected = this.module.selected();
        String equipped = this.module.equippedId();
        int selSlot = -1;
        for (int s = 0; s < list.size(); ++s) {
            if (!list.get((int)s).id.equals(selected)) continue;
            selSlot = s;
        }
        if (selSlot >= 0) {
            float tx = this.x + (float)(selSlot % cols) * (cw + 6.0f);
            float ty = (float)(selSlot / cols) * (ch + 6.0f);
            this.selX = this.selX < 0.0f ? tx : Easing.approach(this.selX, tx, 18.0f, dt);
            this.selY = this.selY < 0.0f ? ty : Easing.approach(this.selY, ty, 18.0f, dt);
        }
        for (WeaponViews.Card c : this.cards) {
            this.pool.add(c);
        }
        this.cards.clear();
        for (int s = 0; s < list.size(); ++s) {
            WeaponDef d = list.get(s);
            float cx = this.cardX(s);
            float cy = this.cardY(s);
            boolean over = mx >= cx && mx < cx + cw && my >= cy && my < cy + ch;
            a = this.anim(d);
            a[1] = Easing.approach(a[1], over ? 1.0f : 0.0f, 10.0f, dt);
            a[0] = (a[0] + dt * (26.0f + 164.0f * a[1])) % 360.0f;
            if (Ui.clippedOut(cx, cy, cw, ch)) continue;
            WeaponViews.Card c = this.pool.isEmpty() ? new WeaponViews.Card() : this.pool.remove(this.pool.size() - 1);
            c.def = d;
            c.angle = a[0];
            c.style = this.overTag(d, cx, cy, mx, my) ? (this.module.pixelOf(d, WeaponOptions.StyleChoice.SECTION) ? 0 : 1) : -1;
            c.cell = -1;
            this.cards.add(c);
        }
        int atlas = this.module.views().drawCards(this.cards, Math.round(cw * Ui.px), Math.round(ch * Ui.px));
        if (selSlot >= 0) {
            Ui.glow(this.selX + cw / 2.0f, this.y + this.selY + ch / 2.0f, cw * 1.35f, ColorUtil.withAlpha(accent, 0.22f));
        }
        for (int s = 0; s < list.size(); ++s) {
            String hand;
            boolean blocked;
            float nameY;
            float cy;
            WeaponDef d = list.get(s);
            float cx = this.cardX(s);
            if (Ui.clippedOut(cx, cy = this.cardY(s), cw, ch)) continue;
            a = this.anim(d);
            boolean over = mx >= cx && mx < cx + cw && my >= cy && my < cy + ch;
            boolean isSelected = d.id.equals(selected);
            boolean isEquipped = d.id.equals(equipped);
            int cell = -1;
            for (WeaponViews.Card c : this.cards) {
                if (c.def != d) continue;
                cell = c.cell;
            }
            float ns = this.nameSize();
            float f = nameY = this.showsSub() ? cy + ch - ns - 6.6f - 11.0f : cy + ch - ns - 5.0f;
            if (atlas > 0 && cell >= 0) {
                this.module.views().cellUv(cell, this.uv);
                Ui.roundedImage(atlas, cx, cy, cw, ch, 7.0f, this.uv[0], this.uv[1], this.uv[2], this.uv[3], -1);
            } else if (LicenseLock.previewsWait() && !d.isImported() && !d.isVanilla()) {
                LicenseLock.placeholder(cx, cy, cw, ch, 7.0f);
            } else {
                float bottom;
                Ui.gradientV(cx, cy, cw, ch, 7.0f, -13749699, -15461095);
                float top = cy + 18.0f;
                float f2 = bottom = d.isVanilla() ? nameY : Math.min(nameY, this.styleTag(cx, cy, "PX")[1] - 1.0f);
                if (bottom - top >= 9.0f) {
                    String loading = Ui.ellipsize("Loading\u2026", 7.4f, cw - 12.0f, false);
                    Ui.textMiddle(loading, cx + cw / 2.0f - Ui.width(loading, 7.4f) / 2.0f, top + (bottom - top) / 2.0f, 7.4f, -1711276033, false);
                }
            }
            if (a[1] > 0.01f) {
                Ui.roundRect(cx, cy, cw, ch, 7.0f, ColorUtil.withAlpha(-1, 0.06f * a[1]));
            }
            if (blocked = this.module.bowBlocked(d.id)) {
                Ui.roundRect(cx, cy, cw, ch, 7.0f, ColorUtil.withAlpha(Theme.PANEL, 0.62f));
            }
            float shadeTop = cy + ch * 0.5f;
            Ui.gradientV(cx, shadeTop, cw, cy + ch - shadeTop, 7.0f, 0, -805306368);
            String tag = d.isVanilla() ? null : this.module.styleTag(d);
            float textW = cw - 12.0f - (tag == null ? 0.0f : WeaponCardsWidget.badgeW(tag) + 4.0f);
            int nameColor = blocked ? -6050627 : (isSelected ? -1 : ColorUtil.lerp(-1907990, -1, a[1]));
            Ui.textBold(Ui.ellipsize(d.name, ns, this.showsSub() ? cw - 12.0f : textW, true), cx + 7.0f, nameY, ns, nameColor);
            if (this.showsSub()) {
                String sub = d.categoryName() + (d.isVanilla() ? " \u00b7 your resource pack" : "");
                Ui.text(Ui.ellipsize(sub, 6.6f, textW, false), cx + 7.0f, cy + ch - 6.6f - 6.0f, 6.6f, -1191182337);
            }
            if (tag != null) {
                float[] t = this.styleTag(cx, cy, tag);
                boolean onTag = this.overTag(d, cx, cy, mx, my);
                WeaponCardsWidget.badge(tag, t[0], t[1], onTag ? accent | 0xFF000000 : -1342177280, -1);
                Ui.registerControl(t[0], t[1], t[2], t[3], tag);
            }
            float leftLimit = cx + cw - 6.0f;
            if (isEquipped) {
                float pw = Ui.widthBold("EQUIPPED", 5.6f) + 8.0f;
                WeaponCardsWidget.badge("EQUIPPED", cx + cw - pw - 6.0f, cy + 6.0f, accent | 0xFF000000, -1);
                leftLimit = cx + cw - pw - 9.0f;
            } else if (a[1] > 0.02f && !blocked) {
                float[] b = this.equipButton(cx, cy);
                boolean overButton = mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3];
                a[2] = Easing.approach(a[2], overButton ? 1.0f : 0.0f, 16.0f, dt);
                Ui.pushAlpha(a[1]);
                Ui.registerControl(b[0], b[1], b[2], b[3], "Equip");
                Ui.roundRect(b[0], b[1], b[2], b[3], b[3] / 2.0f, overButton ? Theme.ACCENT_HOVER : Theme.ACCENT);
                Ui.textMiddle("Equip", b[0] + 8.0f, b[1] + b[3] / 2.0f, 7.6f, -1, true);
                Ui.popAlpha();
                leftLimit = b[0] - 3.0f;
            }
            float bx = cx + 6.0f;
            if (WeaponsModule.showsNew(d) && bx + WeaponCardsWidget.badgeW("NEW") <= leftLimit) {
                bx = WeaponCardsWidget.badge("NEW", bx, cy + 6.0f, accent | 0xFF000000, -1) + 3.0f;
            }
            String string = hand = d.twoHanded ? "2H" : "1H";
            if (bx + WeaponCardsWidget.badgeW(hand) <= leftLimit) {
                bx = WeaponCardsWidget.badge(hand, bx, cy + 6.0f, -1342177280, -1) + 3.0f;
                if (d.dualWield && !d.twoHanded && bx + WeaponCardsWidget.badgeW("DUAL") <= leftLimit) {
                    WeaponCardsWidget.badge("DUAL", bx, cy + 6.0f, accent | 0xFF000000, -1);
                }
            }
            if (this.module.settingsOf(d).isModified()) {
                float nw = Math.min(cw - 20.0f, Ui.widthBold(d.name, ns));
                Ui.circle(cx + 7.0f + nw + 6.0f, nameY + ns / 2.0f + 0.5f, 2.2f, accent | 0xFF000000);
            }
            Ui.outline(cx, cy, cw, ch, 7.0f, 0.8f, isSelected ? 0 : 0x24FFFFFF);
            if (!over || !isSelected) continue;
            Ui.roundRect(cx, cy, cw, ch, 7.0f, 0x8FFFFFF);
        }
        if (selSlot >= 0) {
            Ui.accentOutline(this.selX - 1.5f, this.y + this.selY - 1.5f, cw + 3.0f, ch + 3.0f, 8.5f, 1.4f, accent);
        }
    }

    private static float badgeW(String text) {
        return Ui.widthBold(text, 5.6f) + 8.0f;
    }

    private static float badge(String text, float bx, float by, int fill, int color) {
        float pw = Ui.widthBold(text, 5.6f) + 8.0f;
        Ui.roundRect(bx, by, pw, 10.0f, 5.0f, fill);
        Ui.textMiddle(text, bx + 4.0f, by + 5.0f, 5.6f, color, true);
        return bx + pw;
    }

    static float[] tagForColorCheck(float bx, float by, int accent) {
        WeaponCardsWidget.badge("HD", bx, by, accent | 0xFF000000, -1);
        return new float[]{bx + 1.5f, by + 3.5f, 2.5f, 3.0f};
    }

    static float[] newForColorCheck(float bx, float by, int accent) {
        WeaponCardsWidget.badge("NEW", bx, by, accent | 0xFF000000, -1);
        return new float[]{bx + 1.5f, by + 3.5f, 2.5f, 3.0f};
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        int s = this.slotAt(mx, my);
        if (s < 0) {
            return true;
        }
        WeaponDef d = this.shown.get(s);
        float[] b = this.equipButton(this.cardX(s), this.cardY(s));
        boolean onEquip = !d.id.equals(this.module.equippedId()) && mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3];
        long now = System.currentTimeMillis();
        boolean doubleClick = d.id.equals(this.lastClickId) && now - this.lastClickAt < 350L;
        this.lastClickId = d.id;
        this.lastClickAt = now;
        this.module.select(d.id);
        if (d.isNew) {
            MenuMemory.markSeen(WeaponsModule.seenKey(d));
        }
        if (onEquip || doubleClick) {
            ModSounds.gui(this.module.equip(d.id) ? Sfx.CONFIRM : Sfx.ERROR);
            this.lastClickId = null;
        } else {
            ModSounds.gui(Sfx.SELECT);
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        int s = this.slotAt(mx, my);
        if (s < 0) {
            return null;
        }
        WeaponDef d = this.shown.get(s);
        if (this.overTag(d, this.cardX(s), this.cardY(s), mx, my)) {
            return this.module.pixelOf(d, WeaponOptions.StyleChoice.SECTION) ? "Pixelated here (its own Style or the section's Weapon Style): the picture shows it HD while you point at this" : "HD here (its own Style or the section's Weapon Style): the picture shows it Pixelated while you point at this";
        }
        if (this.module.bowBlocked(d.id)) {
            return "Bows only replace bows.";
        }
        StringBuilder t = new StringBuilder(d.description.isEmpty() ? d.name : d.description);
        if (d.isBow()) {
            t.append(". A bow: for bow rules (All bows, the bow item, or a name)");
        } else if (d.twoHanded) {
            t.append(". Two-handed");
        } else if (!d.dualWield) {
            t.append(". Can't be dual-wielded");
        }
        if (d.id.equals(this.module.equippedId())) {
            t.append(". Used by the selected rule (").append(this.module.selectedRuleLabel(d)).append(")");
        } else {
            t.append(". Double-click or Equip: use it for the selected rule (").append(this.module.selectedRuleLabel(d)).append(")");
        }
        if (this.module.settingsOf(d).isModified()) {
            t.append(". Its settings differ from its defaults");
        }
        return t.toString();
    }

    @Override
    public void searchItems(SearchList.Items out) {
        for (WeaponDef d : this.module.library.all()) {
            ArrayList<String> words = new ArrayList<String>();
            words.add(d.categoryName());
            words.addAll(d.tags);
            for (String f : d.finishes) {
                WeaponOptions.Finish finish = WeaponOptions.Finish.of(f);
                if (finish == null) continue;
                words.add(finish.displayName);
            }
            words.add(d.twoHanded ? "two-handed" : "one-handed");
            words.add(d.twoHanded ? "2h" : "1h");
            if (d.dualWield && !d.twoHanded) {
                words.add("dual wield");
            }
            out.item(d.id, d.name, d.description, words.toArray(new String[0]));
        }
    }

    @Override
    public void searchFilter(Set<Object> keys) {
        this.searchKeys = keys;
    }

    @Override
    public float reveal(Object key) {
        List<WeaponDef> list = this.shown();
        for (int s = 0; s < list.size(); ++s) {
            if (!list.get((int)s).id.equals(key)) continue;
            this.module.select(list.get((int)s).id);
            return (float)(s / this.columns()) * (this.cardH() + 6.0f);
        }
        return -1.0f;
    }

    @Override
    public float revealHeight(Object key) {
        return this.cardH();
    }

    @Override
    public int searchVersion() {
        return this.module.library.version();
    }
}

