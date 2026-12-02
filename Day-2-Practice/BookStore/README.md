# Online BookStore – Servlet Mini-Project

A small online bookstore built for Day 2 Java Servlet practice. It uses Java 17, Jakarta Servlet 6.0, Maven, HTML and CSS. It deliberately uses in-memory sample data: no database, JSP or framework.

## Features
- Hard-coded demo login and logout with session invalidation
- Book catalogue initialised by an application listener
- Session cart with add, remove, quantity and total
- Checkout order summary and cart clearing
- Reusable header included with RequestDispatcher
- Authentication and request-logging filters configured in `web.xml`
- Remember-username cookie (never stores the password)
- Active-session count, per-session home visit count and application-wide visit count
- ServletConfig currency parameter, ServletContext shared catalogue, request/session/application attributes
- URL rewriting through `encodeURL` / `encodeRedirectURL`, input validation and 404 handling

## Demo credentials
- Username: `student`
- Password: `java123`

## Run
Requirements: JDK 17+, Maven and Apache Tomcat 10.1+.

From this directory:
```bash
mvn clean package
```
Copy `target/BookStore.war` into Tomcat's `webapps` directory, start Tomcat, then open:

`http://localhost:8080/BookStore/`

## Project structure
- `src/main/java/com/bookstore/model`: Book model
- `src/main/java/com/bookstore/listener`: application startup and session listener
- `src/main/java/com/bookstore/filter`: authentication and logging filters
- `src/main/java/com/bookstore/servlet`: login, logout, header, home, catalogue, cart and checkout servlets
- `src/main/webapp/WEB-INF/web.xml`: servlet, filter, listener and application configuration

This is an educational demonstration. The hard-coded credentials and in-memory cart/catalogue are not intended for production use.
