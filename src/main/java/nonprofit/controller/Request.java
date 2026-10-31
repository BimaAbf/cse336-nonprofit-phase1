package nonprofit.controller;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import nonprofit.core.DomainException;

/** One incoming web request: method, path and form/query parameters. */
public class Request {
    public String method = "GET";
    public String path = "/";
    public Map<String, String> params = new HashMap<String, String>();

    public String get(String name) {
        String v = params.get(name);
        if (v == null) {
            return "";
        }
        return v.trim();
    }

    public boolean flag(String name) {
        return params.containsKey(name);
    }

    public int num(String name, int fallback) {
        String v = get(name);
        if (v.equals("")) {
            return fallback;
        }
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException ex) {
            throw new DomainException("Not a whole number: " + name);
        }
    }

    public long optId(String name) {
        return num(name, 0);
    }

    public long id(String name) {
        long v = optId(name);
        if (v <= 0) {
            throw new DomainException("Missing id");
        }
        return v;
    }

    public LocalDate date(String name) {
        try {
            return LocalDate.parse(get(name));
        } catch (DateTimeParseException ex) {
            throw new DomainException("Date must look like 2026-01-31");
        }
    }

    /** Second path segment, e.g. "edit" for /donors/edit. */
    public String action() {
        String[] parts = path.split("/");
        if (parts.length < 3) {
            return "";
        }
        return parts[2];
    }
}
