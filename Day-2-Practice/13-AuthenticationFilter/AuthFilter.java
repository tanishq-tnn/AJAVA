import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebFilter(urlPatterns={"/cart","/checkout"})
public class AuthFilter implements Filter {
 @Override public void doFilter(ServletRequest req,ServletResponse resp,FilterChain chain)throws IOException,ServletException{
  HttpServletRequest request=(HttpServletRequest)req;HttpServletResponse response=(HttpServletResponse)resp;
  HttpSession session=request.getSession(false);
  boolean loggedIn=session!=null&&session.getAttribute("user")!=null;
  if(loggedIn)chain.doFilter(req,resp);
  else response.sendRedirect(request.getContextPath()+"/login.html");
 }
}