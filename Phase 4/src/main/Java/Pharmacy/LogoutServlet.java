package Pharmacy; // Places this class in the pharmacy package.

import java.io.IOException; // Supports web request processing.

import jakarta.servlet.ServletException; // Handles Servlet errors.
import jakarta.servlet.annotation.WebServlet; // Maps the logout URL.
import jakarta.servlet.http.HttpServlet; // Provides HTTP Servlet methods.
import jakarta.servlet.http.HttpServletRequest; // Reads browser requests.
import jakarta.servlet.http.HttpServletResponse; // Sends browser responses.
import jakarta.servlet.http.HttpSession; // Manages the user's session.

@WebServlet("/logout") // Handles requests to /logout.
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        // Gets the current session without creating a new one.
        HttpSession session = request.getSession(false);

        // Invalidates the session if the user has one.
        if (session != null) {
            session.invalidate();
        }

        // Prevents browsers from reusing cached protected pages.
        response.setHeader("Cache-Control", "no-store");

        // Returns the user to the login page.
        response.sendRedirect(request.getContextPath() + "/login?logout=1");
    }
}
