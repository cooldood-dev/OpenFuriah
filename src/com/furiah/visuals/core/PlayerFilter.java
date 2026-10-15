/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.scoreboard.ScorePlayerTeam
 *  net.minecraft.scoreboard.Team
 *  net.minecraft.util.EnumChatFormatting
 */
package com.furiah.visuals.core;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.EnumChatFormatting;

public final class PlayerFilter {
    private static final String COLOR_CODES = "0123456789abcdef";
    private static final int[] PALETTE = new int[]{0, 170, 43520, 43690, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA, 0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};

    private PlayerFilter() {
    }

    public static boolean isNpc(EntityPlayer p) {
        UUID id = p.func_110124_au();
        return id != null && id.version() == 2;
    }

    public static boolean isTeammate(Minecraft mc, EntityPlayer other) {
        if (mc.field_71439_g == null) {
            return false;
        }
        if (mc.field_71439_g.func_142014_c((EntityLivingBase)other)) {
            return true;
        }
        char mine = PlayerFilter.nameColor((EntityPlayer)mc.field_71439_g);
        return mine != '\u0000' && mine == PlayerFilter.nameColor(other);
    }

    public static int teamColor(EntityPlayer p) {
        Team t = p.func_96124_cp();
        if (!(t instanceof ScorePlayerTeam)) {
            return 0;
        }
        ScorePlayerTeam team = (ScorePlayerTeam)t;
        EnumChatFormatting format = team.func_178775_l();
        if (format != null && format.func_96302_c() && format.func_175746_b() >= 0 && format.func_175746_b() < PALETTE.length) {
            return 0xFF000000 | PALETTE[format.func_175746_b()];
        }
        String prefix = team.func_96668_e();
        int color = 0;
        int i = 0;
        while (prefix != null && i + 1 < prefix.length()) {
            if (prefix.charAt(i) == '\u00a7') {
                char code = Character.toLowerCase(prefix.charAt(i + 1));
                if (COLOR_CODES.indexOf(code) >= 0) {
                    color = code;
                } else if (code == 'r') {
                    color = 0;
                }
            }
            ++i;
        }
        return color == 0 ? 0 : 0xFF000000 | PALETTE[COLOR_CODES.indexOf(color)];
    }

    private static char nameColor(EntityPlayer p) {
        String formatted = p.func_145748_c_().func_150254_d();
        int nameStart = formatted.indexOf(p.func_70005_c_());
        int limit = nameStart < 0 ? formatted.length() : nameStart;
        char color = '\u0000';
        int i = 0;
        while (i + 1 < limit) {
            if (formatted.charAt(i) == '\u00a7') {
                char code = Character.toLowerCase(formatted.charAt(i + 1));
                if (COLOR_CODES.indexOf(code) >= 0) {
                    color = code;
                } else if (code == 'r') {
                    color = '\u0000';
                }
            }
            ++i;
        }
        return color;
    }
}

