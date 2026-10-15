/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.sound;

import com.furiah.visuals.setting.Displayable;
import java.util.Locale;

public enum SoundTheme implements Displayable
{
    SOFT("Soft", "Warm, rounded plops and chimes"),
    GLASS("Glass", "Bright crystal pings and bells"),
    MINIMAL("Minimal", "Tiny dry clicks"),
    CREAMY("Creamy", "Deep, soft keystrokes, like creamy mechanical switches");

    private final String displayName;
    private final String description;

    private SoundTheme(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    @Override
    public String displayName() {
        return this.displayName;
    }

    @Override
    public String description() {
        return this.description;
    }

    public String dir() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}

