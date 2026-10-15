/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.setting;

import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.ArrayList;

public final class SettingProbe {
    private static final int MAX_CHOICES = 16;

    private SettingProbe() {
    }

    public static Object[] trials(Setting s) {
        if (s instanceof HasWidget) {
            return null;
        }
        if (s instanceof BooleanSetting) {
            return new Object[]{!((BooleanSetting)s).get()};
        }
        if (s instanceof ModeSetting) {
            ModeSetting m = (ModeSetting)s;
            if (m.getStyle() == ModeSetting.Style.CARDS || m.getValues().length > 16) {
                return null;
            }
            ArrayList<Enum> out = new ArrayList<Enum>();
            for (Enum v : m.getValues()) {
                if (v == m.get()) continue;
                out.add(v);
            }
            return out.toArray();
        }
        if (s instanceof SliderSetting) {
            SliderSetting sl = (SliderSetting)s;
            ArrayList<Double> out = new ArrayList<Double>();
            if (sl.get() != sl.getMin()) {
                out.add(sl.getMin());
            }
            if (sl.get() != sl.getMax()) {
                out.add(sl.getMax());
            }
            return out.toArray();
        }
        if (s instanceof ColorSetting) {
            ColorSetting c = (ColorSetting)s;
            ArrayList<ColorSetting.Mode> out = new ArrayList<ColorSetting.Mode>();
            for (ColorSetting.Mode mode : ColorSetting.Mode.values()) {
                if (mode == c.getMode() || mode == ColorSetting.Mode.GLOBAL && !c.allowsGlobal()) continue;
                out.add(mode);
            }
            return out.toArray();
        }
        return null;
    }

    public static Object current(Setting s) {
        if (s instanceof BooleanSetting) {
            return ((BooleanSetting)s).get();
        }
        if (s instanceof ModeSetting) {
            return ((ModeSetting)s).get();
        }
        if (s instanceof SliderSetting) {
            return ((SliderSetting)s).get();
        }
        if (s instanceof ColorSetting) {
            return ((ColorSetting)s).getMode();
        }
        return null;
    }

    public static void set(Setting s, Object value) {
        if (s instanceof BooleanSetting) {
            ((BooleanSetting)s).setQuietly((Boolean)value);
        } else if (s instanceof ModeSetting) {
            ((ModeSetting)s).setQuietly(value);
        } else if (s instanceof SliderSetting) {
            ((SliderSetting)s).setQuietly((Double)value);
        } else if (s instanceof ColorSetting) {
            ((ColorSetting)s).setModeQuietly((ColorSetting.Mode)value);
        }
    }
}

