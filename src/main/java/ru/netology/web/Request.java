package ru.netology.web;

import java.io.BufferedReader;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Request {
    private final String method;
    private final String path;
    private final Map<String, String> queryParams;
    private final Map<String, String> headers;
    private String body;

    public Request(BufferedReader input) throws IOException {
        // Читаем первую строку запроса (например: "GET /messages HTTP/1.1")
        String requestLine = input.readLine();
        if (requestLine == null || requestLine.isEmpty()) {
            throw new IOException("Invalid request line");
        }

        String[] parts = requestLine.split(" ");
        this.method = parts[0];
        String[] pathParts = parts[1].split("\\?", 2);
        this.path = pathParts[0]; // Сохраняем только путь
        this.queryParams = parseQueryParams(pathParts.length > 1 ? pathParts[1] : null); // Парсим параметры

        this.headers = parseHeaders(input);
        this.body = parseBody(input);
    }

    private Map<String, String> parseQueryParams(String queryString) {
        if (queryString == null || queryString.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, String> params = new HashMap<>();
        String[] pairs = queryString.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            String key = decode(keyValue[0]);
            String value = keyValue.length > 1 ? decode(keyValue[1]) : "";
            params.put(key, value);
        }
        return params;
    }

    // декодирование URL-encoded значений
    private String decode(String encoded) {
        return URLDecoder.decode(encoded, StandardCharsets.UTF_8);
    }

//Возвращает значение параметра по имени
    public String getQueryParam(String name) {
        return queryParams.get(name);
    }

    // Возвращает все query-параметры
    public Map<String, String> getQueryParams() {
        return Collections.unmodifiableMap(queryParams);
    }


    private Map<String, String> parseHeaders(BufferedReader input) throws IOException {
        Map<String, String> headers = new HashMap<>();
        String line;
        while (!(line = input.readLine()).isEmpty()) {
            String[] headerParts = line.split(": ", 2);
            headers.put(headerParts[0], headerParts[1]);
        }
        return headers;
    }

    private String parseBody(BufferedReader input) throws IOException {
        if (!headers.containsKey("Content-Length")) {
            return "";
        }
        int length = Integer.parseInt(headers.get("Content-Length"));
        char[] body = new char[length];
        input.read(body, 0, length);
        return new String(body);
    }

    // Геттеры
    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public String getBody() {
        return body;
    }
}

