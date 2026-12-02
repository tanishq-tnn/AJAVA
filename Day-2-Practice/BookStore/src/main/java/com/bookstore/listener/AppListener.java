package com.bookstore.listener;

import com.bookstore.model.Book;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class AppListener implements ServletContextListener, HttpSessionListener {
    private static final AtomicInteger ACTIVE_USERS = new AtomicInteger();

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        List<Book> books = new ArrayList<>();
        books.add(new Book(1, "Head First Java", "Kathy Sierra", 650));
        books.add(new Book(2, "Effective Java", "Joshua Bloch", 720));
        books.add(new Book(3, "Clean Code", "Robert C. Martin", 590));
        books.add(new Book(4, "Java: The Complete Reference", "Herbert Schildt", 850));
        books.add(new Book(5, "The Pragmatic Programmer", "Andrew Hunt", 780));
        context.setAttribute("catalogue", books);
        context.setAttribute("activeUsers", 0);
        context.setAttribute("totalVisits", new AtomicInteger());
        context.log("BookStore started; catalogue loaded.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        event.getServletContext().log("BookStore stopped.");
    }

    @Override
    public void sessionCreated(HttpSessionEvent event) {
        int count = ACTIVE_USERS.incrementAndGet();
        event.getSession().getServletContext().setAttribute("activeUsers", count);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        int count = ACTIVE_USERS.updateAndGet(n -> Math.max(0, n - 1));
        event.getSession().getServletContext().setAttribute("activeUsers", count);
    }
}