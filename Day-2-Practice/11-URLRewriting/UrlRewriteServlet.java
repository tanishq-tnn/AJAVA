import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/url-rewrite")
public class UrlRewriteServlet extends HttpServlet {
 @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
  resp.setContentType("text/html;charset=UTF-8");
  String url=resp.encodeURL("cart");
  resp.getWriter().println("<a href='"+url+"'>View cart</a>");
 }
}