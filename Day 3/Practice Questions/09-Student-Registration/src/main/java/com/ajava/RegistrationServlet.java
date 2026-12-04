package com.ajava;
import jakarta.servlet.*;import jakarta.servlet.annotation.WebServlet;import jakarta.servlet.http.*;import java.io.*;import java.util.*;
@WebServlet("/register")
public class RegistrationServlet extends HttpServlet{
 protected void doGet(HttpServletRequest q,HttpServletResponse p)throws ServletException,IOException{q.setAttribute("courses",List.of("Computer Engineering","Information Technology","Electronics"));q.getRequestDispatcher("/WEB-INF/register.jsp").forward(q,p);}
 protected void doPost(HttpServletRequest q,HttpServletResponse p)throws ServletException,IOException{
 q.setCharacterEncoding("UTF-8");String name=v(q,"name"),email=v(q,"email"),roll=v(q,"roll"),course=v(q,"course");Map<String,String> e=new LinkedHashMap<>();
 if(name.isBlank())e.put("name","Name is required.");if(!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))e.put("email","Enter a valid email.");if(roll.isBlank())e.put("roll","Roll number is required.");if(course.isBlank())e.put("course","Choose a course.");
 if(!e.isEmpty()){q.setAttribute("errors",e);doGet(q,p);return;}q.setAttribute("name",name);q.setAttribute("email",email);q.setAttribute("roll",roll);q.setAttribute("course",course);q.getRequestDispatcher("/WEB-INF/success.jsp").forward(q,p);}
 private String v(HttpServletRequest q,String k){String s=q.getParameter(k);return s==null?"":s.trim();}
}