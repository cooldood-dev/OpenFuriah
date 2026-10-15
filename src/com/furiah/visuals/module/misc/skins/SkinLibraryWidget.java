/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.module.misc.skins;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.popup.ContextMenu;
import com.furiah.visuals.gui.popup.Popovers;
import com.furiah.visuals.gui.search.SearchList;
import com.furiah.visuals.gui.widget.ColorWidget;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.misc.skins.AccountConfirmPopover;
import com.furiah.visuals.module.misc.skins.SkinFiles;
import com.furiah.visuals.module.misc.skins.SkinHooks;
import com.furiah.visuals.module.misc.skins.SkinLibrary;
import com.furiah.visuals.module.misc.skins.SkinPreviews;
import com.furiah.visuals.module.misc.skins.Skins;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.TextSetting;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;

final class SkinLibraryWidget
extends Widget
implements SearchList {
    private static final float GAP = 6.0f;
    private static final float RADIUS = 7.0f;
    private static final float HEADER = 24.0f;
    private static final float UNDO = 26.0f;
    private static final String ACCOUNT = "\u0001account";
    private static final String FILTER_HINT = "Filter skins\u2026";
    private final Skins skins;
    private final List<SkinLibrary.Entry> list = new ArrayList<SkinLibrary.Entry>();
    private final Map<String, Float> hovers = new HashMap<String, Float>();
    private final Pill undoPill = new Pill();
    private boolean showAccount = true;
    private int builtVersion = -1;
    private String builtKey = "";
    private Set<Object> searchKeys;
    private String filter = "";
    private boolean filterFocused;
    private float caret;
    private SkinLibrary.Entry renaming;
    private String renameText = "";
    private String hoverKey;
    private long hoverStart;
    private double clock;
    private float sortHover;
    private float favHover;
    private float filterHover;

    SkinLibraryWidget(Skins skins) {
        this.skins = skins;
    }

    private void build() {
        SkinLibrary lib = this.skins.library();
        SkinLibrary.Sort sort = this.skins.sort.get();
        boolean fav = this.skins.favoritesFirst.get();
        String key = sort + "|" + fav + "|" + this.filter + "|" + (this.searchKeys == null ? "-" : String.valueOf(this.searchKeys.hashCode()));
        if (lib.version() == this.builtVersion && key.equals(this.builtKey)) {
            return;
        }
        this.builtVersion = lib.version();
        this.builtKey = key;
        this.list.clear();
        for (SkinLibrary.Entry e : lib.sorted(sort, fav, this.filter)) {
            if (this.searchKeys != null && !this.searchKeys.contains(e.fileName())) continue;
            this.list.add(e);
        }
        String f = this.filter.trim().toLowerCase(Locale.ROOT);
        this.showAccount = !(!f.isEmpty() && !"my account skin".contains(f) || this.searchKeys != null && !this.searchKeys.contains(ACCOUNT));
    }

    private int count() {
        return this.list.size() + (this.showAccount ? 1 : 0);
    }

    private SkinLibrary.Entry at(int slot) {
        return this.showAccount ? (slot == 0 ? null : this.list.get(slot - 1)) : this.list.get(slot);
    }

    private static String keyOf(SkinLibrary.Entry e) {
        return e == null ? ACCOUNT : e.fileName();
    }

    private int columns() {
        if (Density.dense()) {
            return this.w >= 460.0f ? 3 : (this.w >= 300.0f ? 2 : 1);
        }
        float min = Density.compact() ? 78.0f : 98.0f;
        int most = Density.compact() ? 6 : 5;
        return Math.max(2, Math.min(most, (int)((this.w + 6.0f) / (min + 6.0f))));
    }

    private float tileW() {
        int cols = this.columns();
        return (this.w - 6.0f * (float)(cols - 1)) / (float)cols;
    }

    private float tileH() {
        return Density.dense() ? 26.0f : (float)Math.round(this.tileW() * (Density.compact() ? 1.3f : 1.4f));
    }

    private float undoH() {
        return this.skins.library().undoEntry() != null ? 30.0f : 0.0f;
    }

    private float gridY() {
        return this.y + 24.0f + this.undoH();
    }

    private float tileX(int slot) {
        return this.x + (float)(slot % this.columns()) * (this.tileW() + 6.0f);
    }

    private float tileY(int slot) {
        return this.gridY() + (float)(slot / this.columns()) * (this.tileH() + 6.0f);
    }

    @Override
    public float height() {
        this.build();
        int rows = (this.count() + this.columns() - 1) / this.columns();
        float grid = rows == 0 ? 24.0f : (float)rows * this.tileH() + (float)(rows - 1) * 6.0f;
        return 24.0f + this.undoH() + grid + 4.0f;
    }

    private float filterW() {
        return Math.max(90.0f, Math.min(180.0f, this.w * 0.42f));
    }

    private String sortLabel() {
        return "Sort: " + this.skins.sort.get().displayName();
    }

    private float favW() {
        return Ui.width("First", Density.small()) + 24.0f;
    }

    private float sortW() {
        return Ui.width(this.sortLabel(), Density.small()) + 16.0f;
    }

    private float favX() {
        return this.x + this.w - this.favW();
    }

    private float sortX() {
        return this.favX() - 6.0f - this.sortW();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        this.skins.update();
        this.skins.askAccount();
        this.build();
        this.clock += (double)dt;
        this.caret += dt;
        SkinLibrary lib = this.skins.library();
        this.renderHeader(mx, my, dt, accent);
        if (lib.undoEntry() != null) {
            this.renderUndo(lib, mx, my, dt, accent);
        }
        if (this.count() == 0) {
            Ui.text(this.filter.isEmpty() ? "No skins yet: upload one, or drop PNG skins into the folder and press Reload." : "No skin is called that.", this.x, this.gridY() + 6.0f, 8.4f, Theme.TEXT_MUTED);
            return;
        }
        String over = null;
        float tw = this.tileW();
        float th = this.tileH();
        for (int s = 0; s < this.count(); ++s) {
            float tx = this.tileX(s);
            float ty = this.tileY(s);
            if (!(mx >= tx) || !(mx < tx + tw) || !(my >= ty) || !(my < ty + th)) continue;
            over = SkinLibraryWidget.keyOf(this.at(s));
        }
        if (over == null ? this.hoverKey != null : !over.equals(this.hoverKey)) {
            this.hoverKey = over;
            this.hoverStart = ClientClock.millis();
        }
        String highlight = lib.highlight();
        for (int s = 0; s < this.count(); ++s) {
            boolean pointed;
            SkinLibrary.Entry e = this.at(s);
            float tx = this.tileX(s);
            float ty = this.tileY(s);
            String key = SkinLibraryWidget.keyOf(e);
            boolean isOver = key.equals(over);
            float h = this.hovers.containsKey(key) ? this.hovers.get(key).floatValue() : 0.0f;
            h = Easing.approach(h, isOver ? 1.0f : 0.0f, 16.0f, dt);
            this.hovers.put(key, Float.valueOf(h));
            if (Ui.clippedOut(tx, ty, tw, th)) continue;
            boolean bl = pointed = e != null && highlight != null && highlight.equals(e.hash);
            if (Density.dense()) {
                this.renderRow(e, tx, ty, tw, th, h, mx, my, accent, pointed);
                continue;
            }
            this.renderTile(e, tx, ty, tw, th, h, isOver, mx, my, accent, pointed);
        }
        this.skins.previews().trim();
    }

    private void renderHeader(float mx, float my, float dt, int accent) {
        float ts = Density.small();
        float fh = 18.0f;
        float fy = this.y + 1.0f;
        float fw = this.filterW();
        boolean overFilter = mx >= this.x && mx < this.x + fw && my >= fy && my < fy + fh;
        this.filterHover = Easing.approach(this.filterHover, overFilter || this.filterFocused ? 1.0f : 0.0f, 16.0f, dt);
        Ui.surface(this.x, fy, fw, fh, fh / 2.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.filterHover));
        if (this.filterFocused) {
            Ui.accentOutline(this.x, fy, fw, fh, fh / 2.0f, 0.9f, accent);
        }
        Ui.registerControl(this.x, fy, fw, fh, "filter skins");
        float textX = this.x + 9.0f;
        float room = fw - 18.0f - (this.filter.isEmpty() ? 0.0f : 10.0f);
        if (this.filter.isEmpty() && !this.filterFocused) {
            Ui.textMiddle(FILTER_HINT, textX, fy + fh / 2.0f, ts, Theme.TEXT_MUTED, false);
        } else {
            String shown = SkinLibraryWidget.tail(this.filter, ts, room);
            Ui.textMiddle(shown, textX, fy + fh / 2.0f, ts, Theme.TEXT, false);
            if (this.filterFocused && this.caret % 1.0f < 0.55f) {
                Ui.rect(textX + Ui.width(shown, ts) + 1.0f, fy + 4.0f, 0.8f, fh - 8.0f, Theme.TEXT);
            }
        }
        if (!this.filter.isEmpty()) {
            float cx = this.x + fw - 9.0f;
            float cy = fy + fh / 2.0f;
            Ui.line(cx - 2.6f, cy - 2.6f, cx + 2.6f, cy + 2.6f, 1.0f, true, Theme.TEXT_DIM);
            Ui.line(cx - 2.6f, cy + 2.6f, cx + 2.6f, cy - 2.6f, 1.0f, true, Theme.TEXT_DIM);
        }
        float sx = this.sortX();
        float sw = this.sortW();
        boolean overSort = mx >= sx && mx < sx + sw && my >= fy && my < fy + fh;
        this.sortHover = Easing.approach(this.sortHover, overSort ? 1.0f : 0.0f, 16.0f, dt);
        if (sx > this.x + fw + 6.0f) {
            Ui.surface(sx, fy, sw, fh, fh / 2.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.sortHover));
            Ui.registerControl(sx, fy, sw, fh, "sort");
            Ui.textMiddle(this.sortLabel(), sx + 8.0f, fy + fh / 2.0f, ts, ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.sortHover), false);
        }
        float fx = this.favX();
        float fw2 = this.favW();
        boolean fav = this.skins.favoritesFirst.get();
        boolean overFav = mx >= fx && mx < fx + fw2 && my >= fy && my < fy + fh;
        this.favHover = Easing.approach(this.favHover, overFav ? 1.0f : 0.0f, 16.0f, dt);
        Ui.surface(fx, fy, fw2, fh, fh / 2.0f, fav ? Theme.ACCENT_SOFT : ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.favHover));
        Ui.registerControl(fx, fy, fw2, fh, "favorites first");
        ColorWidget.star(fx + 10.0f, fy + fh / 2.0f, 3.6f, fav ? accent : Theme.TEXT_DIM, fav);
        Ui.textMiddle("First", fx + 17.0f, fy + fh / 2.0f, ts, fav ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, this.favHover), false);
    }

    private void renderUndo(SkinLibrary lib, float mx, float my, float dt, int accent) {
        SkinLibrary.Entry e = lib.undoEntry();
        float uy = this.y + 24.0f;
        float uh = 26.0f;
        Ui.surface(this.x, uy, this.w, uh, 8.0f, Theme.SURFACE);
        float left = Math.max(0.0f, (float)(e.deleteAt - System.currentTimeMillis()) / 5000.0f);
        Ui.roundRect(this.x + 4.0f, uy + uh - 3.0f, (this.w - 8.0f) * left, 1.4f, 0.7f, accent);
        String label = "Undo";
        float pw = Ui.width(label, 8.8f) + 20.0f;
        this.undoPill.layout(this.x + this.w - pw - 4.0f, uy + (uh - 20.0f) / 2.0f, label);
        this.undoPill.draw(label, mx, my, dt, accent, true, true);
        Ui.textMiddle(Ui.ellipsize("Deleted " + e.name, Density.text(), this.w - pw - 24.0f, false), this.x + 10.0f, uy + uh / 2.0f, Density.text(), Theme.TEXT_DIM, false);
    }

    private void renderTile(SkinLibrary.Entry e, float tx, float ty, float tw, float th, float hover, boolean isOver, float mx, float my, int accent, boolean pointed) {
        String name;
        float ns;
        SkinLibrary lib = this.skins.library();
        boolean wearing = e == null ? !this.skins.active() : this.skins.wearing(e);
        boolean compact = Density.compact();
        int tex = this.picture(e, tw, th, isOver);
        if (tex > 0) {
            Ui.roundedImage(tex, tx, ty, tw, th, 7.0f, 0.0f, 1.0f, 1.0f, 0.0f, -1);
        } else {
            Ui.gradientV(tx, ty, tw, th, 7.0f, -13881285, -15460836);
            if (e != null && e.state == SkinLibrary.State.ERROR) {
                SkinLibraryWidget.errorMark(tx + tw / 2.0f, ty + th * 0.4f, Math.min(tw, th) * 0.14f);
            } else if (e != null && e.faceTexture() > 0) {
                float fs = Math.min(tw, th) * 0.32f;
                Ui.image(e.faceTexture(), tx + (tw - fs) / 2.0f, ty + th * 0.38f - fs / 2.0f, fs, fs, 0.0f, 0.0f, 1.0f, 1.0f, -1);
            }
        }
        if (hover > 0.01f) {
            Ui.roundRect(tx, ty, tw, th, 7.0f, ColorUtil.withAlpha(-1, 0.06f * hover));
        }
        float tagS = compact ? 5.4f : 6.0f;
        float tagH = compact ? 9.5f : 11.0f;
        float tagX = tx + 5.0f;
        if (e == null) {
            tagX += SkinLibraryWidget.tag("ACCOUNT", tagX, ty + 5.0f, tagS, tagH);
        } else if (e.state == SkinLibrary.State.READY) {
            tagX += SkinLibraryWidget.tag(e.slim ? "SLIM" : "CLASSIC", tagX, ty + 5.0f, tagS, tagH) + 3.0f;
            if (e.hd() && tagX + Ui.widthBold("HD", tagS) + 8.0f < tx + tw - 22.0f) {
                tagX += SkinLibraryWidget.tag("HD", tagX, ty + 5.0f, tagS, tagH) + 3.0f;
            }
            if (e.account && tagX + Ui.widthBold("ACCOUNT", tagS) + 8.0f < tx + tw - 22.0f) {
                SkinLibraryWidget.tag("ACCOUNT", tagX, ty + 5.0f, tagS, tagH);
            }
        }
        if (e != null && e.favorite) {
            ColorWidget.star(tx + tw - (isOver ? 22.0f : 9.0f), ty + 5.0f + tagH / 2.0f, 3.4f, -11686, true);
        }
        if (e != null && isOver) {
            SkinLibraryWidget.moreButton(tx + tw - 13.0f, ty + 5.0f + tagH / 2.0f, mx, my);
        }
        float shadeTop = ty + th * 0.6f;
        Ui.gradientV(tx, shadeTop, tw, ty + th - shadeTop, 7.0f, 0, -805306368);
        float f = ns = compact ? 7.6f : 8.8f;
        float nameY = ty + th - ns - (wearing ? (compact ? 13.0f : 15.0f) : 6.0f);
        String string = name = e == null ? "My account skin" : e.name;
        if (e != null && e == this.renaming) {
            this.renameField(tx + 4.0f, nameY - 3.0f, tw - 8.0f, ns + 6.0f, ns, accent);
        } else {
            Ui.textBold(Ui.ellipsize(name, ns, tw - 12.0f, true), tx + 6.0f, nameY, ns, wearing ? -1 : ColorUtil.lerp(-1907990, -1, hover));
        }
        if (wearing) {
            float ws = compact ? 6.4f : 7.0f;
            Ui.circle(tx + 9.0f, ty + th - ws / 2.0f - 6.0f, 2.2f, accent);
            Ui.text("Wearing", tx + 14.0f, ty + th - ws - 6.0f, ws, ColorUtil.lerp(accent, -1, 0.35f));
        } else if (e != null && e.state == SkinLibrary.State.ERROR) {
            Ui.text(Ui.ellipsize("Not a skin", 6.6f, tw - 12.0f, false), tx + 6.0f, ty + th - 13.0f, 6.6f, Theme.DANGER);
        }
        Ui.outline(tx, ty, tw, th, 7.0f, 0.8f, wearing ? 0 : 0x24FFFFFF);
        Ui.registerControl(tx, ty, tw, th, "skin " + name);
        if (wearing) {
            Ui.glow(tx + tw / 2.0f, ty + th / 2.0f, tw * 1.25f, ColorUtil.withAlpha(accent, 0.2f));
            Ui.accentOutline(tx - 1.5f, ty - 1.5f, tw + 3.0f, th + 3.0f, 8.5f, 1.4f, accent);
        }
        if (pointed) {
            float a = 0.5f + 0.5f * (float)Math.sin(this.clock * 9.0);
            Ui.outline(tx - 2.5f, ty - 2.5f, tw + 5.0f, th + 5.0f, 9.5f, 1.6f, ColorUtil.withAlpha(accent, a));
        }
    }

    private void renderRow(SkinLibrary.Entry e, float rx, float ry, float rw, float rh, float hover, float mx, float my, int accent, boolean pointed) {
        String name;
        boolean overRow;
        boolean wearing = e == null ? !this.skins.active() : this.skins.wearing(e);
        Ui.surface(rx, ry, rw, rh, 7.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, hover));
        if (wearing) {
            Ui.roundRect(rx, ry, rw, rh, 7.0f, Theme.ACCENT_SOFT);
            Ui.accentOutline(rx, ry, rw, rh, 7.0f, 1.1f, accent);
        }
        if (pointed) {
            float a = 0.5f + 0.5f * (float)Math.sin(this.clock * 9.0);
            Ui.outline(rx - 1.5f, ry - 1.5f, rw + 3.0f, rh + 3.0f, 8.5f, 1.4f, ColorUtil.withAlpha(accent, a));
        }
        Ui.registerControl(rx, ry, rw, rh, "skin " + (e == null ? "account" : e.name));
        float hs = rh - 8.0f;
        float hx = rx + 4.0f;
        float hy = ry + 4.0f;
        this.head(e, hx, hy, hs);
        float right = rx + rw - 6.0f;
        boolean bl = overRow = mx >= rx && mx < rx + rw && my >= ry && my < ry + rh;
        if (e != null && overRow) {
            SkinLibraryWidget.moreButton(right - 5.0f, ry + rh / 2.0f, mx, my);
            right -= 14.0f;
        }
        if (e != null && e.favorite) {
            ColorWidget.star(right - 4.0f, ry + rh / 2.0f, 3.2f, -11686, true);
            right -= 12.0f;
        }
        float ts = 5.6f;
        String model = e == null ? "ACCOUNT" : (e.state == SkinLibrary.State.ERROR ? "NOT A SKIN" : (e.slim ? "SLIM" : "CLASSIC") + (e.hd() ? " \u00b7 HD" : "") + (e.account ? " \u00b7 ACCOUNT" : ""));
        float mw = Ui.widthBold(model, ts);
        Ui.textMiddle(model, right - mw, ry + rh / 2.0f, ts, e != null && e.state == SkinLibrary.State.ERROR ? Theme.DANGER : Theme.TEXT_MUTED, true);
        right -= mw + 8.0f;
        float nx = hx + hs + 7.0f;
        float ns = 7.8f;
        String string = name = e == null ? "My account skin" : e.name;
        if (wearing) {
            String wl = "Wearing";
            float ww = Ui.width(wl, 6.6f);
            Ui.textMiddle(wl, right - ww, ry + rh / 2.0f, 6.6f, accent, false);
            right -= ww + 8.0f;
        }
        if (e != null && e == this.renaming) {
            this.renameField(nx - 3.0f, ry + 4.0f, Math.max(60.0f, right - nx), rh - 8.0f, ns, accent);
        } else {
            Ui.textBold(Ui.ellipsize(name, ns, right - nx, true), nx, ry + rh / 2.0f - ns / 2.0f - 0.5f, ns, wearing ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, 0.3f + 0.7f * hover));
        }
    }

    private void head(SkinLibrary.Entry e, float hx, float hy, float hs) {
        if (e == null) {
            boolean[] slim = new boolean[1];
            ResourceLocation r = SkinHooks.accountSkin(slim);
            int t = BodyProxy.texture(r);
            if (t > 0) {
                Ui.roundedImagePair(t, hx, hy, hs, hs, 2.0f, 0.125f, 0.125f, 0.25f, 0.25f, true, 0.625f, 0.125f, 0.75f, 0.25f, -1);
            }
            return;
        }
        if (e.faceTexture() > 0) {
            Ui.roundedImage(e.faceTexture(), hx, hy, hs, hs, 2.0f, 0.0f, 0.0f, 1.0f, 1.0f, -1);
        } else if (e.state == SkinLibrary.State.ERROR) {
            Ui.roundRect(hx, hy, hs, hs, 2.0f, -12966872);
            SkinLibraryWidget.errorMark(hx + hs / 2.0f, hy + hs / 2.0f, hs * 0.3f);
        } else {
            Ui.roundRect(hx, hy, hs, hs, 2.0f, Theme.TRACK);
        }
    }

    private int picture(SkinLibrary.Entry e, float tw, float th, boolean isOver) {
        int live;
        boolean ready;
        int version;
        String key;
        boolean slim;
        ResourceLocation skin;
        SkinLibrary lib = this.skins.library();
        SkinPreviews pv = this.skins.previews();
        float scale = Math.max(2.0f, Ui.px);
        int pw = Math.round(tw * scale);
        int ph = Math.round(th * scale);
        if (e == null) {
            boolean[] s = new boolean[1];
            skin = SkinHooks.accountSkin(s);
            slim = s[0];
            key = "account|" + skin + "|" + slim;
            version = 0;
            ready = true;
        } else {
            if (e.state == SkinLibrary.State.ERROR) {
                return -1;
            }
            skin = e.location();
            slim = e.slim;
            key = e.hash.isEmpty() ? e.fileName() : e.hash;
            version = e.version;
            boolean bl = ready = e.state == SkinLibrary.State.READY && (pv.cardFresh(key, version, slim, pw, ph) || lib.want(e));
        }
        if (isOver && ClientClock.millis() - this.hoverStart > 250L && (e == null || e.state == SkinLibrary.State.READY && lib.want(e)) && (live = pv.drawLive(0, key, skin, slim, Math.round(tw * Ui.px), Math.round(th * Ui.px), this.clock)) > 0) {
            return live;
        }
        return pv.card(key, skin, slim, version, ready, pw, ph);
    }

    private static float tag(String text, float x, float y, float size, float h) {
        float tw = Ui.widthBold(text, size) + 8.0f;
        Ui.roundRect(x, y, tw, h, h / 2.0f, -1728053248);
        Ui.textMiddle(text, x + 4.0f, y + h / 2.0f, size, -419430401, true);
        return tw;
    }

    private static void moreButton(float cx, float cy, float mx, float my) {
        boolean over = Math.abs(mx - cx) < 7.0f && Math.abs(my - cy) < 6.0f;
        Ui.roundRect(cx - 7.0f, cy - 5.5f, 14.0f, 11.0f, 5.5f, over ? -872415232 : -1728053248);
        for (int i = -1; i <= 1; ++i) {
            Ui.circle(cx + (float)i * 3.4f, cy, 1.05f, -251658241);
        }
    }

    private static boolean onMore(float cx, float cy, float mx, float my) {
        return Math.abs(mx - cx) < 8.0f && Math.abs(my - cy) < 7.0f;
    }

    private static void errorMark(float cx, float cy, float r) {
        Ui.circle(cx, cy, r, -10868176);
        Ui.line(cx, cy - r * 0.5f, cx, cy + r * 0.12f, Math.max(1.0f, r * 0.18f), true, Theme.DANGER);
        Ui.circle(cx, cy + r * 0.45f, Math.max(0.8f, r * 0.1f), Theme.DANGER);
    }

    private void renameField(float fx, float fy, float fw, float fh, float size, int accent) {
        Ui.roundRect(fx, fy, fw, fh, 4.0f, -535555048);
        Ui.accentOutline(fx, fy, fw, fh, 4.0f, 0.9f, accent);
        String shown = SkinLibraryWidget.tail(this.renameText, size, fw - 10.0f);
        Ui.textMiddle(shown, fx + 4.0f, fy + fh / 2.0f, size, -1, false);
        if (this.caret % 1.0f < 0.55f) {
            Ui.rect(fx + 4.0f + Ui.width(shown, size) + 1.0f, fy + 2.5f, 0.8f, fh - 5.0f, -1);
        }
    }

    private static String tail(String s, float size, float maxWidth) {
        if (Ui.width(s, size) <= maxWidth) {
            return s;
        }
        for (int i = 1; i < s.length(); ++i) {
            String t = "\u2026" + s.substring(i);
            if (!(Ui.width(t, size) <= maxWidth)) continue;
            return t;
        }
        return "\u2026";
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my)) {
            if (this.renaming != null) {
                this.commitRename();
            }
            this.filterFocused = false;
            return false;
        }
        SkinLibrary lib = this.skins.library();
        float fy = this.y + 1.0f;
        float fh = 18.0f;
        if (my >= fy && my < fy + fh) {
            if (mx >= this.x && mx < this.x + this.filterW()) {
                if (!this.filter.isEmpty() && mx >= this.x + this.filterW() - 16.0f) {
                    this.filter = "";
                    ModSounds.gui(Sfx.CLICK);
                } else if (!this.filterFocused) {
                    ModSounds.gui(Sfx.CLICK);
                }
                this.filterFocused = true;
                this.caret = 0.0f;
                return true;
            }
            this.filterFocused = false;
            if (mx >= this.sortX() && mx < this.sortX() + this.sortW()) {
                SkinLibrary.Sort[] all = SkinLibrary.Sort.values();
                int i = this.skins.sort.get().ordinal();
                this.skins.sort.set(all[(i + (button == 1 ? all.length - 1 : 1)) % all.length]);
                ModSounds.gui(Sfx.SELECT);
                return true;
            }
            if (mx >= this.favX() && mx < this.favX() + this.favW()) {
                this.skins.favoritesFirst.set(!this.skins.favoritesFirst.get());
                ModSounds.toggle(this.skins.favoritesFirst.get());
                return true;
            }
            return true;
        }
        this.filterFocused = false;
        if (lib.undoEntry() != null && this.undoPill.contains(mx, my)) {
            this.skins.undo();
            ModSounds.gui(Sfx.CONFIRM);
            return true;
        }
        float tw = this.tileW();
        float th = this.tileH();
        for (int s = 0; s < this.count(); ++s) {
            boolean more;
            float tx = this.tileX(s);
            float ty = this.tileY(s);
            if (mx < tx || mx >= tx + tw || my < ty || my >= ty + th) continue;
            SkinLibrary.Entry e = this.at(s);
            if (this.renaming != null && this.renaming != e) {
                this.commitRename();
            }
            if (e != null && e == this.renaming) {
                return true;
            }
            boolean bl = e != null && (Density.dense() ? SkinLibraryWidget.onMore(tx + tw - 11.0f, ty + th / 2.0f, mx, my) : SkinLibraryWidget.onMore(tx + tw - 13.0f, ty + 5.0f + (Density.compact() ? 9.5f : 11.0f) / 2.0f, mx, my)) ? true : (more = false);
            if (button == 1 || more) {
                if (e != null) {
                    this.openMenu(e, more ? tx + tw - 20.0f : mx, more ? ty + 4.0f : my, more ? 14.0f : 1.0f, more ? 12.0f : 1.0f);
                    ModSounds.gui(Sfx.DROPDOWN);
                }
                return true;
            }
            if (button == 0) {
                if (e == null) {
                    if (this.skins.active()) {
                        this.skins.wearAccount();
                        ModSounds.gui(Sfx.SELECT);
                    }
                } else if (e.state == SkinLibrary.State.ERROR) {
                    ModSounds.gui(Sfx.ERROR);
                } else if (!this.skins.wearing(e)) {
                    this.skins.wear(e);
                    ModSounds.gui(Sfx.SELECT);
                }
            }
            return true;
        }
        if (this.renaming != null) {
            this.commitRename();
        }
        return true;
    }

    private void openMenu(final SkinLibrary.Entry e, float ax, float ay, float aw, float ah) {
        final SkinLibrary lib = this.skins.library();
        boolean ok = e.state != SkinLibrary.State.ERROR;
        ContextMenu m = new ContextMenu(e.name);
        m.add("Wear", null, ok && !this.skins.wearing(e), new Runnable(){

            @Override
            public void run() {
                SkinLibraryWidget.this.skins.wear(e);
            }
        });
        m.add("Rename", null, true, new Runnable(){

            @Override
            public void run() {
                SkinLibraryWidget.this.renaming = e;
                SkinLibraryWidget.this.renameText = e.name;
                SkinLibraryWidget.this.caret = 0.0f;
            }
        });
        m.add("Model: Classic", e.slim ? null : "now", ok && e.slim, new Runnable(){

            @Override
            public void run() {
                lib.setSlim(e, false);
                SkinLibraryWidget.this.skins.changed(e);
            }
        });
        m.add("Model: Slim", e.slim ? "now" : null, ok && !e.slim, new Runnable(){

            @Override
            public void run() {
                lib.setSlim(e, true);
                SkinLibraryWidget.this.skins.changed(e);
            }
        });
        m.add(e.favorite ? "Remove from favorites" : "Add to favorites", null, true, new Runnable(){

            @Override
            public void run() {
                lib.setFavorite(e, !e.favorite);
            }
        });
        m.add("Show in folder", null, true, new Runnable(){

            @Override
            public void run() {
                SkinFiles.showInFolder(new File(lib.getDir(), e.fileName()));
            }
        });
        String why = this.skins.accountRefused(e);
        final float fx = ax;
        final float fy = ay;
        final float fw = aw;
        final float fh = ah;
        m.add("Set as my account skin\u2026", (String)(e.account ? "now" : (why == null ? null : (e.hd() ? "HD" : "unavailable"))), why == null && !e.account, new Runnable(){

            @Override
            public void run() {
                if (((SkinLibraryWidget)SkinLibraryWidget.this).skins.askBeforeAccount.get()) {
                    Popovers.open(new AccountConfirmPopover(SkinLibraryWidget.this.skins, e), fx, fy, fw, fh);
                } else {
                    SkinLibraryWidget.this.skins.uploadToAccount(e);
                }
            }
        }, e.account ? "Your account's skin already" : (why != null ? why : "Changes your real Minecraft skin, so everyone sees it"));
        m.add("Delete", "Undo for 5 s", true, new Runnable(){

            @Override
            public void run() {
                SkinLibraryWidget.this.skins.delete(e);
            }
        });
        Popovers.open(m, ax, ay, aw, ah);
    }

    private void commitRename() {
        SkinLibrary.Entry e = this.renaming;
        this.renaming = null;
        if (e != null && this.skins.library().rename(e, this.renameText)) {
            this.skins.changed(e);
        }
    }

    @Override
    public boolean keyTyped(char c, int key) {
        if (this.renaming != null) {
            if (key == 1) {
                this.renaming = null;
            } else if (key == 28 || key == 156) {
                this.commitRename();
            } else if (key == 14) {
                if (!this.renameText.isEmpty()) {
                    this.renameText = this.renameText.substring(0, this.renameText.length() - 1);
                }
            } else if (GuiScreen.func_175279_e((int)key)) {
                this.renameText = TextSetting.clean(this.renameText + GuiScreen.func_146277_j(), 32);
            } else if (GuiScreen.func_175278_g((int)key)) {
                this.renameText = "";
            } else if (c >= ' ' && c != '\u007f' && this.renameText.length() < 32) {
                this.renameText = TextSetting.clean(this.renameText + c, 32);
            }
            this.caret = 0.0f;
            ModSounds.key();
            return true;
        }
        if (this.filterFocused) {
            if (key == 1 || key == 28 || key == 156) {
                this.filterFocused = false;
            } else if (key == 14) {
                if (!this.filter.isEmpty()) {
                    this.filter = this.filter.substring(0, this.filter.length() - 1);
                }
            } else if (GuiScreen.func_175279_e((int)key)) {
                this.filter = TextSetting.clean(this.filter + GuiScreen.func_146277_j(), 32);
            } else if (GuiScreen.func_175278_g((int)key)) {
                this.filter = "";
            } else if (c >= ' ' && c != '\u007f' && this.filter.length() < 32) {
                this.filter = TextSetting.clean(this.filter + c, 32);
            }
            this.caret = 0.0f;
            ModSounds.key();
            return true;
        }
        return false;
    }

    @Override
    public boolean isFocused() {
        return this.renaming != null || this.filterFocused;
    }

    @Override
    public void unfocus() {
        if (this.renaming != null) {
            this.commitRename();
        }
        this.filterFocused = false;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        float fy = this.y + 1.0f;
        float fh = 18.0f;
        if (my >= fy && my < fy + fh) {
            if (mx >= this.x && mx < this.x + this.filterW()) {
                return "Shows only the skins whose name has these letters";
            }
            if (mx >= this.sortX() && mx < this.sortX() + this.sortW()) {
                return this.skins.sort.get().description() + " (click for the next order; right-click for the one before)";
            }
            if (mx >= this.favX() && mx < this.favX() + this.favW()) {
                return this.skins.favoritesFirst.get() ? "Favorites come first (click: in the order alone)" : "Favorites in the order with the rest (click: first)";
            }
            return null;
        }
        if (this.skins.library().undoEntry() != null && this.undoPill.contains(mx, my)) {
            return "Brings the skin back (and puts it on again if you wore it)";
        }
        float tw = this.tileW();
        float th = this.tileH();
        for (int s = 0; s < this.count(); ++s) {
            float tx = this.tileX(s);
            float ty = this.tileY(s);
            if (mx < tx || mx >= tx + tw || my < ty || my >= ty + th) continue;
            SkinLibrary.Entry e = this.at(s);
            if (e == null) {
                return this.skins.active() ? "Your account's skin: click to wear it again (Use a Custom Skin turns off)" : "Your account's skin: you wear it now";
            }
            if (e.state == SkinLibrary.State.ERROR) {
                return e.fileName() + ": " + e.error;
            }
            String model = e.slim ? "Slim" : "Classic";
            String size = e.hd() ? ", HD " + e.size + "\u00d7" + e.size : "";
            return e.name + " (" + model + size + "). " + (this.skins.wearing(e) ? "You wear it now." : "Click to wear it.") + " \u22ef or right-click for more.";
        }
        return null;
    }

    @Override
    public void searchItems(SearchList.Items out) {
        out.item(ACCOUNT, "My account skin", "Your account's own skin", "account", "default", "real skin");
        for (SkinLibrary.Entry e : this.skins.library().entries()) {
            out.item(e.fileName(), e.name, "A skin of your library" + (e.hd() ? " (HD)" : ""), e.slim ? "slim" : "classic");
        }
    }

    @Override
    public void searchFilter(Set<Object> keys) {
        this.searchKeys = keys;
        this.builtVersion = -1;
    }

    @Override
    public float reveal(Object key) {
        this.build();
        for (int s = 0; s < this.count(); ++s) {
            if (!SkinLibraryWidget.keyOf(this.at(s)).equals(key)) continue;
            return this.tileY(s) - this.y;
        }
        return -1.0f;
    }

    @Override
    public float revealHeight(Object key) {
        return this.tileH();
    }

    @Override
    public int searchVersion() {
        return this.skins.library().version();
    }
}

