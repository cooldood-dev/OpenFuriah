/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui;

import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;

public final class Density {
    private static ModeSetting<Mode> setting;

    private Density() {
    }

    public static void attach(ModeSetting<Mode> s) {
        setting = s;
    }

    public static Mode get() {
        return setting == null ? Mode.COMPACT : setting.get();
    }

    public static boolean compact() {
        return Density.get() != Mode.COMFORTABLE;
    }

    public static boolean dense() {
        return Density.get() == Mode.DENSE;
    }

    public static float text() {
        switch (Density.get()) {
            case COMPACT: {
                return 8.8f;
            }
            case DENSE: {
                return 8.0f;
            }
        }
        return 10.0f;
    }

    public static float small() {
        switch (Density.get()) {
            case COMPACT: {
                return 7.8f;
            }
            case DENSE: {
                return 7.2f;
            }
        }
        return 8.5f;
    }

    public static float row() {
        switch (Density.get()) {
            case COMPACT: {
                return 16.0f;
            }
            case DENSE: {
                return 14.0f;
            }
        }
        return 26.0f;
    }

    public static float control() {
        switch (Density.get()) {
            case COMPACT: {
                return 12.5f;
            }
            case DENSE: {
                return 11.5f;
            }
        }
        return 20.0f;
    }

    public static float header() {
        switch (Density.get()) {
            case COMPACT: {
                return 15.0f;
            }
            case DENSE: {
                return 13.5f;
            }
        }
        return 26.0f;
    }

    public static float headerText() {
        switch (Density.get()) {
            case COMPACT: {
                return 7.3f;
            }
            case DENSE: {
                return 6.8f;
            }
        }
        return 8.2f;
    }

    public static float gap() {
        switch (Density.get()) {
            case COMPACT: {
                return 1.0f;
            }
            case DENSE: {
                return 1.0f;
            }
        }
        return 0.0f;
    }

    public static float cardScale() {
        switch (Density.get()) {
            case COMPACT: {
                return 0.6f;
            }
            case DENSE: {
                return 0.46f;
            }
        }
        return 1.0f;
    }

    public static float textCardH(float comfortable) {
        switch (Density.get()) {
            case COMPACT: {
                return Math.round(comfortable * 0.72f);
            }
            case DENSE: {
                return 17.0f;
            }
        }
        return comfortable;
    }

    public static int togglesPerRow(float width) {
        switch (Density.get()) {
            case COMPACT: {
                return width >= 230.0f ? 2 : 1;
            }
            case DENSE: {
                return width >= 420.0f ? 3 : (width >= 210.0f ? 2 : 1);
            }
        }
        return 1;
    }

    public static enum Mode implements Displayable
    {
        COMFORTABLE("Comfortable", "Roomy rows with the full controls: the original look"),
        COMPACT("Compact", "Thin rows, two toggles to a row: 15 to 20 settings on one screen"),
        DENSE("Dense", "Tighter still, three toggles to a row on a wide panel");

        private final String displayName;
        private final String description;

        private Mode(String displayName, String description) {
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
    }
}

