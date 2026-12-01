import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/login-forward")
public class LoginServlet extends HttpServlet {
 @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
  String user=req.getParameter("username"),pass=req.getParameter("password");
  if("admin".equals(user)&&"1234".equals(pass)){
   req.setAttribute("name",user);req.getRequestDispatcher("/welcome.jsp").forward(req,resp);
  }else{
   req.setAttribute("error","Invalid username or password");req.getRequestDispatcher("/login.jsp").forward(req,resp);
  }
 }
}