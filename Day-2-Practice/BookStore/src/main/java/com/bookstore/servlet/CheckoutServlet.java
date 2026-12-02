package com.bookstore.servlet;

import com.bookstore.model.Book;
import com.bookstore.util.StoreUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CheckoutServlet extends HttpServlet {
    @SuppressWarnings("unchecked")
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");
        List<Book> books = (List<Book>) getServletContext().getAttribute("catalogue");
        List<String> order = new ArrayList<>();
        double total = 0;
        for (Map.Entry<Integer, Integer> item : cart.entrySet()) {
            Book book = books.stream().filter(b -> b.getId() == item.getKey()).findFirst().orElse(null);
            if (book != null) {
                double subtotal = book.getPrice() * item.getValue();
                total += subtotal;
                order.add(book.getTitle() + " x " + item.getValue() + " = Rs. " + String.format("%.2f", subtotal));
            }
        }
        session.setAttribute("lastOrder", order);
        session.setAttribute("lastOrderTotal", total);
        cart.clear();
        resp.sendRedirect(resp.encodeRedirectURL(req.getContextPath() + "/checkout"));
    }
    @SuppressWarnings("unchecked")
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        List<String> order = (List<String>) session.getAttribute("lastOrder");
        Double total = (Double) session.getAttribute("lastOrderTotal");
        resp.setContentType("text/html;charset=UTF-8");
        StoreUtil.header(req, resp);
        PrintWriter out = resp.getWriter();
        out.println("<main class='container'><section class='panel'><h1>Order Summary</h1>");
        if (order == null || order.isEmpty()) out.println("<p>No recent order found. Your cart is empty.</p>");
        else {
            out.println("<p class='success'>Checkout completed successfully.</p><ul>");
            for (String line : order) out.println("<li>" + StoreUtil.h(line) + "</li>");
            out.println("</ul><h2>Total paid: Rs. " + String.format("%.2f", total) + "</h2>");
        }
        out.println("<a class='button-link' href='" + StoreUtil.url(req, resp, "/catalog") + "'>Continue shopping</a></section></main></body></html>");
    }
}