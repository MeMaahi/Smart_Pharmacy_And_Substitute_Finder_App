package Pharmacy; // Places this class in the pharmacy package.

import java.io.IOException; // Supports request and response operations.

import jakarta.servlet.ServletException; // Handles Servlet processing errors.
import jakarta.servlet.annotation.WebServlet; // Maps this class to a URL.
import jakarta.servlet.http.HttpServlet; // Provides HTTP Servlet methods.
import jakarta.servlet.http.HttpServletRequest; // Reads form values.
import jakarta.servlet.http.HttpServletResponse; // Sends browser responses.
import jakarta.servlet.http.HttpSession; // Keeps track of a logged-in user.

@WebServlet("/login") // Handles requests sent to /login.
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        // Displays the login form.
        request.getRequestDispatcher("/WEB-INF/views/login.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8"); // Reads form data as UTF-8.

        // Gets the email and password submitted by the user.
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        // Finds the account associated with the submitted email.
        Account account = AccountStore.find(email);

        try {
            // Rejects missing accounts, missing passwords, or incorrect passwords.
            if (account == null || password == null
                    || !PasswordUtil.verifyPassword(
                            password, account.getPasswordHash())) {

                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                request.setAttribute("error", "Invalid email or password.");

                // Shows the login page again with an error.
                request.getRequestDispatcher("/WEB-INF/views/login.jsp")
                        .forward(request, response);
                return;
            }

            // Invalidates any old session before creating a new authenticated session.
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = request.getSession(true); // Creates a new session.
            session.setAttribute("userEmail", account.getEmail()); // Identifies the logged-in user.
            session.setMaxInactiveInterval(15 * 60); // Expires the session after 15 minutes of inactivity.

            // Redirects the authenticated user to the dashboard.
            response.sendRedirect(request.getContextPath() + "/dashboard");

        } catch (Exception e) {
            // Logs technical details on the server, not in the browser.
            getServletContext().log("Login failed.", e);

            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Login could not be completed. Please try again.");
        }
    }
}
