package com.bookstore.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.LinkedHashMap;

public class LoginServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(resp.encodeRedirectURL(req.getContextPath() + "/login-page"));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String user = req.getParameter("username");
        String pass = req.getParameter("password");
        if ("student".equals(user) && "java123".equals(pass)) {
            HttpSession session = req.getSession();
            req.changeSessionId();
            session.setAttribute("user", user);
            session.setAttribute("cart", new LinkedHashMap<Integer, Integer>());
            if (req.getParameter("remember") != null) {
                Cookie cookie = new Cookie("savedUser", user);
                cookie.setMaxAge(7 * 24 * 60 * 60);
                cookie.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
                resp.addCookie(cookie);
            }
            resp.sendRedirect(resp.encodeRedirectURL(req.getContextPath() + "/home"));
        } else {
            req.setAttribute("error", "Invalid username or password.");
            req.getRequestDispatcher("/login-page").forward(req, resp);
        }
    }
}