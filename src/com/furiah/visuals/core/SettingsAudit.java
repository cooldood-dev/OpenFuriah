/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SettingStyle;
import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.LinkedHashMap;

final class SettingsAudit {
    private SettingsAudit() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static String write(File out) throws IOException {
        StringBuilder sb = new StringBuilder("section\tindex\tid\ttype\tname\tgroup\tstyle\tflags\tchoices\tdescription\n");
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<String, Integer>();
        int total = 0;
        for (Module m : FuriahsVisuals.instance.getModules().getModules()) {
            int i = 0;
            for (Setting s : m.getSettings()) {
                SettingStyle owner = s.getOwner();
                StringBuilder flags = new StringBuilder();
                if (s == m.getEnabledSetting()) {
                    flags.append("enabled ");
                }
                if (!s.showInMenu()) {
                    flags.append("hidden ");
                }
                if (!s.isSaved()) {
                    flags.append("unsaved ");
                }
                if (s.hasCondition()) {
                    flags.append("conditional ");
                }
                if (s.isPersonal()) {
                    flags.append("personal ");
                }
                String choices = "";
                if (s instanceof ModeSetting) {
                    StringBuilder c = new StringBuilder();
                    for (Enum o : ((ModeSetting)s).getValues()) {
                        if (c.length() > 0) {
                            c.append(", ");
                        }
                        c.append(o);
                    }
                    choices = c.toString();
                }
                sb.append(m.getId()).append('\t').append(i).append('\t').append(s.getId()).append('\t').append(s.getClass().getSimpleName()).append('\t').append(SettingsAudit.clean(s.getName())).append('\t').append(SettingsAudit.clean(s.getGroup())).append('\t').append(owner == null ? "" : SettingsAudit.clean(owner.styleName())).append('\t').append(flags.toString().trim()).append('\t').append(SettingsAudit.clean(choices)).append('\t').append(SettingsAudit.clean(s.getDescription())).append('\n');
                ++i;
            }
            counts.put(m.getId(), i);
            total += i;
        }
        try (OutputStreamWriter w = new OutputStreamWriter(Files.newOutputStream(out.toPath(), new OpenOption[0]), StandardCharsets.UTF_8);){
            w.write(sb.toString());
        }
        return counts + ", " + total + " in all";
    }

    private static String clean(String s) {
        return s == null ? "" : s.replace('\t', ' ').replace('\n', ' ');
    }
}

