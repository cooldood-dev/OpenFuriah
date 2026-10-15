/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.network.NetHandlerPlayClient
 *  net.minecraft.client.network.NetworkPlayerInfo
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraft.scoreboard.IScoreObjectiveCriteria
 *  net.minecraft.scoreboard.ScoreObjective
 *  net.minecraft.scoreboard.ScorePlayerTeam
 *  net.minecraft.scoreboard.Scoreboard
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.IChatComponent
 *  net.minecraft.world.WorldSettings$GameType
 *  net.minecraftforge.fml.relauncher.ReflectionHelper
 */
package com.furiah.visuals.core;

import com.mojang.authlib.GameProfile;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.WorldSettings;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

final class UiTabTest {
    private static final String[] NAMES = new String[]{"PixelFox", "NetherNova", "MossyMoth", "AuroraSky", "CopperCreeper", "StoneSkipper", "BlockBuilder", "LanternLynx", "DustyDrifter", "QuartzQuill", "EmberElk", "TidalTern"};
    private static final List<UUID> ADDED = new ArrayList<UUID>();

    private UiTabTest() {
    }

    private static Map<UUID, NetworkPlayerInfo> map() {
        NetHandlerPlayClient h = Minecraft.func_71410_x().func_147114_u();
        return (Map)ReflectionHelper.getPrivateValue(NetHandlerPlayClient.class, (Object)h, (String[])new String[]{"playerInfoMap", "field_147310_i"});
    }

    private static void call(NetworkPlayerInfo info, String[] names, Class<?> type, Object value) {
        try {
            Method m = ReflectionHelper.findMethod(NetworkPlayerInfo.class, (Object)info, (String[])names, (Class[])new Class[]{type});
            m.invoke(info, value);
        }
        catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    static void add(int total) {
        Map<UUID, NetworkPlayerInfo> map = UiTabTest.map();
        Scoreboard sb = Minecraft.func_71410_x().field_71441_e.func_96441_U();
        String[] teams = new String[]{"fvRed", "fvBlue", "fvGreen", "fvYellow"};
        String[] prefixes = new String[]{"\u00a7c[RED] \u00a7f", "\u00a79[BLUE] \u00a7f", "\u00a7a[GREEN] \u00a7f", "\u00a7e[YELLOW] \u00a7f"};
        for (int t = 0; t < teams.length; ++t) {
            ScorePlayerTeam team = sb.func_96508_e(teams[t]);
            if (team == null) {
                team = sb.func_96527_f(teams[t]);
            }
            team.func_96666_b(prefixes[t]);
        }
        int i = map.size();
        while (map.size() < total) {
            String name = i < NAMES.length ? NAMES[i] : "Player" + i;
            UUID id = UUID.nameUUIDFromBytes(("fvtab:" + name).getBytes(StandardCharsets.UTF_8));
            NetworkPlayerInfo info = new NetworkPlayerInfo(new GameProfile(id, name));
            UiTabTest.call(info, new String[]{"setResponseTime", "func_178838_a"}, Integer.TYPE, 15 + i * 53 % 420);
            UiTabTest.call(info, new String[]{"setGameType", "func_178839_a"}, WorldSettings.GameType.class, i == 8 ? WorldSettings.GameType.SPECTATOR : WorldSettings.GameType.SURVIVAL);
            map.put(id, info);
            ADDED.add(id);
            if (i < 8) {
                sb.func_151392_a(name, teams[i % teams.length]);
            }
            ++i;
        }
    }

    static void join() {
        UiTabTest.add(UiTabTest.map().size() + 1);
    }

    static void leave() {
        if (!ADDED.isEmpty()) {
            UiTabTest.map().remove(ADDED.remove(ADDED.size() - 1));
        }
    }

    static void scores() {
        Scoreboard sb = Minecraft.func_71410_x().field_71441_e.func_96441_U();
        ScoreObjective o = sb.func_96518_b("fvtablist");
        if (o == null) {
            o = sb.func_96535_a("fvtablist", IScoreObjectiveCriteria.field_96641_b);
        }
        int k = 3;
        for (NetworkPlayerInfo info : UiTabTest.map().values()) {
            sb.func_96529_a(info.func_178845_a().getName(), o).func_96647_c(k);
            k = (k * 7 + 5) % 40;
        }
        sb.func_96530_a(0, o);
    }

    static void header() {
        Minecraft.func_71410_x().field_71456_v.func_175181_h().func_175244_b((IChatComponent)new ChatComponentText("\u00a7b\u00a7lFURIAH NETWORK\n\u00a77play.example.net \u00a78\u00b7 \u00a7aLobby 3"));
        Minecraft.func_71410_x().field_71456_v.func_175181_h().func_175248_a((IChatComponent)new ChatComponentText("\u00a77Ranks and more at \u00a7bstore.example.net"));
    }

    static void hold(boolean down) {
        Minecraft mc = Minecraft.func_71410_x();
        KeyBinding.func_74510_a((int)mc.field_71474_y.field_74321_H.func_151463_i(), (boolean)down);
    }

    static void clear() {
        Map<UUID, NetworkPlayerInfo> map = UiTabTest.map();
        for (UUID id : ADDED) {
            map.remove(id);
        }
        ADDED.clear();
        Scoreboard sb = Minecraft.func_71410_x().field_71441_e.func_96441_U();
        ScoreObjective o = sb.func_96518_b("fvtablist");
        if (o != null) {
            sb.func_96519_k(o);
        }
        Minecraft.func_71410_x().field_71456_v.func_175181_h().func_181030_a();
        UiTabTest.hold(false);
    }
}

