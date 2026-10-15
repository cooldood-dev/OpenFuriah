/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui;

import java.net.URI;

public final class Links {
    private Links() {
    }

    public static void open(final String url) {
        Thread t = new Thread(new Runnable(){

            @Override
            public void run() {
                try {
                    Class<?> desktop = Class.forName("java.awt.Desktop");
                    Object d = desktop.getMethod("getDesktop", new Class[0]).invoke(null, new Object[0]);
                    desktop.getMethod("browse", URI.class).invoke(d, new URI(url));
                }
                catch (Throwable t) {
                    try {
                        String os = System.getProperty("os.name", "").toLowerCase();
                        if (os.startsWith("windows")) {
                            new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
                        } else if (os.contains("mac")) {
                            new ProcessBuilder("open", url).start();
                        } else {
                            new ProcessBuilder("xdg-open", url).start();
                        }
                    }
                    catch (Exception exception) {
                        // empty catch block
                    }
                }
            }
        }, "Furiah's Visuals open link");
        t.setDaemon(true);
        t.start();
    }
}

