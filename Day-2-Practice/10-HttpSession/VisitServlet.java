import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/visit")
public class VisitServlet extends HttpServlet {
 @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
  HttpSession session=req.getSession();Integer count=(Integer)session.getAttribute("count");
  count=(count==null)?1:count+1;session.setAttribute("count",count);
  resp.setContentType("text/html;charset=UTF-8");resp.getWriter().println("You have visited "+count+" times in this session.");
 }
}