/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.asset;

import com.furiah.visuals.core.FuriahsVisuals;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

public final class BuildInfo {
    private static final BuildInfo INSTANCE = BuildInfo.read();
    public final Build build;
    public final int packFormat;
    public final String apiBase;
    public final Map<String, String> publicKeys;
    public final List<String> packPrefixes;
    public final List<String> packExcludes;

    private BuildInfo(Build build, int packFormat, String apiBase, Map<String, String> publicKeys, List<String> packPrefixes, List<String> packExcludes) {
        this.build = build;
        this.packFormat = packFormat;
        this.apiBase = apiBase;
        this.publicKeys = Collections.unmodifiableMap(publicKeys);
        this.packPrefixes = Collections.unmodifiableList(packPrefixes);
        this.packExcludes = Collections.unmodifiableList(packExcludes);
    }

    public static BuildInfo get() {
        return INSTANCE;
    }

    public static boolean thin() {
        return BuildInfo.INSTANCE.build == Build.THIN;
    }

    public boolean inPack(String path) {
        for (String x : this.packExcludes) {
            if (!BuildInfo.matches(x, path)) continue;
            return false;
        }
        for (String p : this.packPrefixes) {
            if (!path.startsWith(p)) continue;
            return true;
        }
        return false;
    }

    static boolean matches(String pattern, String path) {
        String[] s;
        String[] p = pattern.split("/", -1);
        if (p.length != (s = path.split("/", -1)).length) {
            return false;
        }
        for (int i = 0; i < p.length; ++i) {
            if (p[i].equals("*") || p[i].equals(s[i])) continue;
            return false;
        }
        return true;
    }

    private static BuildInfo read() {
        int format;
        Properties p = new Properties();
        InputStream in = BuildInfo.class.getResourceAsStream("/fv-build.properties");
        if (in != null) {
            try {
                p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
            catch (IOException | IllegalArgumentException e) {
                FuriahsVisuals.LOG.warn("fv-build.properties could not be read; this jar counts as a Full build", (Throwable)e);
                p.clear();
            }
            finally {
                try {
                    in.close();
                }
                catch (IOException e) {}
            }
        }
        Build build = "thin".equals(p.getProperty("build", "full").trim().toLowerCase(Locale.ROOT)) ? Build.THIN : Build.FULL;
        try {
            format = Integer.parseInt(p.getProperty("packFormat", "1").trim());
        }
        catch (NumberFormatException e) {
            format = 1;
        }
        String api = p.getProperty("apiBase", "").trim();
        while (api.endsWith("/")) {
            api = api.substring(0, api.length() - 1);
        }
        LinkedHashMap<String, String> keys = new LinkedHashMap<String, String>();
        for (String entry : p.getProperty("publicKeys", "").split(",")) {
            int colon = entry.indexOf(58);
            if (colon <= 0) continue;
            keys.put(entry.substring(0, colon).trim(), entry.substring(colon + 1).trim());
        }
        return new BuildInfo(build, format, api, keys, BuildInfo.list(p.getProperty("packPrefixes", "shaders/,weapons/,sounds/weapons/")), BuildInfo.list(p.getProperty("packExcludes", "weapons/index.json,weapons/*/weapon.json")));
    }

    private static List<String> list(String commaSeparated) {
        ArrayList<String> out = new ArrayList<String>();
        for (String s : commaSeparated.split(",")) {
            if (s.trim().isEmpty()) continue;
            out.add(s.trim());
        }
        return out;
    }

    public static enum Build {
        FULL("Full"),
        THIN("Thin");

        private final String displayName;

        private Build(String displayName) {
            this.displayName = displayName;
        }

        public String displayName() {
            return this.displayName;
        }
    }
}

