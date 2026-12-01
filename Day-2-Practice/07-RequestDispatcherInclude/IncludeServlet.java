import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/include-demo")
public class IncludeServlet extends HttpServlet {
 @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
  resp.setContentType("text/html;charset=UTF-8");var out=resp.getWriter();
  req.getRequestDispatcher("/header.html").include(req,resp);
  out.println("<p>Main page content</p>");
  req.getRequestDispatcher("/footer.html").include(req,resp);
 }
}