package com.bookstore.servlet;

import com.bookstore.util.StoreUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

public class LoginPageServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        String saved = "";
        Cookie[] cookies = req.getCookies();
        if (cookies != null) for (Cookie c : cookies)
            if ("savedUser".equals(c.getName())) saved = c.getValue();
        String error = (String) req.getAttribute("error");
        PrintWriter out = resp.getWriter();
        out.println("<!doctype html><html><head><meta charset='UTF-8'><title>BookStore Login</title><link rel='stylesheet' href='" + StoreUtil.url(req, resp, "/style.css") + "'></head><body><main class='login panel'>");
        out.println("<h1>BookStore</h1><p class='muted'>Sign in to browse and shop for books.</p>");
        if (error != null) out.println("<p class='error'>" + StoreUtil.h(error) + "</p>");
        out.println("<form method='post' action='" + StoreUtil.url(req, resp, "/login") + "'>");
        out.println("<label>Username<input name='username' required value='" + StoreUtil.h(saved) + "'></label>");
        out.println("<label>Password<input type='password' name='password' required></label>");
        out.println("<label class='check'><input type='checkbox' name='remember' value='yes'> Remember my username</label>");
        out.println("<button type='submit'>Login</button></form><p class='hint'>Demo login: <b>student</b> / <b>java123</b></p></main></body></html>");
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        doGet(req, resp);
    }
}