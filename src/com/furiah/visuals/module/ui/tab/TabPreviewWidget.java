/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.resources.DefaultPlayerSkin
 */
package com.furiah.visuals.module.ui.tab;

import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.module.misc.skins.SkinHooks;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.module.ui.tab.TabElement;
import com.furiah.visuals.module.ui.tab.TabRenderer;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.DefaultPlayerSkin;

final class TabPreviewWidget
extends RowWidget {
    private static final float BOX_H = 190.0f;
    private static final String[] TESTS = new String[]{"Open / Close", "Join", "Leave", "Pings", "Scores", "Crowd"};
    private static final String[][] SAMPLE = new String[][]{{"\u00a7c[RED] \u00a7fPixelFox", "23"}, {"\u00a7c[RED] \u00a7fNetherNova", "61"}, {"\u00a7c[RED] \u00a7fMossyMoth", "140"}, {"\u00a79[BLUE] \u00a7fAuroraSky", "95"}, {"\u00a79[BLUE] \u00a7fCopperCreeper", "210"}, {"\u00a79[BLUE] \u00a7fStoneSkipper", "480"}, {"\u00a7a[GREEN] \u00a7fBlockBuilder", "75"}, {"\u00a7e[YELLOW] \u00a7fLanternLynx", "160"}, {"\u00a77DustyDrifter", "300", "spectator"}};
    private final TabElement element;
    private final TabRenderer renderer = new TabRenderer();
    private final HudLook look = new HudLook();
    private final Pill[] pills = new Pill[TESTS.length];
    private final List<TabRenderer.Entry> players = new ArrayList<TabRenderer.Entry>();
    private final Random random = new Random(11L);
    private boolean open = true;
    private boolean crowd;
    private boolean scores;
    private int joined;
    private float testsH = 20.0f;

    TabPreviewWidget(TabElement element) {
        this.element = element;
        for (int i = 0; i < this.pills.length; ++i) {
            this.pills[i] = new Pill();
        }
        this.build();
        element.lastPreview = this;
    }

    private static TabRenderer.Entry player(String name, int ping) {
        String plain = name.replaceAll("\u00a7.", "").replace("[RED] ", "").replace("[BLUE] ", "").replace("[GREEN] ", "").replace("[YELLOW] ", "");
        UUID id = UUID.nameUUIDFromBytes(plain.getBytes(StandardCharsets.UTF_8));
        TabRenderer.Entry e = new TabRenderer.Entry(id.toString());
        e.name = name;
        e.ping = ping;
        e.skin = DefaultPlayerSkin.func_177334_a((UUID)id);
        e.score = 3 + Math.abs(plain.hashCode()) % 20;
        return e;
    }

    private void build() {
        this.players.clear();
        for (String[] s : SAMPLE) {
            TabRenderer.Entry e = TabPreviewWidget.player(s[0], Integer.parseInt(s[1]));
            e.spectator = s.length > 2;
            this.players.add(e);
        }
        Minecraft mc = Minecraft.func_71410_x();
        String me = mc.field_71439_g != null ? mc.field_71439_g.func_70005_c_() : mc.func_110432_I().func_111285_a();
        TabRenderer.Entry you = TabPreviewWidget.player("\u00a7a[GREEN] \u00a7f" + me, 31);
        you.me = true;
        you.skin = SkinHooks.ownSkin();
        this.players.add(you);
        if (this.crowd) {
            for (int i = this.players.size(); i < 80; ++i) {
                this.players.add(TabPreviewWidget.player("\u00a77Player" + (i < 10 ? "0" : "") + i, 20 + this.random.nextInt(400)));
            }
        }
        this.sort();
    }

    private void sort() {
        Collections.sort(this.players, new Comparator<TabRenderer.Entry>(){

            @Override
            public int compare(TabRenderer.Entry a, TabRenderer.Entry b) {
                if (a.spectator != b.spectator) {
                    return a.spectator ? 1 : -1;
                }
                return a.name.replaceAll("\u00a7.", "").compareTo(b.name.replaceAll("\u00a7.", ""));
            }
        });
    }

    private TabRenderer.Frame frame() {
        TabRenderer.Frame f = new TabRenderer.Frame();
        for (TabRenderer.Entry e : this.players) {
            TabRenderer.Entry c = new TabRenderer.Entry(e.key);
            c.name = e.name;
            c.ping = e.ping;
            c.skin = e.skin;
            c.score = e.score;
            c.spectator = e.spectator;
            c.me = e.me;
            f.entries.add(c);
        }
        f.heads = this.element.heads.get() != TabElement.Heads.OFF;
        f.scores = this.scores ? 1 : 0;
        f.header = Arrays.asList("\u00a7b\u00a7lFURIAH NETWORK", "\u00a77play.example.net \u00a78\u00b7 \u00a7aLobby 3");
        f.footer = Arrays.asList("\u00a77Ranks and more at \u00a7bstore.example.net");
        return f;
    }

    @Override
    public float height() {
        return 196.0f + this.testsH + 2.0f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void render(float mx, float my, float dt, int accent) {
        float sf;
        float bx = this.x;
        float by = this.y;
        float bw = this.w;
        float bh = 190.0f;
        Ui.gradientV(bx, by, bw, bh, 8.0f, -9463592, -11568586);
        float menuPx = Ui.px;
        float unitPx = sf = (float)new ScaledResolution(Minecraft.func_71410_x()).func_78325_e();
        float fit = 1.0f;
        if (this.renderer.lastH > 0.0f && this.renderer.lastW > 0.0f) {
            fit = Math.min(1.0f, Math.min((bh - 14.0f) * menuPx / ((this.renderer.lastH + 12.0f) * unitPx), (bw - 10.0f) * menuPx / (this.renderer.lastW * unitPx)));
        }
        float u = (unitPx *= fit) / menuPx;
        Ui.pushScissor(bx, by, bw, bh);
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b((float)bx, (float)(by + 4.0f), (float)0.0f);
        GlStateManager.func_179152_a((float)u, (float)u, (float)1.0f);
        Ui.px = unitPx;
        try {
            HudLook l = this.element.updateLook(this.look, unitPx, dt);
            l.glass = false;
            float speed = this.element.speed();
            this.renderer.update(this.open ? this.frame() : null, dt, speed);
            this.renderer.draw(this.element.style(l), l, bw / u, Ui.alpha(), dt, speed);
        }
        finally {
            Ui.px = menuPx;
            GlStateManager.func_179121_F();
            Ui.popScissor();
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
            GlStateManager.func_179118_c();
            GlStateManager.func_179098_w();
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        }
        if (fit < 0.99f) {
            String label = Math.round(fit * 100.0f) + "% of its size";
            float lw = Ui.width(label, 7.6f) + 12.0f;
            Ui.roundRect(bx + 5.0f, by + bh - 18.0f, lw, 13.0f, 6.5f, -1946157056);
            Ui.textMiddle(label, bx + 11.0f, by + bh - 11.5f, 7.6f, -251658241, false);
        }
        float tx = this.x;
        float ty = this.y + 190.0f + 6.0f;
        for (int i = 0; i < TESTS.length; ++i) {
            float tw = Ui.width(TESTS[i], 8.8f) + 20.0f;
            if (tx > this.x && tx + tw > this.x + this.w) {
                tx = this.x;
                ty += 25.0f;
            }
            this.pills[i].layout(tx, ty, TESTS[i]);
            boolean on = i == 0 && this.open || i == 4 && this.scores || i == 5 && this.crowd;
            this.pills[i].draw(TESTS[i], mx, my, dt, accent, on, true);
            tx += tw + 5.0f;
        }
        this.testsH = ty - (this.y + 190.0f + 6.0f) + 20.0f;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        for (int i = 0; i < TESTS.length; ++i) {
            if (!this.pills[i].contains(mx, my)) continue;
            this.test(i);
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        return true;
    }

    void test(int i) {
        block0 : switch (i) {
            case 0: {
                this.open = !this.open;
                break;
            }
            case 1: {
                String[] names = new String[]{"FreshFern", "QuartzQuill", "EmberElk", "TidalTern"};
                TabRenderer.Entry e = TabPreviewWidget.player("\u00a7d[PINK] \u00a7f" + names[this.joined % names.length] + (this.joined >= names.length ? Integer.toString(this.joined) : ""), 40 + this.random.nextInt(100));
                this.players.add(e);
                ++this.joined;
                this.sort();
                break;
            }
            case 2: {
                for (int k = this.players.size() - 1; k >= 0; --k) {
                    if (this.players.get((int)k).me || this.players.get((int)k).spectator) continue;
                    this.players.remove(k);
                    break block0;
                }
                break;
            }
            case 3: {
                for (TabRenderer.Entry e : this.players) {
                    e.ping = Math.max(1, e.ping + this.random.nextInt(161) - 80);
                }
                break;
            }
            case 4: {
                if (this.scores) {
                    for (TabRenderer.Entry e : this.players) {
                        e.score += this.random.nextInt(4);
                    }
                }
                this.scores = true;
                break;
            }
            case 5: {
                this.crowd = !this.crowd;
                this.build();
                break;
            }
        }
    }

    @Override
    public String tooltip(float mx, float my) {
        for (int i = 0; i < TESTS.length; ++i) {
            if (!this.pills[i].contains(mx, my)) continue;
            switch (i) {
                case 0: {
                    return "Opens or closes the list (as holding and letting go of Tab)";
                }
                case 1: {
                    return "A player joins: the row slides in, the others make room";
                }
                case 2: {
                    return "A player leaves: the row slides out";
                }
                case 3: {
                    return "Everyone's ping changes";
                }
                case 4: {
                    return "Shows the scores column, then changes the scores";
                }
            }
            return "80 players (the most vanilla shows), in four columns";
        }
        return null;
    }
}

