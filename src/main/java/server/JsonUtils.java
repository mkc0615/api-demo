package server;

import java.util.Map;

public class JsonUtils {
    public static String createItemJson(String id, String value) {
        return "{\"id\":\""+escapeJson(id)+"\",\"value\":\""+escapeJson(value)+"\"}";
    }

    private static String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r")
                .replace("\t", "\\t");
    }
    public static String createMapJson(Map<String, String> map) {
        StringBuilder json = new StringBuilder("{");
        int count = 0;
        for(Map.Entry<String, String> entry : map.entrySet()) {
            if(count > 0) json.append(",");
            json.append("\"")
                    .append(entry.getKey())
                    .append("\":\"")
                    .append(entry.getValue())
                    .append("\"");
            count++;
        }
        json.append("}");
        return json.toString();
    }
}
