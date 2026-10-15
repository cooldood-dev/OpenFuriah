/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.search;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;

public final class SearchText {
    private static final String[][] SYNONYMS = new String[][]{{"color", "colour"}, {"opacity", "alpha", "transparency", "transparent"}, {"chroma", "rainbow", "rgb"}, {"size", "scale"}, {"distance", "range"}, {"speed", "fast", "slow"}};
    static final Folded EMPTY = new Folded("", new int[0], 0);

    private SearchText() {
    }

    public static Folded fold(String s) {
        if (s == null || s.isEmpty()) {
            return EMPTY;
        }
        StringBuilder out = new StringBuilder(s.length());
        int[] from = new int[s.length() * 2 + 2];
        int n = 0;
        boolean space = true;
        for (int i = 0; i < s.length(); ++i) {
            char c = s.charAt(i);
            if (c == '\'' || c == '\u2019') continue;
            String base = c < '\u0080' ? null : SearchText.decompose(c);
            int count = base == null ? 1 : base.length();
            for (int k = 0; k < count; ++k) {
                char b = base == null ? c : base.charAt(k);
                int type = Character.getType(b);
                if (type == 6 || type == 8 || type == 7) continue;
                if (Character.isLetterOrDigit(b)) {
                    if (n + 1 >= from.length) {
                        from = Arrays.copyOf(from, from.length * 2);
                    }
                    out.append(Character.toLowerCase(b));
                    from[n++] = i;
                    space = false;
                    continue;
                }
                if (space) continue;
                if (n + 1 >= from.length) {
                    from = Arrays.copyOf(from, from.length * 2);
                }
                out.append(' ');
                from[n++] = i;
                space = true;
            }
        }
        if (n > 0 && out.charAt(n - 1) == ' ') {
            out.setLength(--n);
        }
        return new Folded(out.toString(), Arrays.copyOf(from, n), s.length());
    }

    private static String decompose(char c) {
        switch (c) {
            case '\u00df': {
                return "ss";
            }
            case '\u00c6': 
            case '\u00e6': {
                return "ae";
            }
            case '\u0152': 
            case '\u0153': {
                return "oe";
            }
            case '\u00d8': 
            case '\u00f8': {
                return "o";
            }
            case '\u0141': 
            case '\u0142': {
                return "l";
            }
            case '\u0110': 
            case '\u0111': {
                return "d";
            }
        }
        return Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD);
    }

    static String[] alternatives(String word) {
        String[] stringArray;
        ArrayList<String> alts = null;
        for (String[] group : SYNONYMS) {
            boolean hit = false;
            for (String g : group) {
                if (!g.equals(word) && (word.length() < 4 || !((float)word.length() >= (float)g.length() * 0.6f) || !g.startsWith(word))) continue;
                hit = true;
                break;
            }
            if (!hit) continue;
            if (alts == null) {
                alts = new ArrayList<String>();
                alts.add(word);
            }
            for (String g : group) {
                if (alts.contains(g) || g.startsWith(word)) continue;
                alts.add(g);
            }
        }
        if (alts == null) {
            String[] stringArray2 = new String[1];
            stringArray = stringArray2;
            stringArray2[0] = word;
        } else {
            stringArray = alts.toArray(new String[0]);
        }
        return stringArray;
    }

    static boolean withinOneTypo(String a, int la, String b, int lb) {
        int i;
        if (Math.abs(la - lb) > 1) {
            return false;
        }
        for (i = 0; i < la && i < lb && a.charAt(i) == b.charAt(i); ++i) {
        }
        if (i == la && i == lb) {
            return true;
        }
        if (la == lb) {
            if (a.regionMatches(i + 1, b, i + 1, la - i - 1)) {
                return true;
            }
            return i + 1 < la && a.charAt(i) == b.charAt(i + 1) && a.charAt(i + 1) == b.charAt(i) && a.regionMatches(i + 2, b, i + 2, la - i - 2);
        }
        if (la > lb) {
            return a.regionMatches(i + 1, b, i, lb - i);
        }
        return b.regionMatches(i + 1, a, i, la - i);
    }

    static boolean typoMatch(String typed, String word) {
        int lw;
        int lt = typed.length();
        if (SearchText.withinOneTypo(typed, lt, word, lw = word.length())) {
            return true;
        }
        for (int l = lt - 1; l <= lt + 1; ++l) {
            if (l <= 0 || l >= lw || !SearchText.withinOneTypo(typed, lt, word, l)) continue;
            return true;
        }
        return false;
    }

    static int distance(String a, String b, int max) {
        int lb;
        int la = a.length();
        if (Math.abs(la - (lb = b.length())) > max) {
            return max + 1;
        }
        int[] prev2 = new int[lb + 1];
        int[] prev = new int[lb + 1];
        int[] cur = new int[lb + 1];
        for (int j = 0; j <= lb; ++j) {
            prev[j] = j;
        }
        for (int i = 1; i <= la; ++i) {
            cur[0] = i;
            int best = cur[0];
            for (int j = 1; j <= lb; ++j) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                int v = Math.min(Math.min(prev[j] + 1, cur[j - 1] + 1), prev[j - 1] + cost);
                if (i > 1 && j > 1 && a.charAt(i - 1) == b.charAt(j - 2) && a.charAt(i - 2) == b.charAt(j - 1)) {
                    v = Math.min(v, prev2[j - 2] + 1);
                }
                cur[j] = v;
                best = Math.min(best, v);
            }
            if (best > max) {
                return max + 1;
            }
            int[] t = prev2;
            prev2 = prev;
            prev = cur;
            cur = t;
        }
        return prev[lb];
    }

    public static final class Folded {
        public final String text;
        final int[] from;
        final String[] words;
        final int[] wordStart;
        final int length;

        Folded(String text, int[] from, int length) {
            int i;
            this.text = text;
            this.from = from;
            this.length = length;
            ArrayList<String> w = new ArrayList<String>();
            ArrayList<Integer> starts = new ArrayList<Integer>();
            int start = 0;
            for (i = 0; i <= text.length(); ++i) {
                if (i != text.length() && text.charAt(i) != ' ') continue;
                if (i > start) {
                    w.add(text.substring(start, i));
                    starts.add(start);
                }
                start = i + 1;
            }
            this.words = w.toArray(new String[0]);
            this.wordStart = new int[starts.size()];
            for (i = 0; i < this.wordStart.length; ++i) {
                this.wordStart[i] = (Integer)starts.get(i);
            }
        }

        boolean isEmpty() {
            return this.text.isEmpty();
        }

        boolean wordStartAt(int i) {
            return i == 0 || this.text.charAt(i - 1) == ' ';
        }

        int originalStart(int start) {
            return start < this.from.length ? this.from[start] : this.length;
        }

        int originalEnd(int end) {
            return end <= 0 ? 0 : Math.min(this.length, this.from[end - 1] + 1);
        }
    }
}

