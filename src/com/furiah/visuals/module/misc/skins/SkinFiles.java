/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.module.misc.skins;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.misc.skins.SkinLibrary;
import java.awt.Desktop;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.FilenameFilter;
import java.util.Locale;
import net.minecraft.client.Minecraft;

final class SkinFiles {
    private static volatile boolean picking;

    private SkinFiles() {
    }

    static boolean isPicking() {
        return picking;
    }

    static void pick(final SkinLibrary library) {
        if (picking) {
            return;
        }
        if (Minecraft.field_142025_a || GraphicsEnvironment.isHeadless()) {
            SkinFiles.openFolder(library.getDir());
            library.say("The file picker can't open next to the game here: drop your skins into the folder that just opened, then press Reload.", false);
            return;
        }
        picking = true;
        Thread t = new Thread(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                Frame owner = null;
                try {
                    owner = new Frame();
                    owner.setUndecorated(true);
                    owner.setAlwaysOnTop(true);
                    owner.setSize(1, 1);
                    owner.setLocationRelativeTo(null);
                    owner.setVisible(true);
                    FileDialog dialog = new FileDialog(owner, "Upload skins (PNG: 64\u00d764, 64\u00d732 or HD)", 0);
                    dialog.setMultipleMode(true);
                    dialog.setFilenameFilter(new FilenameFilter(){

                        @Override
                        public boolean accept(File dir, String name) {
                            return name.toLowerCase(Locale.ROOT).endsWith(".png");
                        }
                    });
                    if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
                        dialog.setFile("*.png");
                    }
                    dialog.setVisible(true);
                    File[] files = dialog.getFiles();
                    dialog.dispose();
                    if (files == null) {
                        return;
                    }
                    for (File f : files) {
                        library.importFile(f);
                    }
                }
                catch (Throwable e) {
                    FuriahsVisuals.LOG.warn("Skins: the file picker failed, opening the folder instead", e);
                    SkinFiles.openFolder(library.getDir());
                    library.post(new Runnable(){

                        @Override
                        public void run() {
                            library.say("The file picker could not open: drop your skins into the folder that just opened, then press Reload.", true);
                        }
                    });
                }
                finally {
                    if (owner != null) {
                        owner.dispose();
                    }
                    picking = false;
                }
            }
        }, "Furiah's Visuals skin picker");
        t.setDaemon(true);
        t.start();
    }

    static void openFolder(final File dir) {
        SkinFiles.run(new Runnable(){

            @Override
            public void run() {
                try {
                    String os;
                    if (!dir.isDirectory()) {
                        dir.mkdirs();
                    }
                    if ((os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT)).contains("win")) {
                        Runtime.getRuntime().exec(new String[]{"explorer.exe", dir.getAbsolutePath()});
                    } else if (os.contains("mac")) {
                        Runtime.getRuntime().exec(new String[]{"/usr/bin/open", dir.getAbsolutePath()});
                    } else if (Desktop.isDesktopSupported()) {
                        Desktop.getDesktop().open(dir);
                    } else {
                        Runtime.getRuntime().exec(new String[]{"xdg-open", dir.getAbsolutePath()});
                    }
                }
                catch (Throwable e) {
                    FuriahsVisuals.LOG.warn("Skins: could not open {}", new Object[]{dir, e});
                }
            }
        }, "Furiah's Visuals open folder");
    }

    static void showInFolder(final File file) {
        SkinFiles.run(new Runnable(){

            @Override
            public void run() {
                try {
                    String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
                    if (os.contains("win")) {
                        Runtime.getRuntime().exec(new String[]{"explorer.exe", "/select," + file.getAbsolutePath()});
                    } else if (os.contains("mac")) {
                        Runtime.getRuntime().exec(new String[]{"/usr/bin/open", "-R", file.getAbsolutePath()});
                    } else {
                        SkinFiles.openFolder(file.getParentFile());
                    }
                }
                catch (Throwable e) {
                    FuriahsVisuals.LOG.warn("Skins: could not show {}", new Object[]{file, e});
                }
            }
        }, "Furiah's Visuals show in folder");
    }

    private static void run(Runnable r, String name) {
        Thread t = new Thread(r, name);
        t.setDaemon(true);
        t.start();
    }
}

