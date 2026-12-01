import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebInitParam;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet(urlPatterns="/greet",initParams=@WebInitParam(name="greeting",value="Welcome"))
public class GreetServlet extends HttpServlet {
 @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
  String greeting=getServletConfig().getInitParameter("greeting");
  resp.setContentType("text/plain;charset=UTF-8");resp.getWriter().println(greeting+"!");
 }
}