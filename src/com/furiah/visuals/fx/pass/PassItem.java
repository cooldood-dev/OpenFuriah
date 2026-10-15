/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.fx.pass;

import com.furiah.visuals.fx.pass.FxPass;

public interface PassItem {
    public int passes();

    public void drawPass(FxPass var1);

    public double passDistanceSq();

    default public void passFailed() {
    }
}

