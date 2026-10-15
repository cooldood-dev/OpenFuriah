/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiScreen
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Links;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.search.TextEdit;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.watermark.discord.DiscordSecrets;
import com.furiah.visuals.module.watermark.discord.DiscordState;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import net.minecraft.client.gui.GuiScreen;

final class DiscordConnectionWidget
extends Widget {
    static final String PORTAL = "https://discord.com/developers/applications";
    private static final float FIELD_H = 20.0f;
    private static final float LABEL_W = 86.0f;
    private static final String[] STEPS = new String[]{"Create an application in the Discord Developer Portal", "On its OAuth2 page, add the Redirect http://127.0.0.1", "Copy its Client ID and Client Secret into the fields below", "Press Connect, then approve Furiah's Visuals in the Discord app"};
    private final WaterMarkModule wm;
    private final TextEdit id;
    private final TextEdit secret;
    private int focus;
    private float caret;
    private float lastHeight = 200.0f;
    private boolean showSetup;
    private long forgetArmedUntil;
    private String note;
    private boolean noteError;
    private long noteUntil;
    private boolean awaitingOutcome;
    private final Pill open = new Pill();
    private final Pill copy = new Pill();
    private final Pill connect = new Pill();
    private final Pill forget = new Pill();
    private final Pill setup = new Pill();
    private float idY;
    private float secretY;
    private float fieldX;
    private float fieldW;
    static DiscordConnectionWidget lastForTest;

    DiscordConnectionWidget(WaterMarkModule wm) {
        this.wm = wm;
        this.id = wm.discordIdField;
        this.secret = wm.discordSecretField;
        DiscordSecrets s = wm.discord().secrets();
        if (this.id.text().isEmpty() && this.secret.text().isEmpty()) {
            this.id.set(s.clientId);
            this.secret.set(s.clientSecret);
        }
        lastForTest = this;
    }

    @Override
    public float height() {
        return this.lastHeight;
    }

    private DiscordState state() {
        return this.wm.discord().state();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        boolean steps;
        int logoColor;
        this.caret += dt;
        DiscordState st = this.state();
        boolean connected = st.connected();
        long now = System.currentTimeMillis();
        float cy = this.y + 2.0f;
        if (this.awaitingOutcome && connected) {
            this.awaitingOutcome = false;
            ModSounds.gui(Sfx.SUCCESS);
        } else if (this.awaitingOutcome && st.status == DiscordState.Status.FAILED) {
            this.awaitingOutcome = false;
            ModSounds.gui(Sfx.ERROR);
        }
        int tex = IslandIcons.texture();
        int n = logoColor = Theme.LIGHT ? -10983950 : -1;
        if (tex > 0) {
            float u0 = IslandIcons.u0(IslandIcons.Icon.DISCORD);
            float v0 = IslandIcons.v0(IslandIcons.Icon.DISCORD);
            Ui.image(tex, this.x - 1.0f, cy - 1.0f, 20.0f, 20.0f, u0, v0, u0 + IslandIcons.du(), v0 + IslandIcons.dv(), logoColor);
        }
        Ui.textMiddle("Discord", this.x + 24.0f, cy + 9.0f, 10.0f, Theme.TEXT, true);
        float sx = this.x + 24.0f + Ui.widthBold("Discord", 10.0f) + 14.0f;
        int light = DiscordConnectionWidget.statusColor(st);
        Ui.glow(sx + 3.0f, cy + 9.0f, 16.0f, ColorUtil.withAlpha(light, 0.5f));
        Ui.circle(sx + 3.0f, cy + 9.0f, 3.0f, light);
        Ui.textMiddle(Ui.ellipsize(this.statusText(st), 9.0f, this.x + this.w - sx - 12.0f, false), sx + 11.0f, cy + 9.0f, 9.0f, Theme.TEXT_DIM, false);
        cy += 26.0f;
        boolean bl = steps = !connected || this.showSetup;
        if (steps) {
            for (int i = 0; i < STEPS.length; ++i) {
                float rowY = cy + (float)i * 21.0f;
                Ui.circle(this.x + 8.0f, rowY + 8.0f, 7.5f, Theme.ACCENT_SOFT);
                String n2 = String.valueOf(i + 1);
                Ui.textMiddleHeavy(n2, this.x + 8.0f - Ui.widthHeavy(n2, 8.0f) / 2.0f, rowY + 8.0f, 8.0f, accent | 0xFF000000);
                float right = this.x + this.w;
                if (i == 0) {
                    this.open.layout(this.x + this.w - (Ui.width("Open \u2197", 8.8f) + 20.0f), rowY - 2.0f, "Open \u2197");
                    right = this.open.x - 8.0f;
                } else if (i == 1) {
                    this.copy.layout(this.x + this.w - (Ui.width("Copy", 8.8f) + 20.0f), rowY - 2.0f, "Copy");
                    right = this.copy.x - 8.0f;
                }
                Ui.textMiddle(Ui.ellipsize(STEPS[i], 9.0f, right - (this.x + 22.0f), false), this.x + 22.0f, rowY + 8.0f, 9.0f, Theme.TEXT_DIM, false);
                if (i == 0) {
                    this.open.draw("Open \u2197", mx, my, dt, accent, false, true);
                    continue;
                }
                if (i != 1) continue;
                this.copy.draw("Copy", mx, my, dt, accent, false, true);
            }
            this.fieldX = this.x + 86.0f;
            this.fieldW = this.w - 86.0f;
            this.idY = cy += (float)STEPS.length * 21.0f + 6.0f;
            this.drawField("Client ID", this.id, false, this.focus == 1, cy, mx, my, accent, "A long number (General Information page)");
            this.secretY = cy += 26.0f;
            this.drawField("Client Secret", this.secret, true, this.focus == 2, cy, mx, my, accent, "OAuth2 page (Reset Secret shows one)");
            cy += 28.0f;
        } else {
            this.secretY = -1000.0f;
            this.idY = -1000.0f;
        }
        String connectLabel = st.status == DiscordState.Status.WAITING_APPROVAL ? "Waiting for Discord\u2026" : (connected ? "Reconnect" : "Connect");
        boolean armed = now < this.forgetArmedUntil;
        String forgetLabel = armed ? "Click again to disconnect" : "Disconnect Discord";
        float bx = this.x;
        bx += this.connect.layout(bx, cy, connectLabel) + 8.0f;
        boolean saved = this.wm.discord().secrets().hasApp();
        if (saved || connected) {
            bx += this.forget.layout(bx, cy, forgetLabel) + 8.0f;
        } else {
            this.forget.w = 0.0f;
        }
        if (connected) {
            this.setup.layout(bx, cy, this.showSetup ? "Hide setup" : "Show setup");
        } else {
            this.setup.w = 0.0f;
        }
        this.connect.draw(connectLabel, mx, my, dt, accent, true, this.canConnect() && st.status != DiscordState.Status.WAITING_APPROVAL);
        if (this.forget.w > 0.0f) {
            this.forget.draw(forgetLabel, mx, my, dt, accent, false, true);
            if (armed) {
                Ui.outline(this.forget.x, this.forget.y, this.forget.w, 20.0f, 10.0f, 0.9f, ColorUtil.withAlpha(Theme.DANGER, 0.8f));
            }
        }
        if (this.setup.w > 0.0f) {
            this.setup.draw(this.showSetup ? "Hide setup" : "Show setup", mx, my, dt, accent, false, true);
        }
        cy += 26.0f;
        if (this.note != null && ClientClock.millis() < this.noteUntil) {
            Ui.text(Ui.ellipsize(this.note, 8.4f, this.w, false), this.x, cy, 8.4f, this.noteError ? Theme.DANGER : Theme.TEXT_DIM);
            cy += 13.0f;
        }
        Ui.text(Ui.ellipsize("Saved only on this computer (config/furiahsvisuals/discord.json), never in presets or codes.", 8.0f, this.w, false), this.x, cy, 8.0f, Theme.TEXT_MUTED);
        Ui.text(Ui.ellipsize("Discord's official local RPC, as your own app: nothing reads Discord's files or your account.", 8.0f, this.w, false), this.x, cy += 12.0f, 8.0f, Theme.TEXT_MUTED);
        this.lastHeight = (cy += 14.0f) - this.y;
    }

    private void drawField(String label, TextEdit edit, boolean masked, boolean focused, float fy, float mx, float my, int accent, String placeholder) {
        Ui.textMiddle(label, this.x, fy + 10.0f, 9.4f, Theme.TEXT, false);
        boolean over = mx >= this.fieldX && mx < this.fieldX + this.fieldW && my >= fy && my < fy + 20.0f;
        Ui.surface(this.fieldX, fy, this.fieldW, 20.0f, 6.0f, over || focused ? Theme.SURFACE_HOVER : Theme.SURFACE);
        if (focused) {
            Ui.accentOutline(this.fieldX, fy, this.fieldW, 20.0f, 6.0f, 0.9f, accent);
        } else {
            Ui.outline(this.fieldX, fy, this.fieldW, 20.0f, 6.0f, 0.9f, Theme.OUTLINE);
        }
        String text = edit.text();
        String shown = masked ? DiscordConnectionWidget.mask(text.length()) : text;
        float tx = this.fieldX + 8.0f;
        Ui.pushScissor(this.fieldX + 4.0f, fy, this.fieldW - 8.0f, 20.0f);
        if (text.isEmpty() && !focused) {
            Ui.textMiddle(placeholder, tx, fy + 10.0f, 8.8f, Theme.TEXT_MUTED, false);
        } else {
            float caretX = Ui.width(shown.substring(0, Math.min(shown.length(), edit.caret())), 8.8f);
            float shift = Math.max(0.0f, caretX - (this.fieldW - 20.0f));
            if (focused && edit.hasSelection()) {
                float a = Ui.width(shown.substring(0, edit.selectionStart()), 8.8f) - shift;
                float b = Ui.width(shown.substring(0, edit.selectionEnd()), 8.8f) - shift;
                Ui.roundRect(tx + a - 0.5f, fy + 4.0f, b - a + 1.0f, 12.0f, 2.0f, Theme.ACCENT_SELECTION);
            }
            Ui.textMiddle(shown, tx - shift, fy + 10.0f, 8.8f, Theme.TEXT, false);
            if (focused && this.caret % 1.06f < 0.6f) {
                Ui.rect(tx + caretX - shift, fy + 4.5f, 0.8f, 11.0f, Theme.TEXT);
            }
        }
        Ui.popScissor();
    }

    private static String mask(int n) {
        StringBuilder b = new StringBuilder(n);
        for (int i = 0; i < n; ++i) {
            b.append('\u2022');
        }
        return b.toString();
    }

    private static int statusColor(DiscordState st) {
        switch (st.status) {
            case CONNECTED: {
                return -12723068;
            }
            case WAITING_APPROVAL: 
            case CONNECTING: {
                return -19129;
            }
            case FAILED: 
            case UNSUPPORTED: {
                return Theme.DANGER;
            }
        }
        return Theme.TEXT_MUTED;
    }

    private String statusText(DiscordState st) {
        if (!this.wm.isEnabled()) {
            return "The WaterMark is off (the switch at the top)";
        }
        if (!this.wm.isShown(this.wm.discordItem)) {
            return this.wm.discord().secrets().hasToken() ? "Off: turn on Discord in Modules above" : "Not connected";
        }
        switch (st.status) {
            case CONNECTED: {
                return "Connected as " + (st.userName.isEmpty() ? "you" : st.userName);
            }
            case NOT_RUNNING: {
                return "Discord isn't running (trying again every few seconds)";
            }
            case NOT_SET_UP: {
                return "Not set up yet";
            }
            case NEEDS_CONNECT: {
                return "Press Connect";
            }
            case WAITING_APPROVAL: {
                return "Approve Furiah's Visuals in the Discord app\u2026";
            }
            case CONNECTING: {
                return st.message.isEmpty() ? "Connecting\u2026" : st.message;
            }
            case FAILED: 
            case UNSUPPORTED: {
                return st.message;
            }
        }
        return "Off";
    }

    private boolean canConnect() {
        return DiscordConnectionWidget.validId(this.id.text().trim()) && this.secret.text().trim().length() >= 16;
    }

    static boolean validId(String s) {
        if (s.length() < 15 || s.length() > 21) {
            return false;
        }
        for (int i = 0; i < s.length(); ++i) {
            if (Character.isDigit(s.charAt(i))) continue;
            return false;
        }
        return true;
    }

    private void say(String text, boolean error) {
        this.note = text;
        this.noteError = error;
        this.noteUntil = ClientClock.millis() + 6000L;
        if (error) {
            ModSounds.gui(Sfx.ERROR);
        }
    }

    private void pressConnect() {
        String i = this.id.text().trim();
        String sec = this.secret.text().trim();
        if (!DiscordConnectionWidget.validId(i)) {
            this.say("The Client ID is a long number: copy it from your app's General Information page", true);
            return;
        }
        if (sec.length() < 16) {
            this.say("Paste the Client Secret from your app's OAuth2 page (Reset Secret shows it once)", true);
            return;
        }
        this.focus = 0;
        if (!this.wm.isEnabled()) {
            this.wm.setEnabled(true);
        }
        this.wm.discordItem.shown.set(true);
        this.wm.discord().connect(i, sec);
        ModSounds.gui(Sfx.CLICK);
        this.awaitingOutcome = true;
        this.say("Discord will ask you to approve Furiah's Visuals: switch to the Discord app", false);
    }

    private void pressForget() {
        if (System.currentTimeMillis() < this.forgetArmedUntil) {
            this.forgetArmedUntil = 0L;
            this.wm.discord().forget();
            this.id.set("");
            this.secret.set("");
            this.showSetup = false;
            this.awaitingOutcome = false;
            ModSounds.gui(Sfx.CLICK);
            this.say("Disconnected: your app and sign-in were deleted from this computer", false);
        } else {
            this.forgetArmedUntil = System.currentTimeMillis() + 3000L;
            ModSounds.gui(Sfx.CONFIRM);
        }
    }

    static void openLink(String url) {
        Links.open(url);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my) || button != 0) {
            if (this.focus != 0 && !this.inField(mx, my, this.idY) && !this.inField(mx, my, this.secretY)) {
                this.focus = 0;
            }
            return false;
        }
        if (this.open.w > 0.0f && this.open.contains(mx, my) && (!this.state().connected() || this.showSetup)) {
            DiscordConnectionWidget.openLink(PORTAL);
            ModSounds.gui(Sfx.CLICK);
            this.say("Opened https://discord.com/developers/applications in your browser", false);
            return true;
        }
        if (this.copy.w > 0.0f && this.copy.contains(mx, my) && (!this.state().connected() || this.showSetup)) {
            GuiScreen.func_146275_d((String)"http://127.0.0.1");
            ModSounds.gui(Sfx.CLICK);
            this.say("Copied http://127.0.0.1: paste it as a Redirect on your app's OAuth2 page", false);
            return true;
        }
        if (this.connect.contains(mx, my)) {
            if (this.state().status != DiscordState.Status.WAITING_APPROVAL) {
                this.pressConnect();
            }
            return true;
        }
        if (this.forget.w > 0.0f && this.forget.contains(mx, my)) {
            this.pressForget();
            return true;
        }
        if (this.setup.w > 0.0f && this.setup.contains(mx, my)) {
            this.showSetup = !this.showSetup;
            return true;
        }
        if (this.inField(mx, my, this.idY)) {
            this.focus = 1;
            this.caret = 0.0f;
            this.id.moveTo(this.id.text().length(), false);
            return true;
        }
        if (this.inField(mx, my, this.secretY)) {
            this.focus = 2;
            this.caret = 0.0f;
            this.secret.moveTo(this.secret.text().length(), false);
            return true;
        }
        this.focus = 0;
        return false;
    }

    private boolean inField(float mx, float my, float fy) {
        return fy > -999.0f && mx >= this.fieldX && mx < this.fieldX + this.fieldW && my >= fy && my < fy + 20.0f;
    }

    @Override
    public boolean keyTyped(char c, int key) {
        TextEdit edit;
        if (this.focus == 0) {
            return false;
        }
        this.caret = 0.0f;
        if (key == 1) {
            this.focus = 0;
            return true;
        }
        if (key == 15) {
            this.focus = this.focus == 1 ? 2 : 1;
            return true;
        }
        if (key == 28 || key == 156) {
            if (this.focus == 1) {
                this.focus = 2;
            } else {
                this.pressConnect();
            }
            return true;
        }
        TextEdit textEdit = edit = this.focus == 1 ? this.id : this.secret;
        if (this.focus == 2 && (GuiScreen.func_175280_f((int)key) || GuiScreen.func_175277_d((int)key))) {
            return true;
        }
        edit.key(c, key);
        if (c >= ' ' && c != '\u007f' || key == 14) {
            ModSounds.key();
        }
        return true;
    }

    @Override
    public boolean isFocused() {
        return this.focus != 0;
    }

    @Override
    public void unfocus() {
        this.focus = 0;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        if (this.open.w > 0.0f && this.open.contains(mx, my)) {
            return "Opens https://discord.com/developers/applications (New Application, any name)";
        }
        if (this.copy.w > 0.0f && this.copy.contains(mx, my)) {
            return "Copies http://127.0.0.1";
        }
        if (this.connect.contains(mx, my)) {
            return "Asks Discord for your approval (a prompt in the Discord app)";
        }
        if (this.forget.w > 0.0f && this.forget.contains(mx, my)) {
            return "Deletes your app and sign-in from this computer (click twice)";
        }
        if (this.inField(mx, my, this.idY)) {
            return "Your app's Client ID (Application ID), from its General Information page";
        }
        if (this.inField(mx, my, this.secretY)) {
            return "Your app's Client Secret, from its OAuth2 page: private, never shared";
        }
        return null;
    }

    void connectForTest(String clientId, String clientSecret) {
        this.id.set(clientId);
        this.secret.set(clientSecret);
        this.pressConnect();
    }

    void forgetForTest() {
        this.pressForget();
        this.pressForget();
    }

    String statusForTest() {
        return this.statusText(this.state());
    }
}

