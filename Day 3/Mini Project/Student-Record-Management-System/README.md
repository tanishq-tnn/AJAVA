# Student Record Management System (MVC)

Assignment mini-project: JSP views, Servlet controller, JavaBean model, EL, JSTL, custom grade tag, dynamic forms and in-memory records (no database).

Features: list/search by name, add/edit/delete, course dropdown, server-side validation with sticky values and field errors, hidden edit ID, POST delete confirmation, grade custom tag, shared header/footer, runtime stats include, application-scope visitor counter and custom 404/exception page.

Run with Java 17, Maven 3.8+ and Tomcat 10.1+. Run `mvn clean package`, deploy `target/StudentApp.war` to Tomcat webapps, then visit `http://localhost:8080/StudentApp/`. Data resets on restart.