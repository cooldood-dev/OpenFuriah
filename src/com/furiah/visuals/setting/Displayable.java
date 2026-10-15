/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.setting;

public interface Displayable {
    public String displayName();

    public String description();

    default public String tag() {
        return null;
    }

    default public String[] keywords() {
        return null;
    }

    default public boolean isNew() {
        return false;
    }
}

