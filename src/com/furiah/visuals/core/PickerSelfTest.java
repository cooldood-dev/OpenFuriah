/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.module.particles.ParticlesModule;
import net.minecraft.client.Minecraft;

final class PickerSelfTest {
    private static final int PATIENCE = 2400;
    static final String PNG = "\u0142\u00f3d\u017a test.png";
    private static int step;
    private static int waited;

    private PickerSelfTest() {
    }

    private static ParticlesModule particles() {
        return (ParticlesModule)FuriahsVisuals.instance.getModules().get("particles");
    }

    static int step(Minecraft mc) {
        ParticlesModule pm = PickerSelfTest.particles();
        switch (step) {
            case 0: {
                pm.refreshLibraryForTest();
                pm.deleteImageForTest(PNG);
                SelfTest.calm(mc);
                mc.field_71474_y.field_74319_N = false;
                FuriahsVisuals.instance.openMenu();
                step = 1;
                return 20;
            }
            case 1: {
                SelfTest.screen(mc).selectModuleForTest("particles");
                SelfTest.screen(mc).expandGroupsForTest(true);
                step = 2;
                return 10;
            }
            case 2: {
                SelfTest.screen(mc).revealSettingForTest("library");
                step = 3;
                return 30;
            }
            case 3: 
            case 6: {
                SelfTest.report("picker: opening the file picker (the script answers it)");
                pm.pickForTest();
                waited = 0;
                ++step;
                return 10;
            }
            case 4: 
            case 7: {
                if (pm.pickingForTest()) {
                    if (++waited > 2400) {
                        SelfTest.report("picker: nobody answered the file picker; stopping");
                        return -1;
                    }
                    return 1;
                }
                if (!pm.libraryReadyForTest()) {
                    return 5;
                }
                SelfTest.report("picker: message \"" + pm.libraryMessageForTest() + "\"");
                SelfTest.report("picker: library " + pm.describeLibraryForTest());
                SelfTest.screen(mc).revealSettingForTest("library");
                ++step;
                return 15;
            }
            case 5: {
                SelfTest.screenshot(mc, "picker_1_polish_path");
                step = 6;
                return 60;
            }
            case 8: {
                SelfTest.screenshot(mc, "picker_2_webp_named_png");
                mc.func_147108_a(null);
                return -1;
            }
        }
        return -1;
    }
}

