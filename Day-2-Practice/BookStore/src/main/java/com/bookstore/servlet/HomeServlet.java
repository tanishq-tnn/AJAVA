package com.bookstore.servlet;

import com.bookstore.util.StoreUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.concurrent.atomic.AtomicInteger;

public class HomeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Integer visits = (Integer) session.getAttribute("visitCount");
        visits = visits == null ? 1 : visits + 1;
        session.setAttribute("visitCount", visits);
        AtomicInteger total = (AtomicInteger) getServletContext().getAttribute("totalVisits");
        total.incrementAndGet();
        Integer active = (Integer) getServletContext().getAttribute("activeUsers");
        resp.setContentType("text/html;charset=UTF-8");
        StoreUtil.header(req, resp);
        PrintWriter out = resp.getWriter();
        out.println("<main class='container'><section class='hero'><p class='eyebrow'>YOUR NEXT READ STARTS HERE</p><h1>Welcome to BookStore</h1><p>Explore the catalogue, add books to your cart and checkout.</p><a class='button-link' href='" + StoreUtil.url(req, resp, "/catalog") + "'>Browse books</a></section>");
        out.println("<section class='stats'><article class='panel'><span>Active users</span><strong>" + active + "</strong></article><article class='panel'><span>Your visits this session</span><strong>" + visits + "</strong></article><article class='panel'><span>Total home visits</span><strong>" + total.get() + "</strong></article></section></main></body></html>");
    }
}