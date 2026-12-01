import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/context-info")
public class ContextInfoServlet extends HttpServlet {
 @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
  ServletContext ctx=getServletContext();resp.setContentType("text/plain;charset=UTF-8");var out=resp.getWriter();
  out.println("Application: "+ctx.getInitParameter("appName"));
  out.println("Server: "+ctx.getServerInfo());out.println("Real path: "+ctx.getRealPath("/"));
  ctx.log("ContextInfoServlet was called");
 }
}