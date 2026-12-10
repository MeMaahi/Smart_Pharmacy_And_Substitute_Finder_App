package Pharmacy; // Places this class in the pharmacy package.

import java.io.IOException; // Supports web request processing.

import jakarta.servlet.ServletException; // Handles Servlet errors.
import jakarta.servlet.annotation.WebServlet; // Maps the dashboard URL.
import jakarta.servlet.http.HttpServlet; // Provides HTTP Servlet methods.
import jakarta.servlet.http.HttpServletRequest; // Reads request information.
import jakarta.servlet.http.HttpServletResponse; // Sends browser responses.
import jakarta.servlet.http.HttpSession; // Checks the user's session.

@WebServlet("/dashboard") // Handles requests to /dashboard.
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Gets the current session without creating a new one.
        HttpSession session = request.getSession(false);

        // Redirects visitors who have not logged in.
        if (session == null || session.getAttribute("userEmail") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Finds the logged-in user's account.
        String email = (String) session.getAttribute("userEmail");
        Account account = AccountStore.find(email);

        // Ends the session if the account no longer exists.
        if (account == null) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Makes the user's details available to the JSP page.
        request.setAttribute("account", account);

        // Displays the protected dashboard.
        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp")
                .forward(request, response);
    }
}

