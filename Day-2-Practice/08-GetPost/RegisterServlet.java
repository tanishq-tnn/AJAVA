import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Arrays;
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
 @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{resp.sendRedirect("register.html");}
 @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
  req.setCharacterEncoding("UTF-8");String name=req.getParameter("name"),gender=req.getParameter("gender"),city=req.getParameter("city");
  String[] skills=req.getParameterValues("skill");resp.setContentType("text/html;charset=UTF-8");var out=resp.getWriter();
  out.println("<h2>Registration Details</h2>");out.println("<p>Name: "+escape(name)+"</p>");
  out.println("<p>Gender: "+escape(gender)+"</p>");out.println("<p>City: "+escape(city)+"</p>");
  String skillText=skills==null?"none":Arrays.stream(skills).map(RegisterServlet::escape).reduce((a,b)->a+", "+b).orElse("none");
  out.println("<p>Skills: "+skillText+"</p>");
 }
 private static String escape(String value){
  if(value==null)return "";
  return value.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");
 }
}