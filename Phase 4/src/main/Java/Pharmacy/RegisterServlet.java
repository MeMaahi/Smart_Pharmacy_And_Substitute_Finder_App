package Pharmacy; // Places this Servlet in the pharmacy package.

import java.io.IOException; // Handles web request input/output errors.
import java.util.regex.Pattern; // Validates phone and email formats.

import jakarta.servlet.ServletException; // Represents Servlet processing errors.
import jakarta.servlet.annotation.WebServlet; // Maps a URL to this Servlet.
import jakarta.servlet.http.HttpServlet; // Base class for HTTP Servlets.
import jakarta.servlet.http.HttpServletRequest; // Reads browser requests.
import jakarta.servlet.http.HttpServletResponse; // Sends responses to the browser.

@WebServlet("/signup") // Handles requests sent to /signup.
public class RegisterServlet extends HttpServlet {

    private static final Pattern PHONE =
            Pattern.compile("\\+?[0-9]{10,15}"); // Allows 10–15 digits, optionally starting with +.

    private static final Pattern EMAIL =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"); // Basic email-format check.

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        // Displays the sign-up form when the user opens /signup.
        request.getRequestDispatcher("/WEB-INF/views/signup.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8"); // Reads submitted text as UTF-8.

        // Reads the fields submitted by the registration form.
        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        // Checks that all fields have been supplied.
        if (name == null || phone == null || email == null || password == null
                || name.trim().length() < 2
                || !PHONE.matcher(phone.trim()).matches()
                || !EMAIL.matcher(email.trim()).matches()
                || password.length() < 8) {

            request.setAttribute("error",
                    "Enter a valid name, phone, email and password (at least 8 characters).");

            // Returns the user to the sign-up form with an error.
            request.getRequestDispatcher("/WEB-INF/views/signup.jsp")
                    .forward(request, response);
            return; // Stops processing invalid input.
        }

        try {
            // Hashes the password before storing it.
            String passwordHash = PasswordUtil.hashPassword(password);

            // Creates an Account object from the validated details.
            Account account = new Account(
                    name.trim(), phone.trim(), email.trim(), passwordHash);

            // Rejects registration if the email already exists.
            if (!AccountStore.register(account)) {
                request.setAttribute("error",
                        "An account with this email already exists.");

                request.getRequestDispatcher("/WEB-INF/views/signup.jsp")
                        .forward(request, response);
                return;
            }

            // Sends successful registrations to the login page.
            response.sendRedirect(request.getContextPath() + "/login?registered=1");

        } catch (Exception e) {
            // Records the error on the server without displaying technical details.
            getServletContext().log("Registration failed.", e);

            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Registration could not be completed. Please try again.");
        }
    }
}
