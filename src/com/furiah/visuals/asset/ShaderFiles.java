/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.asset;

import com.furiah.visuals.asset.AssetSource;

public final class ShaderFiles {
    private static final int MAX_DEPTH = 4;

    private ShaderFiles() {
    }

    public static String text(String path) {
        return ShaderFiles.text(path, 0);
    }

    public static String require(String path) {
        String s = ShaderFiles.text(path);
        if (s == null) {
            throw new IllegalStateException("shader file " + path + (AssetSource.ready() ? " is missing" : " isn't here yet (no asset pack)"));
        }
        return s;
    }

    private static String text(String path, int depth) {
        String s = AssetSource.text("shaders/" + path);
        if (s == null || depth >= 4 || !s.contains("#include")) {
            return s;
        }
        StringBuilder out = new StringBuilder(s.length() + 256);
        for (String line : s.split("\n", -1)) {
            String t = line.trim();
            if (t.startsWith("#include \"") && t.endsWith("\"")) {
                String piece = ShaderFiles.text(t.substring(10, t.length() - 1), depth + 1);
                if (piece == null) {
                    return null;
                }
                out.append(piece);
                if (piece.endsWith("\n")) continue;
                out.append('\n');
                continue;
            }
            out.append(line).append('\n');
        }
        out.setLength(out.length() - 1);
        return out.toString();
    }
}

