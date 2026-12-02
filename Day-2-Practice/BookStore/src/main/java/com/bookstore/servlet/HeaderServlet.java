package com.bookstore.servlet;

import com.bookstore.util.StoreUtil;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

public class HeaderServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        String user = (String) req.getSession(false).getAttribute("user");
        PrintWriter out = resp.getWriter();
        out.println("<header class='topbar'><a class='brand' href='" + StoreUtil.url(req, resp, "/home") + "'>BookStore</a><nav>");
        out.println("<a href='" + StoreUtil.url(req, resp, "/home") + "'>Home</a><a href='" + StoreUtil.url(req, resp, "/catalog") + "'>Catalogue</a><a href='" + StoreUtil.url(req, resp, "/cart") + "'>Cart</a><a href='" + StoreUtil.url(req, resp, "/logout") + "'>Logout</a>");
        out.println("</nav><span class='user'>Signed in as " + StoreUtil.h(user) + "</span></header>");
    }
}