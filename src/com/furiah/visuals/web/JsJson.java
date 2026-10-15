/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 */
package com.furiah.visuals.web;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class JsJson {
    private JsJson() {
    }

    public static String stringify(JsonElement e) {
        StringBuilder sb = new StringBuilder();
        JsJson.write(e, sb);
        return sb.toString();
    }

    private static void write(JsonElement e, StringBuilder sb) {
        if (e == null || e.isJsonNull()) {
            sb.append("null");
        } else if (e.isJsonObject()) {
            sb.append('{');
            boolean first = true;
            for (Map.Entry<String, JsonElement> m : JsJson.ordered(e.getAsJsonObject())) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                JsJson.string(m.getKey(), sb);
                sb.append(':');
                JsJson.write(m.getValue(), sb);
            }
            sb.append('}');
        } else if (e.isJsonArray()) {
            sb.append('[');
            JsonArray a = e.getAsJsonArray();
            for (int i = 0; i < a.size(); ++i) {
                if (i > 0) {
                    sb.append(',');
                }
                JsJson.write(a.get(i), sb);
            }
            sb.append(']');
        } else {
            JsonPrimitive p = e.getAsJsonPrimitive();
            if (p.isBoolean()) {
                sb.append(p.getAsBoolean());
            } else if (p.isNumber()) {
                sb.append(JsJson.number(p.getAsDouble()));
            } else {
                JsJson.string(p.getAsString(), sb);
            }
        }
    }

    private static List<Map.Entry<String, JsonElement>> ordered(JsonObject o) {
        ArrayList<Map.Entry<String, JsonElement>> index = new ArrayList<Map.Entry<String, JsonElement>>();
        ArrayList<Map.Entry<String, JsonElement>> rest = new ArrayList<Map.Entry<String, JsonElement>>();
        for (Map.Entry m : o.entrySet()) {
            (JsJson.arrayIndex((String)m.getKey()) >= 0L ? index : rest).add(m);
        }
        if (index.isEmpty()) {
            return rest;
        }
        Collections.sort(index, new Comparator<Map.Entry<String, JsonElement>>(){

            @Override
            public int compare(Map.Entry<String, JsonElement> a, Map.Entry<String, JsonElement> b) {
                return Long.compare(JsJson.arrayIndex(a.getKey()), JsJson.arrayIndex(b.getKey()));
            }
        });
        index.addAll(rest);
        return index;
    }

    private static long arrayIndex(String key) {
        int n = key.length();
        if (n == 0 || n > 10 || n > 1 && key.charAt(0) == '0') {
            return -1L;
        }
        long v = 0L;
        for (int i = 0; i < n; ++i) {
            char c = key.charAt(i);
            if (c < '0' || c > '9') {
                return -1L;
            }
            v = v * 10L + (long)(c - 48);
        }
        return v <= 0xFFFFFFFEL ? v : -1L;
    }

    private static void string(String s, StringBuilder sb) {
        sb.append('\"');
        block9: for (int i = 0; i < s.length(); ++i) {
            char c = s.charAt(i);
            switch (c) {
                case '\"': {
                    sb.append("\\\"");
                    continue block9;
                }
                case '\\': {
                    sb.append("\\\\");
                    continue block9;
                }
                case '\b': {
                    sb.append("\\b");
                    continue block9;
                }
                case '\f': {
                    sb.append("\\f");
                    continue block9;
                }
                case '\n': {
                    sb.append("\\n");
                    continue block9;
                }
                case '\r': {
                    sb.append("\\r");
                    continue block9;
                }
                case '\t': {
                    sb.append("\\t");
                    continue block9;
                }
                default: {
                    if (c < ' ' || Character.isSurrogate(c) && !JsJson.paired(s, i)) {
                        sb.append(String.format("\\u%04x", c));
                        continue block9;
                    }
                    sb.append(c);
                }
            }
        }
        sb.append('\"');
    }

    private static boolean paired(String s, int i) {
        char c = s.charAt(i);
        if (Character.isHighSurrogate(c)) {
            return i + 1 < s.length() && Character.isLowSurrogate(s.charAt(i + 1));
        }
        return i > 0 && Character.isHighSurrogate(s.charAt(i - 1));
    }

    public static String number(double d) {
        if (Double.isNaN(d) || Double.isInfinite(d)) {
            return "null";
        }
        if (d == 0.0) {
            return "0";
        }
        BigDecimal exact = new BigDecimal(d);
        BigDecimal b = null;
        for (int p = 1; p <= 17; ++p) {
            BigDecimal r = exact.round(new MathContext(p, RoundingMode.HALF_EVEN));
            if (r.doubleValue() != d) continue;
            b = r;
            break;
        }
        if (b == null) {
            b = exact.round(MathContext.DECIMAL64);
        }
        b = b.stripTrailingZeros();
        String digits = b.unscaledValue().abs().toString();
        int k = digits.length();
        int n = k - b.scale();
        StringBuilder sb = new StringBuilder();
        if (d < 0.0) {
            sb.append('-');
        }
        if (k <= n && n <= 21) {
            sb.append(digits);
            for (int i = 0; i < n - k; ++i) {
                sb.append('0');
            }
        } else if (0 < n && n <= 21) {
            sb.append(digits, 0, n).append('.').append(digits, n, k);
        } else if (-6 < n && n <= 0) {
            sb.append("0.");
            for (int i = 0; i < -n; ++i) {
                sb.append('0');
            }
            sb.append(digits);
        } else {
            sb.append(digits.charAt(0));
            if (k > 1) {
                sb.append('.').append(digits, 1, k);
            }
            sb.append('e').append(n - 1 >= 0 ? "+" : "-").append(Math.abs(n - 1));
        }
        return sb.toString();
    }
}

