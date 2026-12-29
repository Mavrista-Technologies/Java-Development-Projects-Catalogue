package com.mavrista.fullstackbookstore;

import java.util.*;

/** Zero-dependency JSON serializer and flat object parser for offline JDK runtime. */
public final class JsonUtil {
    private JsonUtil() {}

    public static String escape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String toJsonObject(Map<String, ?> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, ?> e : map.entrySet()) {
            if (!first) sb.append(',');
            first = false;
            sb.append('"').append(escape(e.getKey())).append("\":").append(toJsonValue(e.getValue()));
        }
        sb.append('}');
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    public static String toJsonValue(Object v) {
        if (v == null) return "null";
        if (v instanceof Number || v instanceof Boolean) return v.toString();
        if (v instanceof Map) return toJsonObject((Map<String, ?>) v);
        if (v instanceof Collection) {
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;
            for (Object item : (Collection<?>) v) {
                if (!first) sb.append(',');
                first = false;
                sb.append(toJsonValue(item));
            }
            sb.append(']');
            return sb.toString();
        }
        return '"' + escape(String.valueOf(v)) + '"';
    }

    /** Parses a flat JSON object into string key/value pairs. */
    public static Map<String, String> parseFlatObject(String json) {
        Map<String, String> out = new LinkedHashMap<>();
        if (json == null) return out;
        String s = json.trim();
        if (s.startsWith("{")) s = s.substring(1);
        if (s.endsWith("}")) s = s.substring(0, s.length() - 1);
        int i = 0, n = s.length();
        while (i < n) {
            while (i < n && (Character.isWhitespace(s.charAt(i)) || s.charAt(i) == ',')) i++;
            if (i >= n) break;
            String key;
            if (s.charAt(i) == '"') {
                int[] next = new int[1];
                key = readString(s, i, next);
                i = next[0];
            } else break;
            while (i < n && Character.isWhitespace(s.charAt(i))) i++;
            if (i < n && s.charAt(i) == ':') i++;
            while (i < n && Character.isWhitespace(s.charAt(i))) i++;
            String val;
            if (i < n && s.charAt(i) == '"') {
                int[] next = new int[1];
                val = readString(s, i, next);
                i = next[0];
            } else {
                int start = i;
                while (i < n && s.charAt(i) != ',') i++;
                val = s.substring(start, i).trim();
                if ("null".equals(val)) val = "";
            }
            out.put(key, val);
        }
        return out;
    }

    private static String readString(String s, int start, int[] nextPos) {
        StringBuilder sb = new StringBuilder();
        int i = start + 1, n = s.length();
        while (i < n) {
            char c = s.charAt(i++);
            if (c == '\\' && i < n) {
                char e = s.charAt(i++);
                switch (e) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    default: sb.append(e);
                }
            } else if (c == '"') {
                break;
            } else {
                sb.append(c);
            }
        }
        nextPos[0] = i;
        return sb.toString();
    }
}
