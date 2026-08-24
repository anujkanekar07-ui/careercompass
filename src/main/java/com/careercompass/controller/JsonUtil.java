package com.careercompass.controller;

import com.careercompass.model.*;

import java.lang.reflect.Method;
import java.util.*;

/**
 * Lightweight, robust JSON serializer and parser for REST API responses and request payloads.
 */
public class JsonUtil {

    /**
     * Serializes any Java object (Map, List, Domain Model, Primitive) to JSON string.
     */
    public static String toJson(Object obj) {
        if (obj == null) {
            return "null";
        }
        if (obj instanceof String) {
            return "\"" + escapeJson((String) obj) + "\"";
        }
        if (obj instanceof Number || obj instanceof Boolean) {
            return obj.toString();
        }
        if (obj instanceof Enum) {
            return "\"" + ((Enum<?>) obj).name() + "\"";
        }
        if (obj instanceof Date) {
            return "\"" + obj.toString() + "\"";
        }
        if (obj instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) obj;
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!first) sb.append(",");
                sb.append("\"").append(escapeJson(String.valueOf(entry.getKey()))).append("\":");
                sb.append(toJson(entry.getValue()));
                first = false;
            }
            sb.append("}");
            return sb.toString();
        }
        if (obj instanceof Collection) {
            Collection<?> col = (Collection<?>) obj;
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;
            for (Object item : col) {
                if (!first) sb.append(",");
                sb.append(toJson(item));
                first = false;
            }
            sb.append("]");
            return sb.toString();
        }

        // Domain Model reflection / POJO serialization
        return serializePojo(obj);
    }

    private static String serializePojo(Object obj) {
        Map<String, Object> map = new LinkedHashMap<>();
        Method[] methods = obj.getClass().getMethods();

        for (Method m : methods) {
            String name = m.getName();
            if (m.getParameterCount() == 0 && !name.equals("getClass")) {
                String propName = null;
                if (name.startsWith("get") && name.length() > 3) {
                    propName = Character.toLowerCase(name.charAt(3)) + name.substring(4);
                } else if (name.startsWith("is") && name.length() > 2) {
                    propName = Character.toLowerCase(name.charAt(2)) + name.substring(3);
                }

                if (propName != null && !propName.equals("passwordHash")) {
                    try {
                        Object val = m.invoke(obj);
                        map.put(propName, val);
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return toJson(map);
    }

    private static String escapeJson(String str) {
        if (str == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < ' ') {
                        String t = "000" + Integer.toHexString(c);
                        sb.append("\\u").append(t.substring(t.length() - 4));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    /**
     * Parses a simple JSON string into a nested Map / List / Primitive structure.
     */
    public static Object parse(String json) {
        if (json == null) return null;
        String trimmed = json.trim();
        if (trimmed.isEmpty()) return null;
        int[] index = new int[]{0};
        return parseValue(trimmed, index);
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String json) {
        Object parsed = parse(json);
        if (parsed instanceof Map) {
            return (Map<String, Object>) parsed;
        }
        return new HashMap<>();
    }

    private static Object parseValue(String s, int[] idx) {
        skipWhitespace(s, idx);
        if (idx[0] >= s.length()) return null;
        char c = s.charAt(idx[0]);

        if (c == '{') return parseJsonObject(s, idx);
        if (c == '[') return parseJsonArray(s, idx);
        if (c == '"') return parseJsonString(s, idx);
        if (c == 't' || c == 'f') return parseJsonBoolean(s, idx);
        if (c == 'n') return parseJsonNull(s, idx);
        if (Character.isDigit(c) || c == '-') return parseJsonNumber(s, idx);

        idx[0]++;
        return null;
    }

    private static Map<String, Object> parseJsonObject(String s, int[] idx) {
        Map<String, Object> map = new LinkedHashMap<>();
        idx[0]++; // Skip '{'
        skipWhitespace(s, idx);

        if (idx[0] < s.length() && s.charAt(idx[0]) == '}') {
            idx[0]++;
            return map;
        }

        while (idx[0] < s.length()) {
            skipWhitespace(s, idx);
            String key = parseJsonString(s, idx);
            skipWhitespace(s, idx);
            if (idx[0] < s.length() && s.charAt(idx[0]) == ':') {
                idx[0]++;
            }
            Object value = parseValue(s, idx);
            map.put(key, value);
            skipWhitespace(s, idx);

            if (idx[0] < s.length() && s.charAt(idx[0]) == ',') {
                idx[0]++;
            } else if (idx[0] < s.length() && s.charAt(idx[0]) == '}') {
                idx[0]++;
                break;
            }
        }
        return map;
    }

    private static List<Object> parseJsonArray(String s, int[] idx) {
        List<Object> list = new ArrayList<>();
        idx[0]++; // Skip '['
        skipWhitespace(s, idx);

        if (idx[0] < s.length() && s.charAt(idx[0]) == ']') {
            idx[0]++;
            return list;
        }

        while (idx[0] < s.length()) {
            Object val = parseValue(s, idx);
            list.add(val);
            skipWhitespace(s, idx);

            if (idx[0] < s.length() && s.charAt(idx[0]) == ',') {
                idx[0]++;
            } else if (idx[0] < s.length() && s.charAt(idx[0]) == ']') {
                idx[0]++;
                break;
            }
        }
        return list;
    }

    private static String parseJsonString(String s, int[] idx) {
        if (idx[0] >= s.length() || s.charAt(idx[0]) != '"') return "";
        idx[0]++; // Skip starting '"'
        StringBuilder sb = new StringBuilder();

        while (idx[0] < s.length()) {
            char c = s.charAt(idx[0]++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\' && idx[0] < s.length()) {
                char esc = s.charAt(idx[0]++);
                switch (esc) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    default: sb.append(esc); break;
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static Boolean parseJsonBoolean(String s, int[] idx) {
        if (s.startsWith("true", idx[0])) {
            idx[0] += 4;
            return true;
        }
        if (s.startsWith("false", idx[0])) {
            idx[0] += 5;
            return false;
        }
        return false;
    }

    private static Object parseJsonNull(String s, int[] idx) {
        if (s.startsWith("null", idx[0])) {
            idx[0] += 4;
        }
        return null;
    }

    private static Number parseJsonNumber(String s, int[] idx) {
        int start = idx[0];
        while (idx[0] < s.length()) {
            char c = s.charAt(idx[0]);
            if (Character.isDigit(c) || c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E') {
                idx[0]++;
            } else {
                break;
            }
        }
        String numStr = s.substring(start, idx[0]);
        if (numStr.contains(".")) {
            try {
                return Double.parseDouble(numStr);
            } catch (NumberFormatException e) {
                return 0.0;
            }
        } else {
            try {
                return Integer.parseInt(numStr);
            } catch (NumberFormatException e) {
                try {
                    return Long.parseLong(numStr);
                } catch (Exception ex) {
                    return 0;
                }
            }
        }
    }

    private static void skipWhitespace(String s, int[] idx) {
        while (idx[0] < s.length() && Character.isWhitespace(s.charAt(idx[0]))) {
            idx[0]++;
        }
    }
}
