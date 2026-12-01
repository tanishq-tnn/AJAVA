<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html><html><body><h2>Login</h2>
<p style="color:red"><%= request.getAttribute("error") == null ? "" : request.getAttribute("error") %></p>
<form action="login-forward" method="post">
Username: <input name="username" required><br>
Password: <input type="password" name="password" required><br>
<button type="submit">Login</button></form></body></html>