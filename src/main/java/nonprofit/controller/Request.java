package nonprofit.controller;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import nonprofit.core.NotFoundException;

/** An HTTP request as the controllers see it: method, path, query/form parameters. */
public final class Request {

    private final String method;
    private final String path;
    private final String referer;
    private final Map<String, List<String>> query;
    private final Map<String, List<String>> form;
    private final Map<String, String> pathParams = new HashMap<>();

    public Request(String method, String path, String rawQuery, String rawBody, String referer) {
        this.method = method;
        this.path = path;
        this.referer = referer == null ? "" : referer;
        this.query = parse(rawQuery);
        this.form = parse(rawBody);
    }

    public String method() { return method; }
    public String path() { return path; }
    public String referer() { return referer; }

    void setPathParams(Map<String, String> params) {
        pathParams.clear();
        pathParams.putAll(params);
    }

    /** A numeric path parameter, e.g. {id} in /donors/{id}. */
    public long id(String name) {
        try {
            return Long.parseLong(pathParams.get(name));
        } catch (NumberFormatException e) {
            throw new NotFoundException("Page not found");
        }
    }

    public String pathParam(String name) {
        return pathParams.getOrDefault(name, "");
    }

    /** First value of a form field, or of a query parameter if there is no such field. */
    public String param(String name) {
        List<String> values = params(name);
        return values.isEmpty() ? "" : values.get(0);
    }

    public List<String> params(String name) {
        List<String> values = form.getOrDefault(name, List.of());
        return values.isEmpty() ? query.getOrDefault(name, List.of()) : values;
    }

    public boolean has(String name) {
        return form.containsKey(name) || query.containsKey(name);
    }

    static Map<String, List<String>> parse(String raw) {
        Map<String, List<String>> values = new LinkedHashMap<>();
        if (raw == null || raw.isEmpty()) {
            return values;
        }
        for (String pair : raw.split("&")) {
            if (pair.isEmpty()) {
                continue;
            }
            int equals = pair.indexOf('=');
            String key = decode(equals < 0 ? pair : pair.substring(0, equals));
            String value = equals < 0 ? "" : decode(pair.substring(equals + 1));
            values.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
        }
        return values;
    }

    private static String decode(String text) {
        return URLDecoder.decode(text, StandardCharsets.UTF_8);
    }
}
