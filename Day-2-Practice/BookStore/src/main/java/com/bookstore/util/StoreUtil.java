package com.bookstore.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public final class StoreUtil {
    private StoreUtil() {}
    public static String h(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
    public static String url(HttpServletRequest req, HttpServletResponse resp, String path) {
        return resp.encodeURL(req.getContextPath() + path);
    }
    public static void header(HttpServletRequest req, HttpServletResponse resp)
            throws jakarta.servlet.ServletException, java.io.IOException {
        req.getRequestDispatcher("/header").include(req, resp);
    }
}