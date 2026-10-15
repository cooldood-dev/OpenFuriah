/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.gui.GuiIngameMenu
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.settings.KeyBinding
 *  org.lwjgl.input.Keyboard
 *  org.lwjgl.input.Mouse
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.weapons.WeaponHooks;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WheelContent;
import com.furiah.visuals.module.weapons.WheelRenderer;
import com.furiah.visuals.module.weapons.WheelSettings;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

final class WeaponWheel {
    static final List<WeaponWheel> ALL = new CopyOnWriteArrayList<WeaponWheel>();
    static final long TAP_NANOS = 200000000L;
    private static final float SELECTOR_PER_TURN = 0.005882353f;
    static final float DEAD_ZONE = 0.34f;
    private final WheelSettings s;
    final WheelContent content;
    final WheelRenderer renderer;
    State state = State.CLOSED;
    boolean inMenu;
    int selected = -1;
    int page;
    float selX;
    float selY;
    long openedAt;
    long closedAt;
    int picked = -1;
    private long pressedAt;
    private boolean keyWasDown;
    private int lastHurtTime;
    private boolean escUsed;
    private long usedAtMs = -4611686018427387904L;
    private static final long KEEP_LOADED_MS = 300000L;
    Boolean testKey;

    WeaponWheel(WheelSettings settings, WheelContent content) {
        this.s = settings;
        this.content = content;
        this.renderer = new WheelRenderer(this, settings, content);
        ALL.add(this);
    }

    int size() {
        return Math.min(48, this.content.size());
    }

    int perPage() {
        int own = this.content.perPage();
        return Math.max(2, Math.min(12, own > 0 ? own : (int)Math.round(this.s.perPage.get())));
    }

    int pages() {
        int n = this.size();
        return Math.max(1, (n + this.perPage() - 1) / this.perPage());
    }

    int pageStart(int p) {
        return Math.max(0, p) * this.perPage();
    }

    int pageCount(int p) {
        return Math.max(0, Math.min(this.perPage(), this.size() - this.pageStart(p)));
    }

    private boolean usable(Minecraft mc) {
        EntityPlayerSP p = mc.field_71439_g;
        return this.content.usable() && WeaponHooks.hooksIn() && mc.field_71441_e != null && p != null && mc.field_71462_r == null && !p.field_70128_L && p.func_110143_aJ() > 0.0f && (mc.field_71442_b == null || !mc.field_71442_b.func_78747_a());
    }

    private static boolean keyDown(int code) {
        try {
            if (code == 0) {
                return false;
            }
            if (code < 0) {
                int button = code + 100;
                return button >= 0 && button < 16 && Mouse.isButtonDown((int)button);
            }
            return code < 256 && Keyboard.isKeyDown((int)code);
        }
        catch (LinkageError | RuntimeException e) {
            return false;
        }
    }

    void frame() {
        boolean hold;
        Minecraft mc = Minecraft.func_71410_x();
        long now = ClientClock.nanos();
        long real = System.nanoTime();
        if (this.state == State.CLOSING && now - this.closedAt > 150000000L) {
            this.state = State.CLOSED;
            this.picked = -1;
            this.renderer.closed();
        }
        if (this.inMenu) {
            return;
        }
        boolean usable = this.usable(mc);
        KeyBinding kb = this.content.key();
        boolean down = this.testKey != null ? this.testKey : kb != null && WeaponWheel.keyDown(kb.func_151463_i());
        boolean pressed = down && !this.keyWasDown;
        this.keyWasDown = down;
        if (!usable) {
            if (this.state == State.OPEN) {
                this.cancel(false);
            } else if (this.state == State.PENDING) {
                this.state = State.CLOSED;
            }
            return;
        }
        boolean bl = hold = this.s.mode.get() == WeaponOptions.WheelMode.HOLD;
        if (pressed) {
            this.usedAtMs = System.currentTimeMillis();
            this.content.pressed();
        }
        switch (this.state) {
            case CLOSED: 
            case CLOSING: {
                if (!pressed) break;
                if (hold && this.s.quickSwap.get()) {
                    this.state = State.PENDING;
                    this.pressedAt = real;
                    break;
                }
                this.open();
                break;
            }
            case PENDING: {
                if (!down) {
                    this.state = State.CLOSED;
                    if (!this.content.swapBack()) break;
                    ModSounds.gui(Sfx.SELECT);
                    break;
                }
                if (real - this.pressedAt < 200000000L) break;
                this.open();
                break;
            }
            case OPEN: {
                if (hold && !down) {
                    this.pickOrCancel();
                    break;
                }
                if (hold || !pressed) break;
                this.pickOrCancel();
                break;
            }
        }
    }

    void tick() {
        int hurt;
        EntityPlayerSP p = Minecraft.func_71410_x().field_71439_g;
        int n = hurt = p == null ? 0 : p.field_70737_aN;
        if (this.state == State.OPEN && !this.inMenu && this.s.closeOnDamage.get() && hurt > this.lastHurtTime) {
            this.cancel(true);
        }
        this.lastHurtTime = hurt;
    }

    void open() {
        for (WeaponWheel w : ALL) {
            if (w == this || w.state != State.OPEN && w.state != State.PENDING) continue;
            w.cancel(false);
        }
        this.state = State.OPEN;
        this.openedAt = ClientClock.nanos();
        this.picked = -1;
        this.selected = Math.min(this.content.current(), this.size() - 1);
        int n = this.page = this.selected >= 0 ? this.selected / this.perPage() : 0;
        if (this.selected >= 0) {
            this.pointAt(this.selected);
        } else {
            this.selY = 0.0f;
            this.selX = 0.0f;
        }
        this.renderer.opened();
        ModSounds.gui(Sfx.GUI_OPEN);
    }

    void openInMenu() {
        this.inMenu = true;
        this.usedAtMs = System.currentTimeMillis();
        this.content.pressed();
        this.open();
    }

    boolean recentlyUsed() {
        return System.currentTimeMillis() - this.usedAtMs < 300000L;
    }

    void pickOrCancel() {
        if (this.state != State.OPEN) {
            return;
        }
        if (this.selected < 0 || this.selected >= this.size()) {
            this.cancel(true);
            return;
        }
        boolean changed = this.content.apply(this.selected);
        this.picked = this.selected;
        this.state = State.CLOSING;
        this.closedAt = ClientClock.nanos();
        ModSounds.gui(changed ? Sfx.SELECT : Sfx.GUI_CLOSE);
    }

    void cancel(boolean sound) {
        if (this.state != State.OPEN && this.state != State.PENDING) {
            return;
        }
        boolean wasOpen = this.state == State.OPEN;
        this.state = wasOpen ? State.CLOSING : State.CLOSED;
        this.closedAt = ClientClock.nanos();
        this.picked = -1;
        if (sound && wasOpen) {
            ModSounds.gui(Sfx.GUI_CLOSE);
        }
    }

    void closeInMenu() {
        if (this.state == State.OPEN) {
            this.cancel(false);
        }
        this.inMenu = false;
        this.state = State.CLOSED;
        this.picked = -1;
        this.renderer.closed();
    }

    boolean isOpen() {
        return this.state == State.OPEN;
    }

    boolean showing() {
        return this.state == State.OPEN || this.state == State.CLOSING;
    }

    private void pointAt(int index) {
        int p = index / this.perPage();
        int n = this.pageCount(p);
        if (n <= 0) {
            return;
        }
        double a = (double)(index - this.pageStart(p)) * (Math.PI * 2 / (double)n);
        this.selX = (float)Math.sin(a) * 0.72f;
        this.selY = (float)(-Math.cos(a)) * 0.72f;
    }

    private void selectFromSelector() {
        float len = (float)Math.sqrt(this.selX * this.selX + this.selY * this.selY);
        int was = this.selected;
        int n = this.pageCount(this.page);
        if (len < 0.34f || n <= 0) {
            this.selected = -1;
        } else {
            double center;
            double off;
            double a = Math.atan2(this.selX, -this.selY);
            if (a < 0.0) {
                a += Math.PI * 2;
            }
            double step = Math.PI * 2 / (double)n;
            int i = (int)Math.floor((a + step / 2.0) / step) % n;
            if (was >= this.pageStart(this.page) && was < this.pageStart(this.page) + n && was != this.pageStart(this.page) + i && (off = Math.abs(((a - (center = (double)(was - this.pageStart(this.page)) * step)) % (Math.PI * 2) + Math.PI * 3) % (Math.PI * 2) - Math.PI)) < step / 2.0 + Math.toRadians(3.0)) {
                i = was - this.pageStart(this.page);
            }
            this.selected = this.pageStart(this.page) + i;
        }
        if (this.selected != was) {
            this.tickSound();
        }
    }

    private void tickSound() {
        int n = Math.max(1, this.size());
        ModSounds.sliderTick(this.selected < 0 ? 0.0 : (double)this.selected / (double)n);
        this.content.lit(this.selected);
    }

    boolean turn(float yaw, float pitch) {
        if (this.state != State.OPEN || this.inMenu || !this.s.freezeCamera.get()) {
            return false;
        }
        Minecraft mc = Minecraft.func_71410_x();
        float invert = mc.field_71474_y.field_74338_d ? -1.0f : 1.0f;
        this.moveSelector(yaw * 0.005882353f, -pitch * invert * 0.005882353f);
        return true;
    }

    void moveSelector(float dx, float dy) {
        this.selX += dx;
        this.selY += dy;
        float len = (float)Math.sqrt(this.selX * this.selX + this.selY * this.selY);
        if (len > 1.0f) {
            this.selX /= len;
            this.selY /= len;
        }
        this.selectFromSelector();
    }

    void pointSelector(float x, float y) {
        float len = (float)Math.sqrt(x * x + y * y);
        if (len > 1.0f) {
            x /= len;
            y /= len;
        }
        if (x != this.selX || y != this.selY) {
            this.selX = x;
            this.selY = y;
            this.selectFromSelector();
        }
    }

    void scroll(int dir) {
        int n = this.size();
        if (n == 0) {
            return;
        }
        int next = this.selected < 0 ? (dir > 0 ? this.pageStart(this.page) : this.pageStart(this.page) + Math.max(0, this.pageCount(this.page) - 1)) : ((this.selected + dir) % n + n) % n;
        this.selected = next;
        int p = next / this.perPage();
        if (p != this.page) {
            this.renderer.pageTurn(this.page, p, dir);
            this.page = p;
        }
        this.pointAt(next);
        this.tickSound();
    }

    boolean mouse(int button, boolean down, int wheel) {
        if (this.state != State.OPEN || this.inMenu) {
            return false;
        }
        if (wheel != 0) {
            this.scroll(wheel < 0 ? 1 : -1);
            return true;
        }
        if (button < 0 || !down) {
            return false;
        }
        if (button == 0) {
            this.pickOrCancel();
        } else if (button == 1) {
            this.cancel(true);
        }
        return true;
    }

    void keyInput() {
        if (this.escUsed) {
            this.escUsed = false;
            Minecraft.func_71410_x().func_147118_V().func_147687_e();
        }
        if (this.state != State.OPEN || this.inMenu) {
            return;
        }
        for (KeyBinding kb : Minecraft.func_71410_x().field_71474_y.field_151456_ac) {
            while (kb.func_151468_f()) {
            }
        }
    }

    boolean screenOpening(GuiScreen screen) {
        if (this.state == State.PENDING) {
            this.state = State.CLOSED;
            return false;
        }
        if (this.state != State.OPEN || this.inMenu || screen == null) {
            return false;
        }
        boolean esc = screen instanceof GuiIngameMenu || Keyboard.getEventKey() == 1 && Keyboard.getEventKeyState();
        this.cancel(true);
        if (esc) {
            this.escUsed = true;
            return true;
        }
        return false;
    }

    String describe() {
        return (Object)((Object)this.state) + (this.inMenu ? " (menu)" : "") + ", lit " + this.selected + ", page " + this.page + "/" + this.pages();
    }

    static void logForTest(String line) {
        FuriahsVisuals.LOG.info("[Wheel] {}", new Object[]{line});
    }

    static enum State {
        CLOSED,
        PENDING,
        OPEN,
        CLOSING;

    }
}

