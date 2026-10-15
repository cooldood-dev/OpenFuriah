/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 */
package com.furiah.visuals.module.landing;

import com.furiah.visuals.render.PoseSnapshot;
import net.minecraft.entity.player.EntityPlayer;

public final class LandingContext {
    public boolean jump;
    public float strength = 1.0f;
    public EntityPlayer player;
    public int playerId = -1;
    public boolean self;
    public double x;
    public double y;
    public double z;
    public float fallHeight;
    public float fallScale = 1.0f;
    public float yaw;
    public final PoseSnapshot pose = new PoseSnapshot();
    public int blockColor = -7697782;
}

