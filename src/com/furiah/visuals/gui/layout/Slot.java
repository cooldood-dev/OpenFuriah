/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.layout;

public enum Slot {
    MAIN("Main"),
    COLORS("Colors"),
    SIZE("Size & strength"),
    MOTION("Motion"),
    WHEN("When it shows"),
    OPTIONS("Style options"),
    FEATURE(null),
    EXTRAS("Extras"),
    ADVANCED("Advanced");

    final String title;

    private Slot(String title) {
        this.title = title;
    }
}

