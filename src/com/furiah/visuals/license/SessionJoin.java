/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.exceptions.AuthenticationException
 *  com.mojang.authlib.exceptions.AuthenticationUnavailableException
 *  com.mojang.authlib.exceptions.InvalidCredentialsException
 *  net.minecraft.client.Minecraft
 *  net.minecraft.util.Session
 */
package com.furiah.visuals.license;

import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Session;

public interface SessionJoin {
    public static final SessionJoin GAME = new SessionJoin(){

        @Override
        public Result join(String serverId) {
            Minecraft mc = Minecraft.func_71410_x();
            Session session = mc.func_110432_I();
            if (session == null || session.func_148256_e() == null || session.func_148256_e().getId() == null) {
                return Result.CANT;
            }
            try {
                mc.func_152347_ac().joinServer(session.func_148256_e(), session.func_148254_d(), serverId);
                return Result.OK;
            }
            catch (AuthenticationUnavailableException e) {
                return Result.UNAVAILABLE;
            }
            catch (InvalidCredentialsException e) {
                return Result.CANT;
            }
            catch (AuthenticationException e) {
                return Result.CANT;
            }
            catch (RuntimeException e) {
                return Result.UNAVAILABLE;
            }
        }
    };

    public Result join(String var1);

    public static enum Result {
        OK,
        CANT,
        UNAVAILABLE;

    }
}

