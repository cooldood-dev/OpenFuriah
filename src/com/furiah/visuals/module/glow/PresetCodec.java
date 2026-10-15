/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.glow;

import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

final class PresetCodec {
    static final String PREFIX = "FVG1-";
    private static final int VERSION = 1;

    private PresetCodec() {
    }

    static int stepOf(Setting s) {
        if (s instanceof SliderSetting) {
            SliderSetting slider = (SliderSetting)s;
            return (int)Math.round((slider.get() - slider.getMin()) / slider.getStep());
        }
        if (s instanceof ModeSetting) {
            return ((ModeSetting)s).getIndex();
        }
        if (s instanceof BooleanSetting) {
            return ((BooleanSetting)s).get() ? 1 : 0;
        }
        throw new IllegalArgumentException("not a preset setting: " + s.getId());
    }

    static int defaultStepOf(Setting s) {
        if (s instanceof SliderSetting) {
            SliderSetting slider = (SliderSetting)s;
            return (int)Math.round((slider.getDefault() - slider.getMin()) / slider.getStep());
        }
        if (s instanceof ModeSetting) {
            return ((Enum)((ModeSetting)s).getDefault()).ordinal();
        }
        return ((BooleanSetting)s).getDefault() ? 1 : 0;
    }

    static double valueOf(Setting s, int step) {
        if (s instanceof SliderSetting) {
            SliderSetting slider = (SliderSetting)s;
            return Math.max(slider.getMin(), Math.min(slider.getMax(), slider.getMin() + (double)step * slider.getStep()));
        }
        if (s instanceof ModeSetting) {
            return Math.max(0, Math.min(((ModeSetting)s).getValues().length - 1, step));
        }
        return step != 0 ? 1.0 : 0.0;
    }

    static void apply(Setting s, int step) {
        if (s instanceof SliderSetting) {
            ((SliderSetting)s).set(PresetCodec.valueOf(s, step));
        } else if (s instanceof ModeSetting) {
            ((ModeSetting)s).setIndex((int)PresetCodec.valueOf(s, step));
        } else if (s instanceof BooleanSetting) {
            ((BooleanSetting)s).set(step != 0);
        }
    }

    static String encode(Preset p) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(1);
        out.write(p.steps.length);
        for (int step : p.steps) {
            out.write(Math.max(0, Math.min(255, step)));
        }
        out.write(p.hasColor ? 1 : 0);
        if (p.hasColor) {
            out.write(PresetCodec.modeCode(p.mode));
            PresetCodec.rgb(out, p.colorA);
            PresetCodec.rgb(out, p.colorB);
            out.write(p.direction);
        }
        byte[] name = p.name.getBytes(StandardCharsets.UTF_8);
        int len = Math.min(40, name.length);
        out.write(len);
        out.write(name, 0, len);
        byte[] body = out.toByteArray();
        out.write(PresetCodec.checksum(body, body.length));
        return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(out.toByteArray());
    }

    static Preset decode(String text) {
        byte[] b;
        if (text == null) {
            return null;
        }
        String t = text.replaceAll("\\s+", "");
        if (!t.startsWith(PREFIX)) {
            return null;
        }
        try {
            b = Base64.getUrlDecoder().decode(t.substring(PREFIX.length()));
        }
        catch (IllegalArgumentException e) {
            return null;
        }
        try {
            int len;
            int flags;
            if (b.length < 5 || (b[b.length - 1] & 0xFF) != PresetCodec.checksum(b, b.length - 1) || (b[0] & 0xFF) != 1) {
                return null;
            }
            Preset p = new Preset();
            int i = 1;
            int n = b[i++] & 0xFF;
            p.steps = new int[n];
            for (int k = 0; k < n; ++k) {
                p.steps[k] = b[i++] & 0xFF;
            }
            if (((flags = b[i++] & 0xFF) & 1) != 0) {
                p.hasColor = true;
                p.mode = PresetCodec.mode(b[i++] & 0xFF);
                p.colorA = 0xFF000000 | (b[i] & 0xFF) << 16 | (b[i + 1] & 0xFF) << 8 | b[i + 2] & 0xFF;
                p.colorB = 0xFF000000 | (b[i += 3] & 0xFF) << 16 | (b[i + 1] & 0xFF) << 8 | b[i + 2] & 0xFF;
                i += 3;
                p.direction = b[i++] & 0xFF;
            }
            if (i + (len = b[i++] & 0xFF) != b.length - 1) {
                return null;
            }
            p.name = new String(b, i, len, StandardCharsets.UTF_8).trim();
            return p;
        }
        catch (ArrayIndexOutOfBoundsException e) {
            return null;
        }
    }

    private static void rgb(ByteArrayOutputStream out, int c) {
        out.write(c >> 16 & 0xFF);
        out.write(c >> 8 & 0xFF);
        out.write(c & 0xFF);
    }

    private static int checksum(byte[] b, int n) {
        int sum = 0;
        for (int i = 0; i < n; ++i) {
            sum += (b[i] & 0xFF) * (i + 1);
        }
        return sum & 0xFF;
    }

    private static int modeCode(ColorSetting.Mode mode) {
        switch (mode) {
            case GRADIENT: {
                return 1;
            }
            case CHROMA: {
                return 2;
            }
            case GLOBAL: {
                return 3;
            }
        }
        return 0;
    }

    private static ColorSetting.Mode mode(int code) {
        switch (code) {
            case 1: {
                return ColorSetting.Mode.GRADIENT;
            }
            case 2: {
                return ColorSetting.Mode.CHROMA;
            }
            case 3: {
                return ColorSetting.Mode.GLOBAL;
            }
        }
        return ColorSetting.Mode.STATIC;
    }

    static final class Preset {
        String name = "";
        int[] steps = new int[0];
        boolean hasColor;
        ColorSetting.Mode mode = ColorSetting.Mode.STATIC;
        int colorA = -1;
        int colorB = -1;
        int direction;

        Preset() {
        }
    }
}

