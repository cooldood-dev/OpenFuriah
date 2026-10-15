/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.util.EnumChatFormatting
 *  net.minecraft.util.IChatComponent
 */
package com.furiah.visuals.module.ui.chat;

import com.furiah.visuals.hud.HudFont;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

final class ChatWrap {
    static final Measure MOD = new Measure(){

        @Override
        public float width(String formatted) {
            return HudFont.width(formatted);
        }

        @Override
        public int fit(String formatted, float room) {
            return HudFont.trimToWidth(formatted, room).length();
        }
    };
    static final Measure VANILLA = new Measure(){

        @Override
        public float width(String formatted) {
            return ChatWrap.font().func_78256_a(formatted);
        }

        @Override
        public int fit(String formatted, float room) {
            return ChatWrap.font().func_78269_a(formatted, (int)Math.floor(room + 0.001f)).length();
        }
    };

    private static FontRenderer font() {
        return Minecraft.func_71410_x().field_71466_p;
    }

    private ChatWrap() {
    }

    static List<Line> wrap(IChatComponent message, float maxWidth, Measure m, boolean colors) {
        ArrayList<Line> out = new ArrayList<Line>();
        Builder line = new Builder();
        boolean wrapped = false;
        maxWidth = Math.max(8.0f, maxWidth);
        for (IChatComponent part : message) {
            String raw = part.func_150261_e();
            if (raw.isEmpty()) continue;
            String style = colors ? part.func_150256_b().func_150218_j() : "";
            String[] chunks = raw.split("\n", -1);
            block1: for (int c = 0; c < chunks.length; ++c) {
                if (c > 0) {
                    out.add(line.build());
                    line = new Builder();
                    wrapped = false;
                }
                String text = colors ? chunks[c] : EnumChatFormatting.func_110646_a((String)chunks[c]);
                String prefix = style;
                while (!text.isEmpty()) {
                    if (line.width == 0.0f && wrapped) {
                        int s;
                        for (s = 0; s < text.length() && text.charAt(s) == ' '; ++s) {
                        }
                        if ((text = text.substring(s)).isEmpty()) continue block1;
                    }
                    String full = prefix + text;
                    float room = maxWidth - line.width;
                    float fw = m.width(full);
                    if (fw <= room + 0.001f) {
                        line.add(part, full, fw);
                        continue block1;
                    }
                    int fit = Math.max(0, m.fit(full, room) - prefix.length());
                    fit = Math.min(fit, text.length());
                    int space = text.lastIndexOf(32, fit);
                    String head = null;
                    String tail = null;
                    if (fit < text.length() && text.charAt(fit) == ' ') {
                        head = text.substring(0, fit);
                        tail = text.substring(fit + 1);
                    } else if (space > 0) {
                        head = text.substring(0, space);
                        tail = text.substring(space + 1);
                    }
                    if (head != null && line.width == 0.0f) {
                        StringBuilder stringBuilder = new StringBuilder();
                        if (m.width(stringBuilder.append(prefix).append(head).toString()) <= 0.0f) {
                            head = null;
                        }
                    }
                    if (head == null && line.width > 0.0f) {
                        out.add(line.build());
                        line = new Builder();
                        wrapped = true;
                        continue;
                    }
                    if (head == null) {
                        int cut = Math.max(1, fit);
                        if (cut < text.length() && text.charAt(cut - 1) == '\u00a7') {
                            cut = cut > 1 ? cut - 1 : Math.min(text.length(), cut + 1);
                        }
                        head = text.substring(0, cut);
                        tail = text.substring(cut);
                    }
                    String headFull = prefix + head;
                    line.add(part, headFull, m.width(headFull));
                    out.add(line.build());
                    line = new Builder();
                    wrapped = true;
                    prefix = FontRenderer.func_78282_e((String)headFull);
                    text = tail;
                }
            }
        }
        if (line.width > 0.0f || out.isEmpty() || line.text.length() > 0) {
            out.add(line.build());
        }
        return out;
    }

    private static final class Builder {
        final StringBuilder text = new StringBuilder();
        final List<IChatComponent> parts = new ArrayList<IChatComponent>();
        final List<float[]> spans = new ArrayList<float[]>();
        float width;

        private Builder() {
        }

        void add(IChatComponent part, String formatted, float w) {
            if (formatted.isEmpty()) {
                return;
            }
            this.text.append(formatted).append("\u00a7r");
            if (w > 0.0f) {
                this.parts.add(part);
                this.spans.add(new float[]{this.width, this.width + w});
            }
            this.width += w;
        }

        Line build() {
            int n = this.parts.size();
            float[] x0 = new float[n];
            float[] x1 = new float[n];
            for (int i = 0; i < n; ++i) {
                x0[i] = this.spans.get(i)[0];
                x1[i] = this.spans.get(i)[1];
            }
            return new Line(this.text.toString(), this.width, this.parts.toArray(new IChatComponent[n]), x0, x1);
        }
    }

    static final class Line {
        final String text;
        final float width;
        final IChatComponent[] parts;
        final float[] x0;
        final float[] x1;

        Line(String text, float width, IChatComponent[] parts, float[] x0, float[] x1) {
            this.text = text;
            this.width = width;
            this.parts = parts;
            this.x0 = x0;
            this.x1 = x1;
        }

        IChatComponent partAt(float x) {
            for (int i = 0; i < this.parts.length; ++i) {
                if (!(x >= this.x0[i]) || !(x < this.x1[i])) continue;
                return this.parts[i];
            }
            return null;
        }
    }

    static interface Measure {
        public float width(String var1);

        public int fit(String var1, float var2);
    }
}

