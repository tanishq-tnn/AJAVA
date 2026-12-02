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
import java.util.List;
import java.util.Map;

public class CartServlet extends HttpServlet {
    @SuppressWarnings("unchecked")
    private Map<Integer, Integer> cart(HttpSession session) {
        return (Map<Integer, Integer>) session.getAttribute("cart");
    }
    @SuppressWarnings("unchecked")
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Map<Integer, Integer> cart = cart(session);
        List<Book> books = (List<Book>) getServletContext().getAttribute("catalogue");
        resp.setContentType("text/html;charset=UTF-8");
        StoreUtil.header(req, resp);
        PrintWriter out = resp.getWriter();
        out.println("<main class='container'><h1>Your Cart</h1>");
        double total = 0;
        if (cart.isEmpty()) out.println("<p class='panel'>Your cart is empty. <a href='" + StoreUtil.url(req, resp, "/catalog") + "'>Browse books</a>.</p>");
        else {
            out.println("<div class='panel table-wrap'><table><tr><th>Book</th><th>Price</th><th>Quantity</th><th>Subtotal</th><th></th></tr>");
            for (Map.Entry<Integer, Integer> item : cart.entrySet()) {
                Book book = books.stream().filter(b -> b.getId() == item.getKey()).findFirst().orElse(null);
                if (book == null) continue;
                double subtotal = book.getPrice() * item.getValue(); total += subtotal;
                out.println("<tr><td>" + StoreUtil.h(book.getTitle()) + "</td><td>Rs. " + String.format("%.2f", book.getPrice()) + "</td><td>" + item.getValue() + "</td><td>Rs. " + String.format("%.2f", subtotal) + "</td><td><form method='post' action='" + StoreUtil.url(req, resp, "/cart") + "'><input type='hidden' name='action' value='remove'><input type='hidden' name='id' value='" + book.getId() + "'><button class='secondary' type='submit'>Remove</button></form></td></tr>");
            }
            out.println("</table><h2 class='total'>Total: Rs. " + String.format("%.2f", total) + "</h2><form method='post' action='" + StoreUtil.url(req, resp, "/checkout") + "'><button type='submit'>Checkout</button></form></div>");
        }
        out.println("</main></body></html>");
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Map<Integer, Integer> cart = cart(session);
        String action = req.getParameter("action");
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            @SuppressWarnings("unchecked")
            List<Book> books = (List<Book>) getServletContext().getAttribute("catalogue");
            boolean exists = books.stream().anyMatch(b -> b.getId() == id);
            if (!exists) { resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Book not found"); return; }
            if ("add".equals(action)) cart.merge(id, 1, Integer::sum);
            else if ("remove".equals(action)) cart.remove(id);
        } catch (NumberFormatException ex) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid book id"); return;
        }
        resp.sendRedirect(resp.encodeRedirectURL(req.getContextPath() + "/cart"));
    }
}