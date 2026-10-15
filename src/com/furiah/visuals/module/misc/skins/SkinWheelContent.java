/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.module.misc.skins;

import com.furiah.visuals.core.Keybinds;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.module.misc.skins.SkinHooks;
import com.furiah.visuals.module.misc.skins.SkinLibrary;
import com.furiah.visuals.module.misc.skins.SkinSearch;
import com.furiah.visuals.module.misc.skins.Skins;
import com.furiah.visuals.module.weapons.WheelContent;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.ColorUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;

final class SkinWheelContent
implements WheelContent {
    private final Skins skins;
    private final List<SkinLibrary.Entry> favorites = new ArrayList<SkinLibrary.Entry>();
    private int builtVersion = -1;
    private SkinLibrary.Entry previous;
    private boolean hasPrevious;

    SkinWheelContent(Skins skins) {
        this.skins = skins;
    }

    List<SkinLibrary.Entry> favorites() {
        SkinLibrary lib = this.skins.library();
        if (lib.version() != this.builtVersion) {
            this.builtVersion = lib.version();
            this.favorites.clear();
            for (SkinLibrary.Entry e : lib.sorted(SkinLibrary.Sort.NAME, true, null)) {
                if (!e.favorite || e.state == SkinLibrary.State.ERROR) continue;
                this.favorites.add(e);
            }
        }
        return this.favorites;
    }

    private SkinLibrary.Entry entry(int index) {
        List<SkinLibrary.Entry> f = this.favorites();
        return index >= 1 && index - 1 < f.size() ? f.get(index - 1) : null;
    }

    @Override
    public int size() {
        return 1 + this.favorites().size();
    }

    @Override
    public int perPage() {
        return 0;
    }

    @Override
    public int current() {
        if (!this.skins.active()) {
            return 0;
        }
        if (this.skins.tried() != null) {
            return -1;
        }
        int i = this.favorites().indexOf(this.skins.wornEntry());
        return i < 0 ? -1 : i + 1;
    }

    @Override
    public boolean apply(int index) {
        boolean accountBefore;
        SkinLibrary.Entry was = this.skins.active() && this.skins.tried() == null ? this.skins.wornEntry() : null;
        boolean bl = accountBefore = !this.skins.active();
        if (index == 0) {
            if (accountBefore) {
                return false;
            }
            this.previous = was;
            this.hasPrevious = was != null;
            this.skins.wearAccount();
            this.skins.announce("My account skin");
            return true;
        }
        SkinLibrary.Entry e = this.entry(index);
        if (e == null || this.skins.wearing(e)) {
            return false;
        }
        this.previous = was;
        this.hasPrevious = true;
        this.skins.wear(e);
        this.skins.announce(e.name);
        return true;
    }

    @Override
    public boolean swapBack() {
        SkinLibrary.Entry now;
        if (!this.hasPrevious) {
            return false;
        }
        SkinLibrary.Entry back = this.previous;
        SkinLibrary.Entry entry = now = this.skins.active() && this.skins.tried() == null ? this.skins.wornEntry() : null;
        if (back != null && !this.skins.library().contains(back)) {
            return false;
        }
        this.previous = now;
        if (back == null) {
            if (!this.skins.active()) {
                return false;
            }
            this.skins.wearAccount();
            this.skins.announce("My account skin");
        } else {
            this.skins.wear(back);
            this.skins.announce(back.name);
        }
        return true;
    }

    @Override
    public String name(int index) {
        if (index < 0) {
            if (!this.skins.active()) {
                return "My account skin";
            }
            SkinSearch.Result t = this.skins.tried();
            if (t != null) {
                return t.name;
            }
            SkinLibrary.Entry w = this.skins.wornEntry();
            return w == null ? "My account skin" : w.name;
        }
        if (index == 0) {
            return "My account skin";
        }
        SkinLibrary.Entry e = this.entry(index);
        return e == null ? "?" : e.name;
    }

    @Override
    public String detail(int index) {
        SkinLibrary.Entry e;
        if (index < 0) {
            SkinLibrary.Entry entry = e = this.skins.active() && this.skins.tried() == null ? this.skins.wornEntry() : null;
            if (e == null) {
                return this.skins.active() ? "Not saved" : "Everyone sees it";
            }
        } else {
            if (index == 0) {
                return "Everyone sees it";
            }
            e = this.entry(index);
            if (e == null) {
                return "";
            }
        }
        return (e.slim ? "Slim" : "Classic") + (e.hd() ? " \u00b7 HD " + e.size : "");
    }

    @Override
    public String target() {
        return "Only you see it";
    }

    @Override
    public boolean usable() {
        return this.skins.ownerOn();
    }

    @Override
    public KeyBinding key() {
        return Keybinds.skinWheel;
    }

    @Override
    public void pressed() {
        SkinLibrary lib = this.skins.library();
        for (SkinLibrary.Entry e : this.favorites()) {
            lib.ensureFace(e);
        }
    }

    @Override
    public void lit(int index) {
    }

    @Override
    public void idle() {
    }

    @Override
    public void prepare(int[] shown, int count, int lit, int middle, int slotPx, int bigPx, boolean live, double time) {
    }

    @Override
    public boolean picture(int index, float x, float y, float size, float alpha) {
        return this.head(index, x, y, size * 0.74f, alpha);
    }

    @Override
    public boolean bigPicture(int index, float x, float y, float size, float alpha) {
        return this.head(index, x, y, size * 0.5f, alpha);
    }

    private boolean head(int index, float x, float y, float s, float alpha) {
        boolean account;
        int color = ColorUtil.withAlpha(-1, Math.max(0.0f, Math.min(1.0f, alpha)));
        float r = s * 0.16f;
        SkinLibrary.Entry e = null;
        if (index < 0) {
            SkinSearch.Result t;
            SkinSearch.Result result = t = this.skins.active() ? this.skins.tried() : null;
            if (t != null && t.texture != null) {
                return SkinWheelContent.face(t.location(), x, y, s, r, color);
            }
            e = this.skins.active() ? this.skins.wornEntry() : null;
            account = e == null;
        } else {
            boolean bl = account = index == 0;
            if (!account) {
                e = this.entry(index);
            }
        }
        if (account) {
            boolean[] slim = new boolean[1];
            return SkinWheelContent.face(SkinHooks.accountSkin(slim), x, y, s, r, color);
        }
        if (e == null || e.faceTexture() <= 0) {
            return false;
        }
        Ui.roundedImage(e.faceTexture(), x - s / 2.0f, y - s / 2.0f, s, s, r, 0.0f, 0.0f, 1.0f, 1.0f, color);
        return true;
    }

    private static boolean face(ResourceLocation skin, float x, float y, float s, float r, int color) {
        int t = BodyProxy.texture(skin);
        if (t <= 0) {
            return false;
        }
        Ui.roundedImagePair(t, x - s / 2.0f, y - s / 2.0f, s, s, r, 0.125f, 0.125f, 0.25f, 0.25f, true, 0.625f, 0.125f, 0.75f, 0.25f, color);
        return true;
    }
}

