package com.school.listener;
import jakarta.servlet.*;import jakarta.servlet.http.*;
public class VisitListener implements ServletContextListener,HttpSessionListener{
 public void contextInitialized(ServletContextEvent e){e.getServletContext().setAttribute("visits",0);}
 public void sessionCreated(HttpSessionEvent e){ServletContext c=e.getSession().getServletContext();synchronized(c){int n=(Integer)c.getAttribute("visits");c.setAttribute("visits",n+1);}}
}