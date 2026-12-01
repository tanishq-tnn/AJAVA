import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/cookies")
public class CookieServlet extends HttpServlet {
 @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
  String action=req.getParameter("action");
  if("delete".equals(action)){
   Cookie cookie=new Cookie("username","");cookie.setMaxAge(0);cookie.setPath("/");resp.addCookie(cookie);
   resp.getWriter().println("Username cookie deleted.");return;
  }
  if("set".equals(action)){
   String username=req.getParameter("username");
   if(username!=null&&!username.isBlank()){
    Cookie cookie=new Cookie("username",username);cookie.setMaxAge(7*24*60*60);cookie.setPath("/");cookie.setHttpOnly(true);resp.addCookie(cookie);
   }
  }
  resp.setContentType("text/html;charset=UTF-8");var out=resp.getWriter();
  out.println("<form method='get'><input type='hidden' name='action' value='set'>");
  out.println("Username: <input name='username' required><button>Save cookie</button></form>");
  Cookie[] cookies=req.getCookies();
  if(cookies!=null)for(Cookie c:cookies)if("username".equals(c.getName()))out.println("<p>Welcome back "+c.getValue()+"</p>");
  out.println("<p><a href='cookies?action=delete'>Delete cookie</a></p>");
 }
}