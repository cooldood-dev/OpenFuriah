/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.kill;

import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.kill.KillPatternWidget;
import com.furiah.visuals.setting.HasWidget;
import com.furiah.visuals.setting.StringListSetting;

final class KillPatternSetting
extends StringListSetting
implements HasWidget {
    static final int MAX_LENGTH = 120;

    KillPatternSetting(String id, String name, String description, String ... defaults) {
        super(id, name, description, defaults);
    }

    @Override
    public boolean showInMenu() {
        return true;
    }

    @Override
    public Widget createWidget() {
        return new KillPatternWidget(this);
    }

    static String problem(String pattern) {
        String p = pattern.trim();
        if (p.isEmpty()) {
            return "Type a message first";
        }
        if (!p.contains("{victim}")) {
            return "A pattern needs {victim} where the name of the player who died appears";
        }
        if (p.indexOf("{victim}") != p.lastIndexOf("{victim}")) {
            return "Use {victim} only once";
        }
        if (p.replace("{victim}", "").replace("{me}", "").replace("*", "").trim().length() < 3) {
            return "Add some of the message's words, or it matches everything";
        }
        return null;
    }
}

