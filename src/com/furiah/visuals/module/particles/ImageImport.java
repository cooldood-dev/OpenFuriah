/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.module.particles;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.image.ImageLoader;
import com.furiah.visuals.module.particles.ImageLibrary;
import java.awt.Desktop;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.FilenameFilter;
import java.util.Locale;
import net.minecraft.client.Minecraft;

final class ImageImport {
    private static volatile boolean picking;

    private ImageImport() {
    }

    static boolean isPicking() {
        return picking;
    }

    static void pick(final ImageLibrary library) {
        if (picking) {
            return;
        }
        if (Minecraft.field_142025_a || GraphicsEnvironment.isHeadless()) {
            ImageImport.openFolder(library);
            library.say("The file picker cannot open next to the game here: drop your images into the folder that just opened, then press Reload.", false);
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
                    FileDialog dialog = new FileDialog(owner, "Import particle images (PNG, JPG, GIF or BMP)", 0);
                    dialog.setMultipleMode(true);
                    dialog.setFilenameFilter(new FilenameFilter(){

                        @Override
                        public boolean accept(File dir, String name) {
                            return ImageLoader.isImageName(name);
                        }
                    });
                    if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
                        dialog.setFile("*.png;*.jpg;*.jpeg;*.jfif;*.gif;*.bmp;*.webp;*.avif;*.heic");
                    }
                    dialog.setVisible(true);
                    File[] files = dialog.getFiles();
                    dialog.dispose();
                    if (files == null || files.length == 0) {
                        return;
                    }
                    for (File f : files) {
                        library.importFile(f);
                    }
                }
                catch (Throwable e) {
                    FuriahsVisuals.LOG.warn("Particles: the file picker failed, opening the folder instead", e);
                    ImageImport.openFolder(library);
                    library.post(new Runnable(){

                        @Override
                        public void run() {
                            library.say("The file picker could not open: drop your images into the folder that just opened, then press Reload.", true);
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
        }, "Furiah's Visuals file picker");
        t.setDaemon(true);
        t.start();
    }

    static void openFolder(ImageLibrary library) {
        final File dir = library.getDir();
        Thread t = new Thread(new Runnable(){

            @Override
            public void run() {
                try {
                    if (!dir.isDirectory()) {
                        dir.mkdirs();
                    }
                    String path = dir.getAbsolutePath();
                    String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
                    if (os.contains("win")) {
                        Runtime.getRuntime().exec(new String[]{"explorer.exe", path});
                    } else if (os.contains("mac")) {
                        Runtime.getRuntime().exec(new String[]{"/usr/bin/open", path});
                    } else if (Desktop.isDesktopSupported()) {
                        Desktop.getDesktop().open(dir);
                    } else {
                        Runtime.getRuntime().exec(new String[]{"xdg-open", path});
                    }
                }
                catch (Throwable e) {
                    FuriahsVisuals.LOG.warn("Particles: could not open {}", new Object[]{dir, e});
                }
            }
        }, "Furiah's Visuals open folder");
        t.setDaemon(true);
        t.start();
    }
}

