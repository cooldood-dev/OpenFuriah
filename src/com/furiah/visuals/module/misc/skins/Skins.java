/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.texture.ITextureObject
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.module.misc.skins;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.gui.popup.Popovers;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.misc.skins.AccountConfirmPopover;
import com.furiah.visuals.module.misc.skins.AccountUpload;
import com.furiah.visuals.module.misc.skins.AccountWidget;
import com.furiah.visuals.module.misc.skins.AddSkinsWidget;
import com.furiah.visuals.module.misc.skins.ClearSearchesWidget;
import com.furiah.visuals.module.misc.skins.CurrentSkinWidget;
import com.furiah.visuals.module.misc.skins.SkinBackWidget;
import com.furiah.visuals.module.misc.skins.SkinHooks;
import com.furiah.visuals.module.misc.skins.SkinLibrary;
import com.furiah.visuals.module.misc.skins.SkinLibraryWidget;
import com.furiah.visuals.module.misc.skins.SkinPreviews;
import com.furiah.visuals.module.misc.skins.SkinSearch;
import com.furiah.visuals.module.misc.skins.SkinSearchWidget;
import com.furiah.visuals.module.misc.skins.SkinTexture;
import com.furiah.visuals.module.misc.skins.SkinWheelContent;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.watermark.data.TrustedHttp;
import com.furiah.visuals.module.weapons.RadialWheel;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.TextSetting;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.util.ResourceLocation;

public final class Skins {
    private final Module owner;
    public final BooleanSetting on;
    public final TextSetting worn;
    public final ModeSetting<SkinLibrary.Sort> sort;
    public final BooleanSetting favoritesFirst;
    public final BooleanSetting autoModel;
    public final BooleanSetting rememberSearches;
    public final BooleanSetting notify;
    public final BooleanSetting askBeforeAccount;
    private SkinLibrary library;
    private RadialWheel wheel;
    private SkinWheelContent wheelContent;
    private SkinPreviews previews;
    private final SkinSearch search = new SkinSearch();
    private SkinLibrary.Entry wornEntry;
    private String resolvedFrom;
    private Object shown;
    private String warnedAbout;
    private SkinSearch.Result result;
    private SkinSearch.Result tried;
    private SkinSearch.Result account;
    private boolean accountAsked;
    private boolean resultNoted;
    private String refused;
    private SkinLibrary.Entry uploading;
    private int uploadStage;
    private volatile AccountUpload.Outcome uploadOutcome;
    private String accountMessage;
    private boolean accountMessageError;
    private long accountMessageAt;
    static boolean availableForTest;
    private static volatile int uploadCalls;
    private static volatile String uploadHeader;

    public Skins(Module owner, BooleanSetting on, TextSetting worn, ModeSetting<SkinLibrary.Sort> sort, BooleanSetting favoritesFirst, BooleanSetting autoModel, BooleanSetting rememberSearches, BooleanSetting notify, BooleanSetting askBeforeAccount) {
        this.owner = owner;
        this.on = on;
        this.worn = worn;
        this.sort = sort;
        this.favoritesFirst = favoritesFirst;
        this.autoModel = autoModel;
        this.rememberSearches = rememberSearches;
        this.notify = notify;
        this.askBeforeAccount = askBeforeAccount;
        worn.addListener(new Runnable(){

            @Override
            public void run() {
                Skins.this.resolvedFrom = null;
            }
        });
    }

    public SkinLibrary library() {
        if (this.library == null) {
            this.library = new SkinLibrary(new File(FuriahsVisuals.instance.getDataDir(), "skins"));
            this.library.load();
        }
        this.library.autoModel = this.autoModel.get();
        return this.library;
    }

    SkinPreviews previews() {
        if (this.previews == null) {
            this.previews = new SkinPreviews();
        }
        return this.previews;
    }

    public boolean active() {
        return this.owner.isEnabled() && this.on.get() && (this.tried != null || this.wornEntry != null);
    }

    public SkinLibrary.Entry wornEntry() {
        this.resolve();
        return this.wornEntry;
    }

    SkinSearch.Result tried() {
        return this.tried;
    }

    public void update() {
        SkinLibrary lib = this.library();
        this.resolve();
        this.searches();
        this.uploadSteps();
        lib.update(this.shown instanceof SkinLibrary.Entry ? (SkinLibrary.Entry)this.shown : null);
        if (!this.active()) {
            this.show(null);
            return;
        }
        if (this.tried != null) {
            if (this.ensureTexture(this.tried)) {
                this.show(this.tried);
            }
            return;
        }
        if (lib.want(this.wornEntry)) {
            this.show(this.wornEntry);
        } else if (this.shown instanceof SkinLibrary.Entry && this.shown != this.wornEntry) {
            lib.want((SkinLibrary.Entry)this.shown);
        }
    }

    public void stop() {
        this.show(null);
    }

    private void show(Object what) {
        Object before = this.shown;
        this.shown = what;
        if (what instanceof SkinLibrary.Entry) {
            SkinLibrary.Entry e = (SkinLibrary.Entry)what;
            SkinHooks.wear(e.location(), e.slim);
        } else if (what instanceof SkinSearch.Result) {
            SkinSearch.Result r = (SkinSearch.Result)what;
            SkinHooks.wear(r.location(), r.slim);
        } else {
            SkinHooks.wear(null, false);
        }
        if (before instanceof SkinSearch.Result && before != what) {
            this.release((SkinSearch.Result)before);
        }
    }

    private void resolve() {
        String v = this.worn.get();
        SkinLibrary lib = this.library();
        if (v.equals(this.resolvedFrom) && (this.wornEntry == null || lib.contains(this.wornEntry))) {
            return;
        }
        this.resolvedFrom = v;
        this.wornEntry = null;
        if (v.isEmpty()) {
            return;
        }
        int bar = v.indexOf(124);
        String hash = bar < 0 ? v : v.substring(0, bar);
        String name = bar < 0 ? "" : v.substring(bar + 1);
        SkinLibrary.Entry e = lib.byHash(hash);
        if (e == null && !name.isEmpty()) {
            e = lib.byName(name);
        }
        if (e != null) {
            this.wornEntry = e;
            return;
        }
        if (this.on.get() && this.owner.isEnabled() && !v.equals(this.warnedAbout)) {
            this.warnedAbout = v;
            FuriahsVisuals.chat("Skins: " + (name.isEmpty() ? "the skin picked" : "\u00a7f" + name + "\u00a77") + " isn't in your skin library, so your account skin shows. Add it in Misc \u203a Skins.");
        }
    }

    public void wear(SkinLibrary.Entry e) {
        if (e == null || e.state == SkinLibrary.State.ERROR) {
            return;
        }
        SkinLibrary lib = this.library();
        this.tried = null;
        this.worn.set(Skins.value(e));
        this.resolvedFrom = null;
        this.resolve();
        lib.worn(e);
        lib.want(e);
        this.turnOn();
    }

    private void turnOn() {
        if (!this.on.get()) {
            this.on.set(true);
        }
        if (!this.owner.isEnabled()) {
            this.owner.setEnabled(true);
        }
    }

    public void wearAccount() {
        this.tried = null;
        this.on.set(false);
        this.show(null);
    }

    public boolean wearing(SkinLibrary.Entry e) {
        return e != null && this.active() && this.tried == null && e == this.wornEntry;
    }

    static String value(SkinLibrary.Entry e) {
        return e.hash + "|" + e.name;
    }

    public void changed(SkinLibrary.Entry e) {
        if (e == this.wornEntry) {
            this.worn.set(Skins.value(e));
            this.resolvedFrom = this.worn.get();
            if (this.shown == e) {
                this.show(e);
            }
        }
    }

    public void delete(SkinLibrary.Entry e) {
        boolean wasWorn = this.wearing(e);
        if (wasWorn) {
            this.wearAccount();
        }
        this.library().delete(e, wasWorn);
        if (this.previews != null) {
            this.previews.forget(e.hash);
        }
    }

    public void undo() {
        boolean[] wasWorn = new boolean[1];
        SkinLibrary.Entry e = this.library().undo(wasWorn);
        if (e != null && wasWorn[0]) {
            this.wear(e);
        }
    }

    public ResourceLocation shownSkin() {
        return SkinHooks.worn();
    }

    public void search(String query) {
        String why = SkinSearch.invalid(query);
        if (why != null) {
            this.refused = why;
            return;
        }
        this.refused = null;
        SkinSearch.Result r = this.search.search(query);
        if (this.result != null && this.result != r) {
            this.release(this.result);
        }
        this.result = r;
        this.resultNoted = false;
    }

    SkinSearch.Result result() {
        return this.result;
    }

    String refused() {
        return this.refused;
    }

    private void searches() {
        SkinSearch.Result a;
        SkinSearch.Result r = this.result;
        if (r != null && r.done() && !this.resultNoted) {
            this.resultNoted = true;
            if ((r.status == SkinSearch.Status.FOUND || r.status == SkinSearch.Status.DEFAULT_SKIN) && this.rememberSearches.get() && r.name != null) {
                this.library().searched(r.name);
            }
        }
        if (r != null && r.status == SkinSearch.Status.FOUND) {
            this.ensureTexture(r);
        }
        if ((a = this.account) != null && a.done() && a.status == SkinSearch.Status.FOUND && this.ensureTexture(a)) {
            SkinHooks.fetchedAccount(a.location(), a.slim);
        }
    }

    private boolean ensureTexture(SkinSearch.Result r) {
        if (r.texture != null) {
            return true;
        }
        if (r.status != SkinSearch.Status.FOUND || r.image == null) {
            return false;
        }
        SkinTexture t = new SkinTexture(r.image.argb, r.image.size);
        Minecraft.func_71410_x().func_110434_K().func_110579_a(r.location(), (ITextureObject)t);
        r.texture = t;
        return true;
    }

    private void release(SkinSearch.Result r) {
        if (r == null || r == this.result || r == this.tried || r == this.account || r == this.shown || r.texture == null) {
            return;
        }
        r.texture.func_147631_c();
        r.texture = null;
    }

    public void tryOn() {
        SkinSearch.Result r = this.result;
        if (r == null || r.status != SkinSearch.Status.FOUND) {
            return;
        }
        this.ensureTexture(r);
        this.tried = r;
        this.turnOn();
    }

    public void save(final SkinSearch.Result r) {
        if (r == null || r.status != SkinSearch.Status.FOUND || r.png == null) {
            return;
        }
        final boolean wasTried = r == this.tried;
        this.library().saveDownloaded(r.png, r.name, r.slim, r.image, SkinLibrary.Source.SEARCH, new Consumer<SkinLibrary.Entry>(){

            @Override
            public void accept(SkinLibrary.Entry e) {
                if (wasTried && Skins.this.tried == r) {
                    Skins.this.wear(e);
                }
            }
        });
    }

    boolean ownerOn() {
        return this.owner.isEnabled();
    }

    public RadialWheel wheel() {
        if (this.wheel == null) {
            this.wheelContent = new SkinWheelContent(this);
            this.wheel = RadialWheel.create(this.wheelContent);
        }
        return this.wheel;
    }

    void announce(String name) {
        if (!this.notify.get()) {
            return;
        }
        WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
        if (wm != null) {
            wm.uiNotice("skin", "Skin: " + name, IslandIcons.Icon.SKIN);
        }
    }

    public void cycle(int dir) {
        int at;
        this.wheel();
        List<SkinLibrary.Entry> favs = this.wheelContent.favorites();
        if (favs.isEmpty()) {
            WaterMarkModule wm;
            if (this.notify.get() && (wm = FuriahsVisuals.instance.getWaterMark()) != null) {
                wm.uiNotice("skin", "No favorite skins yet", IslandIcons.Icon.SKIN);
            }
            return;
        }
        int n = at = this.active() && this.tried == null ? favs.indexOf(this.wornEntry) : -1;
        int next = at < 0 ? (dir > 0 ? 0 : favs.size() - 1) : ((at + dir) % favs.size() + favs.size()) % favs.size();
        SkinLibrary.Entry e = favs.get(next);
        this.wear(e);
        this.announce(e.name);
    }

    String accountRefused(SkinLibrary.Entry e) {
        String why = AccountUpload.refused(e);
        if (why != null && availableForTest && (e == null || !e.hd()) && e != null && e.state == SkinLibrary.State.READY) {
            return null;
        }
        return why;
    }

    public void uploadToAccount(SkinLibrary.Entry e) {
        String why = this.accountRefused(e);
        if (why != null) {
            this.accountSay(why, true);
            return;
        }
        if (this.uploading != null) {
            return;
        }
        this.uploading = e;
        this.uploadStage = 1;
        this.uploadOutcome = null;
        this.accountSay("Changing your account skin to " + e.name + "\u2026", false);
        this.askAccount();
    }

    private void uploadSteps() {
        UUID id;
        SkinLibrary.Entry e = this.uploading;
        if (e == null) {
            return;
        }
        SkinLibrary lib = this.library();
        if (this.uploadStage == 1) {
            SkinSearch.Result a = this.account;
            if (a != null && !a.done()) {
                return;
            }
            if (a != null && a.status == SkinSearch.Status.FOUND && a.png != null && lib.byHash(a.image.hash) == null) {
                this.uploadStage = 2;
                String name = Minecraft.func_71410_x().func_110432_I().func_111285_a() + " (account)";
                lib.saveDownloaded(a.png, name, a.slim, a.image, SkinLibrary.Source.ACCOUNT, new Consumer<SkinLibrary.Entry>(){

                    @Override
                    public void accept(SkinLibrary.Entry copy) {
                        if (Skins.this.uploadStage == 2) {
                            Skins.this.uploadStage = 3;
                        }
                    }
                });
                return;
            }
            this.uploadStage = 3;
        }
        if (this.uploadStage == 2) {
            return;
        }
        if (this.uploadStage == 3) {
            this.uploadStage = 4;
            final File file = new File(lib.getDir(), e.fileName());
            final boolean slim = e.slim;
            Thread t = new Thread(new Runnable(){

                @Override
                public void run() {
                    try {
                        byte[] png = Files.readAllBytes(file.toPath());
                        Skins.this.uploadOutcome = AccountUpload.run(png, slim);
                    }
                    catch (IOException | RuntimeException ex) {
                        Skins.this.uploadOutcome = new AccountUpload.Outcome(false, "Could not read the skin's file.");
                    }
                }
            }, "Furiah's Visuals account skin");
            t.setDaemon(true);
            t.start();
            return;
        }
        AccountUpload.Outcome o = this.uploadOutcome;
        if (o == null) {
            return;
        }
        this.uploading = null;
        this.uploadStage = 0;
        this.uploadOutcome = null;
        if (!o.ok) {
            this.accountSay(o.message, true);
            return;
        }
        lib.markAccount(e);
        this.accountSay("Your account skin is now " + e.name + ". Other players see it after you rejoin a server.", false);
        WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
        if (wm != null) {
            wm.accountSkinUpdated();
        }
        if ((id = SkinHooks.sessionId()) != null) {
            this.search.forget(id.toString().replace("-", ""));
            this.accountAsked = false;
            this.askAccount();
        }
    }

    private void accountSay(String text, boolean error) {
        this.accountMessage = text;
        this.accountMessageError = error;
        this.accountMessageAt = ClientClock.millis();
    }

    String accountMessage() {
        if (this.uploading != null) {
            return this.accountMessage;
        }
        return this.accountMessage != null && ClientClock.millis() - this.accountMessageAt < (this.accountMessageError ? 20000L : 10000L) ? this.accountMessage : null;
    }

    boolean accountMessageIsError() {
        return this.accountMessageError;
    }

    public static void availableForTest(boolean on) {
        availableForTest = on;
    }

    public static void searchAnswersForTest(final Function<String, TrustedHttp.Answer> answers) {
        SkinSearch.fetch = answers == null ? SkinSearch.MOJANG : new SkinSearch.Fetch(){

            @Override
            public TrustedHttp.Answer get(String url, int maxBytes) throws IOException {
                TrustedHttp.Answer a = (TrustedHttp.Answer)answers.apply(url);
                if (a == null) {
                    throw new IOException("no network (test)");
                }
                return a;
            }
        };
    }

    public void forgetSearchesForTest() {
        this.search.forgetAllForTest();
    }

    public static void accountAnswersForTest(final String token, final BiFunction<Integer, String, TrustedHttp.Answer> answers) {
        uploadCalls = 0;
        uploadHeader = null;
        AccountUpload.tokens = token == null ? AccountUpload.SESSION : new AccountUpload.Tokens(){

            @Override
            public String token() {
                return token;
            }
        };
        AccountUpload.sender = answers == null ? AccountUpload.MOJANG : new AccountUpload.Sender(){

            @Override
            public TrustedHttp.Answer send(byte[] png, boolean slim, String authorization) throws IOException {
                uploadCalls++;
                uploadHeader = authorization;
                TrustedHttp.Answer a = (TrustedHttp.Answer)answers.apply(uploadCalls, slim ? "slim" : "classic");
                if (a == null) {
                    throw new IOException("no network (test)");
                }
                return a;
            }
        };
    }

    public static String uploadsForTest(String token) {
        return uploadCalls + " sent, header " + (uploadHeader == null ? "none" : (uploadHeader.equals("Bearer " + token) ? "Bearer + the token" : "other"));
    }

    public void confirmForTest(SkinLibrary.Entry e) {
        Popovers.open(new AccountConfirmPopover(this, e), 200.0f, 120.0f, 1.0f, 1.0f);
    }

    public boolean uploadingForTest() {
        return this.uploading != null;
    }

    public String accountMessageForTest() {
        return (this.uploading != null ? "busy: " : "") + this.accountMessage;
    }

    void askAccount() {
        if (this.accountAsked) {
            return;
        }
        this.accountAsked = true;
        UUID id = SkinHooks.sessionId();
        if (id != null && id.version() == 4) {
            this.account = this.search.search(id.toString().replace("-", ""));
        }
    }

    public void accountForTest(String uuid) {
        this.accountAsked = true;
        this.account = this.search.search(uuid);
    }

    public String accountStateForTest() {
        return this.account == null ? "not asked" : this.account.status.name().toLowerCase(Locale.ROOT) + (this.account.name != null ? " " + this.account.name : "");
    }

    public Widget currentWidget() {
        return new CurrentSkinWidget(this);
    }

    public Widget backWidget() {
        return new SkinBackWidget(this);
    }

    public Widget searchWidget() {
        return new SkinSearchWidget(this);
    }

    public Widget addWidget() {
        return new AddSkinsWidget(this);
    }

    public Widget libraryWidget() {
        return new SkinLibraryWidget(this);
    }

    public Widget clearSearchesWidget() {
        return new ClearSearchesWidget(this);
    }

    public Widget accountWidget() {
        return new AccountWidget(this);
    }

    public void searchForTest(String q) {
        this.search(q);
    }

    public String searchStateForTest() {
        if (this.refused != null) {
            return "refused: " + this.refused;
        }
        SkinSearch.Result r = this.result;
        if (r == null) {
            return "none";
        }
        return r.status.name().toLowerCase(Locale.ROOT) + (r.name != null ? " " + r.name : "") + (r.status == SkinSearch.Status.FOUND ? (r.slim ? " slim" : " classic") + " " + r.image.size : "") + (r.message != null ? " (" + r.message + ")" : "");
    }

    public void tryOnForTest() {
        this.tryOn();
    }

    public void saveForTest() {
        this.save(this.result);
    }

    public boolean triedShownForTest() {
        return this.tried != null && this.shown == this.tried;
    }
}

