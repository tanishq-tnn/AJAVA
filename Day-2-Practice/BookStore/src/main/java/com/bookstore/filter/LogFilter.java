package com.bookstore.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

public class LogFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        long start = System.currentTimeMillis();
        req.getServletContext().log("Request: " + req.getMethod() + " " + req.getRequestURI());
        try {
            chain.doFilter(request, response);
        } finally {
            req.getServletContext().log("Completed in " + (System.currentTimeMillis() - start) + " ms");
        }
    }
}