package com.bookstore.servlet;

import com.bookstore.model.Book;
import com.bookstore.util.StoreUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class CatalogServlet extends HttpServlet {
    private String currency;
    @Override
    public void init() { currency = getServletConfig().getInitParameter("currency"); }
    @SuppressWarnings("unchecked")
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<Book> books = (List<Book>) getServletContext().getAttribute("catalogue");
        resp.setContentType("text/html;charset=UTF-8");
        StoreUtil.header(req, resp);
        PrintWriter out = resp.getWriter();
        out.println("<main class='container'><h1>Book Catalogue</h1><div class='book-grid'>");
        for (Book b : books) {
            out.println("<article class='panel book'><p class='eyebrow'>BOOK #" + b.getId() + "</p><h2>" + StoreUtil.h(b.getTitle()) + "</h2><p class='muted'>by " + StoreUtil.h(b.getAuthor()) + "</p><strong class='price'>" + StoreUtil.h(currency) + " " + String.format("%.2f", b.getPrice()) + "</strong>");
            out.println("<form method='post' action='" + StoreUtil.url(req, resp, "/cart") + "'><input type='hidden' name='action' value='add'><input type='hidden' name='id' value='" + b.getId() + "'><button type='submit'>Add to cart</button></form></article>");
        }
        out.println("</div></main></body></html>");
    }
    @Override
    public void destroy() { getServletContext().log("CatalogServlet destroyed."); }
}