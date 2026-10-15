/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.search;

import com.furiah.visuals.setting.Setting;
import java.util.Set;

public interface SearchList {
    public void searchItems(Items var1);

    public void searchFilter(Set<Object> var1);

    public float reveal(Object var1);

    public float revealHeight(Object var1);

    public int searchVersion();

    public static interface Items {
        public void item(Object var1, String var2, String var3, String ... var4);

        public void option(Object var1, Setting var2);
    }
}

