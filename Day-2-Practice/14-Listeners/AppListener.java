import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import java.util.concurrent.atomic.AtomicInteger;
@WebListener
public class AppListener implements ServletContextListener,HttpSessionListener {
 private static final AtomicInteger activeUsers=new AtomicInteger();
 @Override public void contextInitialized(ServletContextEvent event){
  event.getServletContext().setAttribute("appStarted",new java.util.Date());
  System.out.println("Application started");
 }
 @Override public void contextDestroyed(ServletContextEvent event){System.out.println("Application stopped");}
 @Override public void sessionCreated(HttpSessionEvent event){
  int count=activeUsers.incrementAndGet();
  event.getSession().getServletContext().setAttribute("activeUsers",count);
 }
 @Override public void sessionDestroyed(HttpSessionEvent event){
  int count=activeUsers.decrementAndGet();
  event.getSession().getServletContext().setAttribute("activeUsers",count);
 }
}