import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
@WebFilter("/*")
public class LogFilter implements Filter {
 @Override public void doFilter(ServletRequest req,ServletResponse resp,FilterChain chain)throws IOException,ServletException{
  HttpServletRequest request=(HttpServletRequest)req;long start=System.currentTimeMillis();
  System.out.println("Request: "+request.getMethod()+" "+request.getRequestURI());
  chain.doFilter(req,resp);
  System.out.println("Took "+(System.currentTimeMillis()-start)+" ms");
 }
}